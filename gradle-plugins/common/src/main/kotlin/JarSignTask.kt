import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.jvm.tasks.Jar
import org.gradle.process.ExecOperations
import javax.inject.Inject

abstract class JarSignTask @Inject constructor(private val execOperations: ExecOperations) : DefaultTask() {
    @get:Input
    abstract val jarTask: Property<Jar>

    @get:Input
    abstract val keyAlias: Property<String>

    @get:Input
    abstract val keyStore: Property<String>

    @get:Internal
    abstract val storePass: Property<String>

    @get:Input
    abstract val tsaUrl: Property<String>

    @get:Input
    abstract val sigAlg: Property<String>

    @get:Input
    abstract val digestAlg: Property<String>

    init {
        keyAlias.convention(project.providers.gradleProperty("jarSign.keyAlias"))
        keyStore.convention(project.providers.gradleProperty("jarSign.keyLocation"))
        storePass.convention(project.providers.gradleProperty("jarSign.storePass"))
        tsaUrl.convention("http://timestamp.digicert.com")
        sigAlg.convention("Ed25519")
        digestAlg.convention("SHA-256")

        val canJarSign: Boolean = keyAlias.isPresent && keyStore.isPresent && storePass.isPresent
        onlyIf("runs only with jar sign keys") { canJarSign }
    }

    @TaskAction
    fun sign() {
        execOperations.exec {
            commandLine(
                "jarsigner",
                "-keystore", keyStore.get(),
                "-storepass", storePass.get(),
                "-tsa", tsaUrl.get(),
                "-sigalg", sigAlg.get(),
                "-digestalg", digestAlg.get(),
                jarTask.get().archiveFile.get().asFile.absolutePath,
                keyAlias.get(),
            )
        }
    }
}
