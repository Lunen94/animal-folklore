package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.gear.BeastGear;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * 신수 무기 전용 모션 (지금: 기린 지팡이 휘두르기).
 * 3인칭: HumanoidModel.setupAnim 끝(HumanoidModelMixin)에서 팔·몸통 각도를 덮어쓰고, ItemInHandLayer(ItemInHandLayerMixin)에서 손목을 돌린다.
 * 1인칭: BeastGearClient 의 IClientItemExtensions.applyForgeHandTransform.
 * 장면 값은 tools/weapon_motion.py 가 미리보기로 맞춰 WeaponMotionTables 에 적는다.
 */
public final class WeaponMotion {
    private WeaponMotion() {}

    static boolean isStaff(ItemStack s) {
        return s != null && !s.isEmpty() && (s.is(BeastGear.QILIN_STAFF.get()) || s.is(BeastGear.AZURE_DRAGON_STAFF.get()));
    }

    private static float ease(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    /** 장면 표에서 시각 t 의 구간 번호와 구간 안 진행(부드럽게). */
    private static int seg(float[] times, float t) {
        for (int i = 0; i < times.length - 1; i++) if (t <= times[i + 1]) return i;
        return times.length - 2;
    }

    private static float at(float[] v, int i, float u) {
        return Mth.lerp(u, v[i], v[i + 1]);
    }

    /** 3인칭 몸: 휘두르는 동안 팔·몸통을 장면 표대로. 왼손으로 휘두르면 좌우를 뒤집는다. */
    public static void applyBody(HumanoidModel<?> m, HumanoidRenderState st) {
        if (st.attackTime <= 0.0f) return;
        HumanoidArm arm = st.attackArm;
        ItemStack stack = arm == HumanoidArm.RIGHT ? st.rightHandItemStack : st.leftHandItemStack;
        if (!isStaff(stack)) return;
        float[] T = WeaponMotionTables.STAFF_T;
        int i = seg(T, st.attackTime);
        float u = ease(Mth.clamp((st.attackTime - T[i]) / (T[i + 1] - T[i]), 0.0f, 1.0f));
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        ModelPart main = arm == HumanoidArm.RIGHT ? m.rightArm : m.leftArm;
        ModelPart off = arm == HumanoidArm.RIGHT ? m.leftArm : m.rightArm;
        float by = side * at(WeaponMotionTables.STAFF_BY, i, u);
        m.body.yRot = by;
        m.rightArm.x = -Mth.cos(by) * 5.0f;
        m.rightArm.z = Mth.sin(by) * 5.0f;
        m.leftArm.x = Mth.cos(by) * 5.0f;
        m.leftArm.z = -Mth.sin(by) * 5.0f;
        float extra = (st.isCrouching ? 0.4f : 0.0f) + (st.isPassenger ? -0.62831855f : 0.0f);
        main.xRot = at(WeaponMotionTables.STAFF_AX, i, u) + extra;
        main.yRot = side * at(WeaponMotionTables.STAFF_AY, i, u) + by;
        main.zRot = side * at(WeaponMotionTables.STAFF_AZ, i, u);
        off.xRot = at(WeaponMotionTables.STAFF_LX, i, u) + extra;
        off.yRot = by;
        off.zRot = side * at(WeaponMotionTables.STAFF_LZ, i, u);
    }

    /** 3인칭 손목: 손에 든 지팡이를 손잡이 기준으로 돌린다 (ItemInHandLayer 가 아이템을 그리기 바로 전). */
    public static void applyWrist(ArmedEntityRenderState state, ItemStack stack, HumanoidArm arm, PoseStack pose) {
        if (!(state instanceof HumanoidRenderState st) || st.attackTime <= 0.0f || st.attackArm != arm || !isStaff(stack)) return;
        float[] T = WeaponMotionTables.STAFF_T;
        int i = seg(T, st.attackTime);
        float u = ease(Mth.clamp((st.attackTime - T[i]) / (T[i + 1] - T[i]), 0.0f, 1.0f));
        Quaternionf a = new Quaternionf(WeaponMotionTables.STAFF_WX[i], WeaponMotionTables.STAFF_WY[i], WeaponMotionTables.STAFF_WZ[i], WeaponMotionTables.STAFF_WW[i]);
        Quaternionf b = new Quaternionf(WeaponMotionTables.STAFF_WX[i + 1], WeaponMotionTables.STAFF_WY[i + 1], WeaponMotionTables.STAFF_WZ[i + 1], WeaponMotionTables.STAFF_WW[i + 1]);
        Quaternionf q = a.slerp(b, u, new Quaternionf());
        if (arm == HumanoidArm.LEFT) q.set(q.x, -q.y, -q.z, q.w);   // 좌우 거울
        pose.mulPose(q);
    }

    // 1인칭: 시각, 좌우 돌림(도), 눕힘(도), 옆 이동, 위 이동
    private static final float[] FP_T = {0.0f, 0.25f, 0.65f, 0.85f, 1.0f};
    private static final float[] FP_YAW = {0.0f, 50.0f, -75.0f, -25.0f, 0.0f};
    private static final float[] FP_ROLL = {0.0f, -55.0f, -60.0f, -20.0f, 0.0f};
    private static final float[] FP_DX = {0.0f, 0.18f, -0.45f, -0.15f, 0.0f};
    private static final float[] FP_DY = {0.0f, 0.08f, 0.02f, 0.0f, 0.0f};

    /** 1인칭 손 위치 + 휘두르기. 바닐라 위치(applyItemArmTransform)와 같은 자리에서 시작한다. */
    public static boolean firstPerson(PoseStack pose, HumanoidArm arm, float equipProcess, float swingProcess) {
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        pose.translate(side * 0.56f, -0.52f + equipProcess * -0.6f, -0.72f);
        if (swingProcess > 0.0f) {
            int i = seg(FP_T, swingProcess);
            float u = ease(Mth.clamp((swingProcess - FP_T[i]) / (FP_T[i + 1] - FP_T[i]), 0.0f, 1.0f));
            pose.translate(side * at(FP_DX, i, u), at(FP_DY, i, u), 0.0f);
            pose.mulPose(Axis.YP.rotationDegrees(side * at(FP_YAW, i, u)));
            pose.mulPose(Axis.ZP.rotationDegrees(side * at(FP_ROLL, i, u)));
        }
        return true;
    }
}
