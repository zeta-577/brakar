package com.brakar;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LeonModelo extends HierarchicalModel<LeonArena> {
    private final ModelPart raiz;

    public LeonModelo(ModelPart raiz) {
        this.raiz = raiz;
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition r = malla.getRoot();
        r.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -4, -7, 8, 8, 14), PartPose.offset(0, 12, 0));
        r.addOrReplaceChild("cabeza", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-4, -5, -6, 8, 8, 6)
                .texOffs(28, 22).addBox(-6, -7, -2, 12, 12, 2), PartPose.offset(0, 10, -7));
        String[] patas = {"p0", "p1", "p2", "p3"};
        for (int i = 0; i < 4; i++) {
            r.addOrReplaceChild(patas[i], CubeListBuilder.create().texOffs(0, 36)
                            .addBox(-1.5f, 0, -1.5f, 3, 8, 3),
                    PartPose.offset(i % 2 == 0 ? -2.5f : 2.5f, 16, i < 2 ? -5 : 5));
        }
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(LeonArena leon, float paso, float fuerza, float edad, float giro, float inclinacion) {
        raiz.getChild("cabeza").yRot = giro * Mth.DEG_TO_RAD;
        raiz.getChild("cabeza").xRot = inclinacion * Mth.DEG_TO_RAD;
        for (int i = 0; i < 4; i++) {
            float fase = (i == 0 || i == 3) ? 0 : Mth.PI;
            raiz.getChild("p" + i).xRot = Mth.cos(paso * 0.66f + fase) * 1.4f * fuerza;
        }
    }
}
