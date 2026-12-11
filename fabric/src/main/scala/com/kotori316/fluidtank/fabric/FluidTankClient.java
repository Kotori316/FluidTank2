package com.kotori316.fluidtank.fabric;

import com.kotori316.fluidtank.FluidTankCommon;
import com.kotori316.fluidtank.fabric.message.PacketHandler;
import com.kotori316.fluidtank.fabric.render.FluidRenderHelperFabric;
import com.kotori316.fluidtank.fabric.render.RenderTankFabric;
import com.kotori316.fluidtank.render.RenderItemCodecs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Map;
import java.util.Objects;

public final class FluidTankClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FluidTankCommon.LOGGER.info(FluidTankCommon.INITIALIZATION, "Client Initialize {}", FluidTankCommon.modId);
        PacketHandler.Client.initClient();

        // FluidTank.TANK_MAP.values().forEach(b -> BuiltinItemRendererRegistry.INSTANCE.register(b, RenderItemTank.INSTANCE()));
        // BuiltinItemRendererRegistry.INSTANCE.register(FluidTank.BLOCK_CREATIVE_TANK, RenderItemTank.INSTANCE());
        // BuiltinItemRendererRegistry.INSTANCE.register(FluidTank.BLOCK_VOID_TANK, RenderItemTank.INSTANCE());
        // var reservoirRenderer = new RenderReservoirItemFabric();
        RenderItemCodecs.registerLayerDefinitions(ModelLayerRegistry::registerModelLayer, t -> t::get);
        // FluidTank.RESERVOIR_MAP.values().forEach(b -> BuiltinItemRendererRegistry.INSTANCE.register(b, reservoirRenderer));
        RenderItemCodecs.registerSpecialModelRenderersCodec(new FluidRenderHelperFabric(), FluidTankClient::registerSpecialModelRenderer, Map.of());

        registerBlockEntityRenderer(FluidTank.TILE_TANK_TYPE, RenderTankFabric::new);
        registerBlockEntityRenderer(FluidTank.TILE_CREATIVE_TANK_TYPE, RenderTankFabric::new);
        FluidTankCommon.LOGGER.info(FluidTankCommon.INITIALIZATION, "Client Initialize finished {}", FluidTankCommon.modId);
    }

    private static void registerSpecialModelRenderer(Identifier id, MapCodec<? extends SpecialModelRenderer.Unbaked<?>> codec) {
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, id, codec);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
        BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        var id = Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), "Unregistered block entity type: " + type);
        var key = ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, id);
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
    }
}
