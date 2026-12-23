package com.brakar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;

public class BrakarCliente implements ClientModInitializer {
    static final ModelLayerLocation CAPA_BRAKAR = new ModelLayerLocation(BrakarMod.id("brakar"), "main");
    static final ModelLayerLocation CAPA_LEON = new ModelLayerLocation(BrakarMod.id("leon_arena"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CAPA_BRAKAR, BrakarCliente::cuerpoBrakar);
        EntityModelLayerRegistry.registerModelLayer(CAPA_LEON, LeonModelo::crear);
        EntityRendererRegistry.register(BrakarMod.BRAKAR, BrakarRender::new);
        EntityRendererRegistry.register(BrakarMod.LEON, LeonRender::new);
        EntityRendererRegistry.register(BrakarMod.LANZA_LANZADA, ThrownItemRenderer::new);
    }

    private static LayerDefinition cuerpoBrakar() {
        MeshDefinition malla = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        malla.getRoot().getChild("body").addOrReplaceChild("capa",
                CubeListBuilder.create().texOffs(0, 32).addBox(-6f, 0f, 0f, 12f, 22f, 1f),
                PartPose.offsetAndRotation(0f, 0f, 2.2f, 0.12f, 0f, 0f));
        return LayerDefinition.create(malla, 64, 64);
    }

    static class BrakarRender extends HumanoidMobRenderer<Brakar, HumanoidModel<Brakar>> {
        BrakarRender(EntityRendererProvider.Context c) {
            super(c, new HumanoidModel<>(c.bakeLayer(CAPA_BRAKAR)), 0.6f);
        }

        @Override
        public ResourceLocation getTextureLocation(Brakar e) {
            return BrakarMod.id("textures/entity/brakar.png");
        }
    }

    static class LeonRender extends MobRenderer<LeonArena, LeonModelo> {
        LeonRender(EntityRendererProvider.Context c) {
            super(c, new LeonModelo(c.bakeLayer(CAPA_LEON)), 0.5f);
        }

        @Override
        public ResourceLocation getTextureLocation(LeonArena e) {
            return BrakarMod.id("textures/entity/leon.png");
        }
    }
}
