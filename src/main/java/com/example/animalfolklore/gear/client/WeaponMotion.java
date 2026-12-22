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
 * 신수 무기 전용 모션: 기린·청룡 지팡이 휘두르기, 현무 전투망치 몬헌 해머식 내려찍기, 백호 클로 짧고 빠른 주먹.
 * 3인칭: HumanoidModel.setupAnim 끝(HumanoidModelMixin)에서 팔·몸통 각도를 덮어쓰고, ItemInHandLayer(ItemInHandLayerMixin)에서 손목을 돌린다.
 * 1인칭: BeastGearClient 의 IClientItemExtensions.applyForgeHandTransform.
 * 장면 값은 tools/weapon_motion.py 가 미리보기로 맞춰 WeaponMotionTables 에 적는다.
 */
public final class WeaponMotion {
    private WeaponMotion() {}

    /** 한 무기의 장면 표 (3인칭) + 1인칭 장면. */
    record Table(float[] t, float[] ax, float[] ay, float[] az, float[] by, float[] lx, float[] lz,
                 float[] wx, float[] wy, float[] wz, float[] ww,
                 float[] fpT, float[] fpYaw, float[] fpRoll, float[] fpPitch, float[] fpDx, float[] fpDy, float[] fpDz) {}

    static final Table STAFF = new Table(WeaponMotionTables.STAFF_T, WeaponMotionTables.STAFF_AX, WeaponMotionTables.STAFF_AY, WeaponMotionTables.STAFF_AZ,
            WeaponMotionTables.STAFF_BY, WeaponMotionTables.STAFF_LX, WeaponMotionTables.STAFF_LZ,
            WeaponMotionTables.STAFF_WX, WeaponMotionTables.STAFF_WY, WeaponMotionTables.STAFF_WZ, WeaponMotionTables.STAFF_WW,
            new float[]{0.0f, 0.25f, 0.65f, 0.85f, 1.0f}, new float[]{0.0f, 50.0f, -75.0f, -25.0f, 0.0f}, new float[]{0.0f, -55.0f, -60.0f, -20.0f, 0.0f},
            new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.18f, -0.45f, -0.15f, 0.0f}, new float[]{0.0f, 0.08f, 0.02f, 0.0f, 0.0f}, new float[5]);

    // 망치 1인칭: 머리 위로 들어 올렸다가(뒤로 젖힘) 화면 아래로 내려찍음
    static final Table HAMMER = new Table(WeaponMotionTables.HAMMER_T, WeaponMotionTables.HAMMER_AX, WeaponMotionTables.HAMMER_AY, WeaponMotionTables.HAMMER_AZ,
            WeaponMotionTables.HAMMER_BY, WeaponMotionTables.HAMMER_LX, WeaponMotionTables.HAMMER_LZ,
            WeaponMotionTables.HAMMER_WX, WeaponMotionTables.HAMMER_WY, WeaponMotionTables.HAMMER_WZ, WeaponMotionTables.HAMMER_WW,
            new float[]{0.0f, 0.30f, 0.48f, 0.62f, 0.74f, 0.9f, 1.0f},
            new float[]{0.0f, 15.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f},
            new float[]{0.0f, -10.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f},
            new float[]{0.0f, 70.0f, 95.0f, 10.0f, -55.0f, -45.0f, 0.0f},
            new float[]{0.0f, -0.1f, -0.2f, -0.25f, -0.25f, -0.2f, 0.0f},
            new float[]{0.0f, 0.45f, 0.55f, 0.15f, -0.35f, -0.3f, 0.0f}, new float[7]);

    // 백호 클로 1인칭: 살짝 당겼다가 화면 안쪽으로 곧게 내지름
    static final Table PUNCH = new Table(WeaponMotionTables.PUNCH_T, WeaponMotionTables.PUNCH_AX, WeaponMotionTables.PUNCH_AY, WeaponMotionTables.PUNCH_AZ,
            WeaponMotionTables.PUNCH_BY, WeaponMotionTables.PUNCH_LX, WeaponMotionTables.PUNCH_LZ,
            WeaponMotionTables.PUNCH_WX, WeaponMotionTables.PUNCH_WY, WeaponMotionTables.PUNCH_WZ, WeaponMotionTables.PUNCH_WW,
            new float[]{0.0f, 0.25f, 0.5f, 0.75f, 1.0f},
            new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f},
            new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f},
            new float[]{0.0f, 12.0f, -4.0f, 0.0f, 0.0f},
            new float[]{0.0f, 0.04f, -0.14f, -0.06f, 0.0f},
            new float[]{0.0f, -0.06f, 0.06f, 0.02f, 0.0f},
            new float[]{0.0f, 0.12f, -0.5f, -0.18f, 0.0f});

    static Table tableOf(ItemStack s) {
        if (s == null || s.isEmpty()) return null;
        if (s.is(BeastGear.QILIN_STAFF.get()) || s.is(BeastGear.AZURE_DRAGON_STAFF.get())) return STAFF;
        if (s.is(BeastGear.BLACK_TORTOISE_HAMMER.get()) || s.is(com.example.animalfolklore.gear.MythicGear.FROZEN_WAR_MACE.get())) return HAMMER;
        if (s.is(BeastGear.WHITE_TIGER_CLAWS.get())) return PUNCH;
        return null;
    }

    private static float ease(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    /** 장면 표에서 시각 t 의 구간 번호. */
    private static int seg(float[] times, float t) {
        for (int i = 0; i < times.length - 1; i++) if (t <= times[i + 1]) return i;
        return times.length - 2;
    }

    private static float at(float[] v, int i, float u) {
        return Mth.lerp(u, v[i], v[i + 1]);
    }

    private static float progress(float[] T, int i, float t) {
        return ease(Mth.clamp((t - T[i]) / (T[i + 1] - T[i]), 0.0f, 1.0f));
    }

    /** 3인칭 몸: 휘두르는 동안 팔·몸통을 장면 표대로. 왼손으로 휘두르면 좌우를 뒤집는다. */
    public static void applyBody(HumanoidModel<?> m, HumanoidRenderState st) {
        if (st.attackTime <= 0.0f) return;
        HumanoidArm arm = st.attackArm;
        Table tb = tableOf(arm == HumanoidArm.RIGHT ? st.rightHandItemStack : st.leftHandItemStack);
        if (tb == null) return;
        int i = seg(tb.t(), st.attackTime);
        float u = progress(tb.t(), i, st.attackTime);
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        ModelPart main = arm == HumanoidArm.RIGHT ? m.rightArm : m.leftArm;
        ModelPart off = arm == HumanoidArm.RIGHT ? m.leftArm : m.rightArm;
        float by = side * at(tb.by(), i, u);
        m.body.yRot = by;
        m.rightArm.x = -Mth.cos(by) * 5.0f;
        m.rightArm.z = Mth.sin(by) * 5.0f;
        m.leftArm.x = Mth.cos(by) * 5.0f;
        m.leftArm.z = -Mth.sin(by) * 5.0f;
        float extra = (st.isCrouching ? 0.4f : 0.0f) + (st.isPassenger ? -0.62831855f : 0.0f);
        main.xRot = at(tb.ax(), i, u) + extra;
        main.yRot = side * at(tb.ay(), i, u) + by;
        main.zRot = side * at(tb.az(), i, u);
        off.xRot = at(tb.lx(), i, u) + extra;
        off.yRot = by;
        off.zRot = side * at(tb.lz(), i, u);
    }

    /** 3인칭 손목: 손에 든 무기를 손잡이 기준으로 돌린다 (ItemInHandLayer 가 아이템을 그리기 바로 전). */
    public static void applyWrist(ArmedEntityRenderState state, ItemStack stack, HumanoidArm arm, PoseStack pose) {
        if (!(state instanceof HumanoidRenderState st) || st.attackTime <= 0.0f || st.attackArm != arm) return;
        Table tb = tableOf(stack);
        if (tb == null) return;
        int i = seg(tb.t(), st.attackTime);
        float u = progress(tb.t(), i, st.attackTime);
        Quaternionf a = new Quaternionf(tb.wx()[i], tb.wy()[i], tb.wz()[i], tb.ww()[i]);
        Quaternionf b = new Quaternionf(tb.wx()[i + 1], tb.wy()[i + 1], tb.wz()[i + 1], tb.ww()[i + 1]);
        Quaternionf q = a.slerp(b, u, new Quaternionf());
        if (arm == HumanoidArm.LEFT) q.set(q.x, -q.y, -q.z, q.w);   // 좌우 거울
        pose.mulPose(q);
    }

    /** 1인칭 손 위치 + 휘두르기. 바닐라 위치(applyItemArmTransform)와 같은 자리에서 시작한다. */
    public static boolean firstPerson(PoseStack pose, HumanoidArm arm, ItemStack stack, float equipProcess, float swingProcess) {
        Table tb = tableOf(stack);
        if (tb == null) tb = STAFF;
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        pose.translate(side * 0.56f, -0.52f + equipProcess * -0.6f, -0.72f);
        if (swingProcess > 0.0f) {
            int i = seg(tb.fpT(), swingProcess);
            float u = progress(tb.fpT(), i, swingProcess);
            pose.translate(side * at(tb.fpDx(), i, u), at(tb.fpDy(), i, u), at(tb.fpDz(), i, u));
            pose.mulPose(Axis.YP.rotationDegrees(side * at(tb.fpYaw(), i, u)));
            pose.mulPose(Axis.XP.rotationDegrees(at(tb.fpPitch(), i, u)));
            pose.mulPose(Axis.ZP.rotationDegrees(side * at(tb.fpRoll(), i, u)));
        }
        return true;
    }
}
