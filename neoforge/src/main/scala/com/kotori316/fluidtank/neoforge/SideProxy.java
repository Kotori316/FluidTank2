package com.kotori316.fluidtank.neoforge;

import com.kotori316.fluidtank.FluidTankCommon;
import com.kotori316.fluidtank.neoforge.render.FluidRenderHelperNeoForge;
import com.kotori316.fluidtank.neoforge.render.FluidRenderHelperNeoForge$;
import com.kotori316.fluidtank.neoforge.render.RenderTankNeoForge;
import com.kotori316.fluidtank.render.RenderItemCodecs;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class SideProxy {

    public abstract Optional<Level> getLevel(IPayloadContext context);

    public static SideProxy get() {
        return switch (FMLEnvironment.getDist()) {
            case CLIENT -> ClientProxy.client();
            case DEDICATED_SERVER -> ServerProxy.server();
        };
    }

    private static class ClientProxy extends SideProxy {
        private static SideProxy client() {
            return new ClientProxy();
        }

        @SubscribeEvent
        public void registerTESR(RegisterEvent event) {
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, this::registerBlockEntityRenderers);
        }

        private void registerBlockEntityRenderers(RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper) {
            FluidTankCommon.LOGGER.info(FluidTankCommon.INITIALIZATION, "Client Initialize {}", FluidTankCommon.modId);
            registerBlockEntityRenderer(helper, FluidTank.TILE_TANK_TYPE.get(), RenderTankNeoForge::new);
            registerBlockEntityRenderer(helper, FluidTank.TILE_CREATIVE_TANK_TYPE.get(), RenderTankNeoForge::new);
            FluidTankCommon.LOGGER.info(FluidTankCommon.INITIALIZATION, "Client Initialize finished {}", FluidTankCommon.modId);
        }

        private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper, BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
            var id = Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), "Unregistered block entity type: " + type);
            helper.register(id, provider);
        }

        @Override
        public Optional<Level> getLevel(IPayloadContext context) {
            return Optional.of(context.player().level());
        }

        @SubscribeEvent
        public void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            RenderItemCodecs.registerLayerDefinitions(event::registerLayerDefinition, Function.identity());
        }

        @SubscribeEvent
        public void registerReloadListener(AddClientReloadListenersEvent event) {
        }

        @SubscribeEvent
        public void registerClientItemExtension(RegisterClientExtensionsEvent event) {
        }

        @SubscribeEvent
        public void registerSpecialModelRenderer(RegisterEvent event) {
            event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, this::registerSpecialModelRenderer);
        }

        private void registerSpecialModelRenderer(RegisterEvent.RegisterHelper<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> helper) {
            RenderItemCodecs.registerSpecialModelRenderersCodec(
                FluidRenderHelperNeoForge$.MODULE$,
                helper::register,
                // IDE tells unchecked type, but seems to be issue with Scala
                Map.of(
                    RenderItemCodecs.RESERVOIR_MODEL, FluidRenderHelperNeoForge.reservoirUnbaked(),
                    RenderItemCodecs.TANK_MODEL, FluidRenderHelperNeoForge.tankUnbaked()
                )
            );
        }
    }

    private static class ServerProxy extends SideProxy {
        private static SideProxy server() {
            return new ServerProxy();
        }

        @Override
        public Optional<Level> getLevel(IPayloadContext context) {
            return Optional.of(context.player().level());
        }

        /**
         * Here to avoid the exception to "class has no @SubscribeEvent methods, but register was called anyway."
         */
        @SubscribeEvent
        public void dummy(FMLCommonSetupEvent event) {
        }
    }
}
