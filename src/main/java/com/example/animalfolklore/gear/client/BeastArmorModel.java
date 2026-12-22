package com.example.animalfolklore.gear.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Rotations;
import net.minecraft.util.Mth;

/** 신수 갑주 입체 모델: 머리·몸통·팔·다리 아래에 칸별 묶음(helm·chest·belt·arm·greave·boot)이 달려 있다. */
public class BeastArmorModel extends HumanoidModel<HumanoidRenderState> {
    private final ModelPart helm, chest, belt, rarm, larm, rgreave, lgreave, rboot, lboot;

    /** WornGear 의 세트 번호. */
    private final int set;

    public BeastArmorModel(ModelPart root, int set) {
        super(root);
        this.set = set;
        this.helm = this.head.getChild("helm");
        this.chest = this.body.getChild("chest");
        this.belt = this.body.getChild("belt");
        this.rarm = this.rightArm.getChild("rarm");
        this.larm = this.leftArm.getChild("larm");
        this.rgreave = this.rightLeg.getChild("rgreave");
        this.lgreave = this.leftLeg.getChild("lgreave");
        this.rboot = this.rightLeg.getChild("rboot");
        this.lboot = this.leftLeg.getChild("lboot");
    }

    /**
     * 그리기는 모아서 나중에 하고 그때 이 메서드가 다시 불린다: 보이는 칸은 상태의 장비로 매번 정한다
     * (한 화면에 여러 명이 같은 세트를 다르게 입어도 섞이지 않게).
     */
    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if (state instanceof ArmorStandRenderState stand) {   // 갑옷 거치대는 정해 둔 자세 그대로
            turn(this.head, stand.headPose);
            turn(this.body, stand.bodyPose);
            turn(this.leftArm, stand.leftArmPose);
            turn(this.rightArm, stand.rightArmPose);
            turn(this.leftLeg, stand.leftLegPose);
            turn(this.rightLeg, stand.rightLegPose);
        }
        show(WornGear.of(state.headEquipment) == this.set, WornGear.of(state.chestEquipment) == this.set,
                WornGear.of(state.legsEquipment) == this.set, WornGear.of(state.feetEquipment) == this.set);
    }

    private static void turn(ModelPart part, Rotations r) {
        part.xRot = Mth.DEG_TO_RAD * r.x();
        part.yRot = Mth.DEG_TO_RAD * r.y();
        part.zRot = Mth.DEG_TO_RAD * r.z();
    }

    /** 입은 칸만 보이게. */
    public void show(boolean head, boolean chest, boolean legs, boolean feet) {
        this.setAllVisible(true);
        this.hat.visible = false;
        this.helm.visible = head;
        this.chest.visible = chest;
        this.rarm.visible = chest;
        this.larm.visible = chest;
        this.belt.visible = legs;
        this.rgreave.visible = legs;
        this.lgreave.visible = legs;
        this.rboot.visible = feet;
        this.lboot.visible = feet;
    }

    /** 입은 몸(부모 모델)의 자세를 그대로 옮긴다: 걷기·웅크리기·휘두르기·활 당기기 모두 따라간다. */
    public void copyPose(HumanoidModel<?> from) {
        this.head.loadPose(from.head.storePose());
        this.body.loadPose(from.body.storePose());
        this.rightArm.loadPose(from.rightArm.storePose());
        this.leftArm.loadPose(from.leftArm.storePose());
        this.rightLeg.loadPose(from.rightLeg.storePose());
        this.leftLeg.loadPose(from.leftLeg.storePose());
    }
}
