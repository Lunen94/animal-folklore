package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

/**
 * 뼈대 + 날개막 등 날개 (악마·드래곤). 상자·각도는 tools/bone_wings.py → {@link BoneWingsGeometry}.
 * 뿌리(견갑골) → 상완 → 전완 → 손목(갈고리) → 손가락 넷. 날개막은 가장 가까운 뼈에 붙은 조각이라 뼈와 함께 접히고 펴진다.
 * 평소 접힘: 상완·전완이 뒤로 뻗고 손가락이 뒤·아래로 모인다. 떨어질 때 펼친다 (렌더 상태 OPEN). 걸음마다 뿌리·관절이 조금씩 흔들린다.
 */
public class BoneWingsModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation DEMON = new ModelLayerLocation(AnimalFolklore.id("demon_wings"), "main");
    public static final ModelLayerLocation DRAGON = new ModelLayerLocation(AnimalFolklore.id("dragon_wings"), "main");
    static final float BACK_Z = 2.0F;

    public final ModelPart body;
    private final ModelPart back;
    private final ModelPart[] parts;
    private final int[] type;
    private final float[] side;
    private final float[][] fold, spread;

    public BoneWingsModel(ModelPart root, String[][] paths, int[] type, float[] side, float[][] fold, float[][] spread) {
        super(root);
        this.body = root.getChild("body");
        this.back = this.body.getChild("back");
        this.parts = new ModelPart[paths.length];
        for (int i = 0; i < paths.length; i++) {
            ModelPart p = root;
            for (String n : paths[i]) p = p.getChild(n);
            this.parts[i] = p;
        }
        this.type = type;
        this.side = side;
        this.fold = fold;
        this.spread = spread;
    }

    public static BoneWingsModel demon(ModelPart root) {
        return new BoneWingsModel(root, BoneWingsGeometry.DEMON_PATHS, BoneWingsGeometry.DEMON_TYPE, BoneWingsGeometry.DEMON_SIDE,
                BoneWingsGeometry.DEMON_FOLD, BoneWingsGeometry.DEMON_SPREAD);
    }

    public static BoneWingsModel dragon(ModelPart root) {
        return new BoneWingsModel(root, BoneWingsGeometry.DRAGON_PATHS, BoneWingsGeometry.DRAGON_TYPE, BoneWingsGeometry.DRAGON_SIDE,
                BoneWingsGeometry.DRAGON_FOLD, BoneWingsGeometry.DRAGON_SPREAD);
    }

    @Override
    public void setupAnim(HumanoidRenderState s) {
        Float open = s.getRenderData(WingRenderData.OPEN), push = s.getRenderData(WingRenderData.BACK);
        this.pose(open == null ? 0.0F : open, push == null ? 0.0F : push, s.walkAnimationPos, s.walkAnimationSpeed, s.ageInTicks,
                s.isCrouching, s.isVisuallySwimming);
    }

    /** 렌더 상태 없이도 같은 자세를 만든다 (미리보기 도구도 이것을 쓴다). tools/bone_wings.py pose() 와 같은 식. */
    public void pose(float open, float push, float walkPos, float walkSpeed, float age, boolean crouch, boolean swim) {
        this.back.z = BACK_Z + push;
        float amp = Mth.clamp(walkSpeed, 0.0F, 1.0F);
        float ph = walkPos * 0.6662F * 2.0F;
        float o = swim ? 0.0F : Mth.clamp(open, 0.0F, 1.0F);
        float tight = (crouch ? 0.10F : 0.0F) + (swim ? 0.12F : 0.0F);
        for (int i = 0; i < this.parts.length; i++) {
            float[] f = this.fold[i], sp = this.spread[i];
            float x = Mth.lerp(o, f[0], sp[0]), y = Mth.lerp(o, f[1], sp[1]), z = Mth.lerp(o, f[2], sp[2]);
            int t = this.type[i];
            if (t == 0) {
                y += tight + (1.0F - o) * 0.025F * Mth.sin(age * 0.05F);
                z += 0.05F * amp * Mth.sin(ph);
                x += 0.04F * amp * Mth.sin(ph + 0.5F);
            } else if (t == 1) {
                z += 0.05F * amp * Mth.sin(ph - 0.6F);
            } else if (t == 2) {
                z += 0.06F * amp * Mth.sin(ph - 1.1F);
            } else {
                int fi = t - 3;
                z += 0.07F * amp * Mth.sin(ph - 1.5F - 0.25F * fi) - tight * 0.4F;
                y += 0.04F * amp * Mth.sin(ph - 1.8F);
            }
            // 표는 오른쪽 날개 값. 왼쪽(side -1)은 y·z 회전을 뒤집어 거울 대칭.
            float sd = this.side[i];
            ModelPart p = this.parts[i];
            p.xRot = x;
            p.yRot = sd * y;
            p.zRot = sd * z;
        }
    }
}
