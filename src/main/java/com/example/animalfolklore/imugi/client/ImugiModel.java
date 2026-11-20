package com.example.animalfolklore.imugi.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.imugi.ImugiBody;
import com.example.animalfolklore.imugi.ImugiEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 이무기 모델 (텍스처 128x64): 뿔 없는 큰 뱀 — 검푸른 비늘, 누런 배 비늘, 등줄기 돌기, 뿔이 돋다 만 혹 둘,
 * 뒤로 젖힌 가시 갈기와 뺨 가시, 눈두덩, 송곳니. 몸을 세우면 목이 S자로 굽어 머리가 정면을 내려다본다.
 * 몸 마디는 {@link ImugiBody#points}의 점을 이어 매 프레임 각도와 길이를 맞춘다.
 */
public class ImugiModel extends EntityModel<ImugiRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("imugi"), "main");
    private static final int SEGS = ImugiBody.N - 1;
    private final ModelPart[] segs = new ModelPart[SEGS];
    private final ModelPart head, jaw, tail;

    public ImugiModel(ModelPart root) {
        super(root);
        for (int i = 0; i < SEGS; i++) this.segs[i] = root.getChild("seg_" + i);
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < SEGS; i++) {
            float w = i < 7 ? 7.0f : 7.0f - (i - 6) * 0.9f;   // 꼬리 쪽으로 가늘어진다
            PartDefinition seg = root.addOrReplaceChild("seg_" + i,
                    CubeListBuilder.create().texOffs(0, 0).addBox(-w / 2, -w / 2, 0.0f, w, w, ImugiBody.SEG), PartPose.ZERO);
            float rh = i < 5 ? 4.0f : 3.0f;                      // 목 쪽 돌기는 더 높다
            seg.addOrReplaceChild("ridge", CubeListBuilder.create().texOffs(0, 20).addBox(-0.5f, 0.5f - rh, -2.0f, 1.0f, rh, 4.0f),
                    PartPose.offset(0.0f, -w / 2, 5.0f));
        }
        CubeListBuilder skull = CubeListBuilder.create()
                .texOffs(40, 0).addBox(-4.5f, -3.5f, -12.0f, 9.0f, 7.0f, 12.0f)
                .texOffs(84, 0).addBox(-3.0f, -2.0f, -18.0f, 6.0f, 4.0f, 6.0f)
                .texOffs(20, 20).addBox(-3.5f, -5.0f, -6.0f, 2.0f, 2.0f, 2.0f)          // 뿔이 돋다 만 혹
                .texOffs(20, 20).addBox(1.5f, -5.0f, -6.0f, 2.0f, 2.0f, 2.0f)
                .texOffs(8, 44).addBox(-4.5f, -5.0f, -12.0f, 3.0f, 2.0f, 5.0f)          // 눈두덩 (노려보는 눈매)
                .texOffs(8, 44).addBox(1.5f, -5.0f, -12.0f, 3.0f, 2.0f, 5.0f)
                .texOffs(30, 24).addBox(-2.5f, 2.0f, -17.5f, 1.0f, 2.0f, 1.0f)         // 윗니 송곳니
                .texOffs(30, 24).addBox(1.5f, 2.0f, -17.5f, 1.0f, 2.0f, 1.0f);
        for (float z : new float[]{-16.0f, -14.5f, -13.0f}) {                         // 윗니
            skull.texOffs(30, 20).addBox(-2.5f, 2.0f, z, 1.0f, 1.0f, 1.0f);
            skull.texOffs(30, 20).addBox(1.5f, 2.0f, z, 1.0f, 1.0f, 1.0f);
        }
        PartDefinition head = root.addOrReplaceChild("head", skull, PartPose.ZERO);
        // 머리 뒤 가시 갈기: 뒤로 젖혀 부채처럼 펼친다 (뿔이 아니라 비늘 돌기)
        float[] cx = {-4.0f, -2.6f, -1.2f, 0.0f, 1.2f, 2.6f, 4.0f};
        for (int k = 0; k < cx.length; k++) {
            float spread = cx[k] / 4.0f;
            head.addOrReplaceChild("crest_" + k, CubeListBuilder.create().texOffs(0, 44).addBox(-0.5f, -11.0f, -1.0f, 1.0f, 11.0f, 2.0f),
                    PartPose.offsetAndRotation(cx[k], -3.0f + Math.abs(spread) * 2.0f, -1.5f, -0.8f + Math.abs(spread) * 0.1f, 0.0f, spread * 0.7f));
        }
        // 뺨 가시: 옆뒤로 뻗는다
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 2; k++) {
                head.addOrReplaceChild("cheek_" + (side < 0 ? "l" : "r") + k, CubeListBuilder.create().texOffs(0, 44).addBox(-0.5f, -11.0f, -1.0f, 1.0f, 11.0f, 2.0f),
                        PartPose.offsetAndRotation(side * 4.0f, 0.5f + k * 2.0f, -3.0f + k * 2.0f, -0.7f, 0.0f, side * (1.3f + k * 0.2f)));
            }
        }
        CubeListBuilder jaw = CubeListBuilder.create().texOffs(84, 12).addBox(-3.0f, 0.0f, -8.0f, 6.0f, 2.0f, 8.0f);
        for (float z : new float[]{-7.5f, -5.5f, -3.5f}) {                            // 아랫니
            jaw.texOffs(30, 20).addBox(-2.5f, -1.0f, z, 1.0f, 1.0f, 1.0f);
            jaw.texOffs(30, 20).addBox(1.5f, -1.0f, z, 1.0f, 1.0f, 1.0f);
        }
        head.addOrReplaceChild("jaw", jaw, PartPose.offset(0.0f, 2.0f, -10.0f));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 30).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 8.0f), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(ImugiRenderState s) {
        super.setupAnim(s);
        float[][] p = ImugiBody.points(s.waveTime, s.bossState, s.stateAge, s.drop);
        for (int i = 0; i < SEGS; i++) aim(this.segs[i], p[i], p[i + 1], true);
        // 머리: 목에서 앞쪽(0 쪽)으로
        float[] dir = {p[0][0] - p[1][0], p[0][1] - p[1][1], p[0][2] - p[1][2]};
        float[] ahead = {p[0][0] + dir[0], p[0][1] + dir[1], p[0][2] + dir[2]};
        aim(this.head, p[0], ahead, false);
        this.head.yRot += Mth.PI;
        this.head.xRot = -this.head.xRot;
        this.head.xScale = this.head.yScale = this.head.zScale = 1.25f;   // 목보다 큰 머리
        int st = s.bossState;
        float open = 0.08f + Mth.sin(s.ageInTicks * 0.05f) * 0.04f;
        if (st == ImugiEntity.REAR || st == ImugiEntity.CONSTRICT || st == ImugiEntity.TAIL_WINDUP || st == ImugiEntity.TAIL_EXPOSED) {
            open = 0.42f + Mth.sin(s.ageInTicks * 0.07f) * 0.1f;   // 몸을 세우면 아가리를 벌리고 으르렁댄다
        }
        if (st == ImugiEntity.FANG) open = s.stateAge < ImugiEntity.FANG_WINDUP ? 1.0f : 0.2f;
        else if (st == ImugiEntity.REND) open = s.stateAge < 6 ? 0.7f : 0.1f;
        else if (st == ImugiEntity.JET) open = 0.6f;
        else if (st == ImugiEntity.ASCEND) open = 0.4f;
        this.jaw.xRot = open;
        int n = ImugiBody.N;
        float[] last = p[n - 1], prev = p[n - 2];
        float[] beyond = {last[0] + (last[0] - prev[0]), last[1] + (last[1] - prev[1]), last[2] + (last[2] - prev[2])};
        aim(this.tail, last, beyond, false);
    }

    private static void aim(ModelPart part, float[] a, float[] b, boolean stretch) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        part.x = a[0];
        part.y = a[1];
        part.z = a[2];
        part.xRot = (float) Math.asin(Mth.clamp(-dy / Math.max(1.0e-4f, len), -1.0f, 1.0f));
        part.yRot = (float) Mth.atan2(dx, dz);
        part.zRot = 0.0f;
        if (stretch) part.zScale = len / ImugiBody.SEG;
    }
}
