package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.ancient.client.AncientModel;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.norse.LokiEntity;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

/**
 * 로키: 모습(사람·암말·매·물개·파리)마다 다른 모델과 텍스처. 다섯 모델의 뿌리를 한 모델 아래 붙이고, 지금 모습만 보이게 한다.
 */
public class LokiRenderer extends EliteRenderer<LokiEntity> {
    private static final String[] TEX = {"loki", "loki_mare", "loki_hawk", "loki_seal", "loki_fly"};
    private static final float[] SCALE = {2.65f, 3.2f, 2.8f, 3.0f, 0.6f};   // 파리는 작은 그대로
    private final Identifier[] textures = new Identifier[TEX.length];

    public LokiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, Multi.create(ctx), "loki", 0.5f, 1.0f, false);
        for (int i = 0; i < TEX.length; i++) this.textures[i] = AnimalFolklore.id("textures/entity/" + TEX[i] + ".png");
    }

    @Override
    protected void scale(EliteRenderState s, PoseStack pose) {
        float k = SCALE[Math.floorMod(s.form, SCALE.length)];
        pose.scale(k, k, k);
    }

    @Override
    public Identifier getTextureLocation(EliteRenderState s) {
        return this.textures[Math.floorMod(s.form, this.textures.length)];
    }

    /** 다섯 모습의 모델을 품은 모델. */
    static final class Multi extends EntityModel<EliteRenderState> {
        private final List<EntityModel<EliteRenderState>> forms;
        private final List<ModelPart> roots;

        private Multi(ModelPart root, List<EntityModel<EliteRenderState>> forms, List<ModelPart> roots) {
            super(root);
            this.forms = forms;
            this.roots = roots;
        }

        @SuppressWarnings("unchecked")
        static Multi create(EntityRendererProvider.Context ctx) {
            var human = new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(WHumanoidModel.Kind.MUSPEL)), WHumanoidModel.Kind.MUSPEL);
            List<EntityModel<EliteRenderState>> forms = List.of((EntityModel<EliteRenderState>) (EntityModel<?>) human,
                    new AncientModel(ctx.bakeLayer(AncientModel.layer("loki_mare")), "loki_mare"),
                    new AncientModel(ctx.bakeLayer(AncientModel.layer("loki_hawk")), "loki_hawk"),
                    new AncientModel(ctx.bakeLayer(AncientModel.layer("loki_seal")), "loki_seal"),
                    new AncientModel(ctx.bakeLayer(AncientModel.layer("loki_fly")), "loki_fly"));
            List<ModelPart> roots = forms.stream().map(EntityModel::root).toList();
            ModelPart root = new ModelPart(List.of(), Map.of("f0", roots.get(0), "f1", roots.get(1), "f2", roots.get(2), "f3", roots.get(3), "f4", roots.get(4)));
            return new Multi(root, forms, roots);
        }

        @Override
        public void setupAnim(EliteRenderState s) {
            super.setupAnim(s);
            int f = Math.floorMod(s.form, this.forms.size());
            for (int i = 0; i < this.forms.size(); i++) {
                this.roots.get(i).visible = i == f;
                if (i == f) this.forms.get(i).setupAnim(s);
            }
        }
    }
}
