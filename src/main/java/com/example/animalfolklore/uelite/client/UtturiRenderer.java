package com.example.animalfolklore.uelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.kelite.client.QuadBeastModel;
import com.example.animalfolklore.uelite.UtturiEntity;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

/**
 * 우투리 렌더러. 용마 우투리(최종 진화)면 용마 몸을 원래 크기로 그리고, 우투리는 그 안장 위에 말 타기 자세로 앉힌다.
 * 한 엔티티라 탈것·탄 사람이 따로 움직이지 않는다.
 */
public class UtturiRenderer extends EliteRenderer<UtturiEntity> {
    /** 우투리 모델 배율 (EliteRenderer 에 넘기는 값). */
    static final float K = 0.75f;
    /** 용마 안장 윗면 높이 · 안장 한가운데 (용마 passengerAttachments 와 같다). */
    static final float SADDLE_Y = 1.18f, SADDLE_BACK = 0.3f;

    public UtturiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.UTTURI)), Kind.UTTURI), "utturi", 0.5f, K, false);
        this.addLayer(new MountLayer(this, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.YONGMA), false)));
    }

    @Override
    public void extractRenderState(UtturiEntity e, EliteRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        if (s.flag) {   // 용마 우투리: 안장 위 말 타기 자세
            s.riding = true;
            s.sitting = false;
        }
    }

    /** 우투리 발이 안장에 오도록 끌어올린 높이 (블록). 예전 용마 타기와 같은 자리. */
    static float riderLift(float entityScale) {
        return SADDLE_Y - 0.47f * entityScale;
    }

    @Override
    protected void scale(EliteRenderState s, PoseStack pose) {
        super.scale(s, pose);
        if (s.flag) {
            float u = s.scale * K;   // 여기서의 1단위 = u 블록
            pose.translate(0.0f, -riderLift(s.scale) / u, SADDLE_BACK / u);
        }
    }

    /** 용마 몸: 우투리를 끌어올린 만큼 되돌리고 배율을 풀어 원래 용마 크기로 그린다. */
    static class MountLayer extends RenderLayer<EliteRenderState, EntityModel<? super EliteRenderState>> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/yongma.png");
        private final EntityModel<EliteRenderState> mount;

        @SuppressWarnings("unchecked")
        MountLayer(EliteRenderer<UtturiEntity> parent, EntityModel<EliteRenderState> mount) {
            super((RenderLayerParent<EliteRenderState, EntityModel<? super EliteRenderState>>) (Object) parent);
            this.mount = mount;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, EliteRenderState s, float yRot, float xRot) {
            if (!s.flag) return;
            float u = s.scale * K;
            pose.pushPose();
            pose.translate(0.0f, 1.501f, 0.0f);
            pose.translate(0.0f, riderLift(s.scale) / u, -SADDLE_BACK / u);
            pose.scale(1.0f / u, 1.0f / u, 1.0f / u);
            pose.translate(0.0f, -1.501f, 0.0f);
            coloredCutoutModelCopyLayerRender(this.mount, TEX, pose, collector, light, s, -1, 1);
            pose.popPose();
        }
    }
}
