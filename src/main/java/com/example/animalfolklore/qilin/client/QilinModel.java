package com.example.animalfolklore.qilin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.QilinGeo;
import com.example.animalfolklore.qilin.QilinEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 기린: 사슴 몸에 용의 머리, 오색 비늘과 불꽃 갈기. 모양은 tools/boss3d 에서 만든다. */
public class QilinModel extends EntityModel<QilinRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("qilin"), "main");
    private final Beast b;
    private final ModelPart[] mane, wisk = new ModelPart[2], fire = new ModelPart[4];
    private final ModelPart beard;

    public QilinModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, QilinGeo.PATHS, QilinGeo.RIG, "", root);
        this.mane = Parts.chain(root, QilinGeo.PATHS, "mane");
        this.beard = Parts.find(root, QilinGeo.PATHS, "beard0");
        String[] w = {"whisker_r", "whisker_l"}, f = {"cloud_r", "cloud_l", "cloudb_r", "cloudb_l"};
        for (int i = 0; i < 2; i++) this.wisk[i] = Parts.find(root, QilinGeo.PATHS, w[i]);
        for (int i = 0; i < 4; i++) this.fire[i] = Parts.find(root, QilinGeo.PATHS, f[i]);
    }

    public static LayerDefinition createBodyLayer() {
        return QilinGeo.layer();
    }

    @Override
    public void setupAnim(QilinRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.tailCurl += Mth.sin(t * 0.08f) * 0.02f;
        float age = s.castAge, k = BossPose.ease(age / 10.0f), shake = 0.0f, blaze = 0.0f;
        switch (s.cast) {
            case QilinEntity.KICK -> {                // 일어서서 앞발로 내려찬다
                float up = BossPose.ease(age / 7.0f), hit = Mth.clamp((age - 8.0f) / 4.0f, 0, 1), end = 1.0f - BossPose.ease((age - 13.0f) / 8.0f);
                b.rear(up * (1 - hit), 0.7f, 6.0f);
                b.hangY[0] += Mth.sin(t * 0.7f) * 2.0f;
                b.hangY[1] -= Mth.sin(t * 0.7f) * 2.0f;
                b.crouch(hit * end, 2.6f);
                b.neckX += 0.25f * hit * end;
                b.open += 0.4f * up * end;
            }
            case QilinEntity.DASH, QilinEntity.SCALES -> {
                b.gallop(t, 0.62f, 6.5f, 4.6f, k);
                b.neckX += 0.55f * k;
                b.headX -= 0.2f * k;
                b.tailX += 0.3f * k;
                blaze = k;
            }
            case QilinEntity.THUNDER -> {             // 뿔을 앞으로 겨눠 벼락을 모은다
                b.crouch(k, 2.4f);
                b.neckX += 0.75f * k;
                b.headX += 0.35f * k;
                b.dz += 1.5f * k;
                b.roll += Mth.sin(t * 2.6f) * 0.02f * k;
                blaze = k;
            }
            case QilinEntity.GALE -> {                // 숨을 들이켰다가 길게 울부짖는다
                float o = BossPose.ease((age - 14.0f) / 4.0f);
                b.dz += 2.0f * k * (1 - o) - 1.5f * o;
                b.pitch -= 0.14f * k;
                b.neckX -= 0.4f * k * (1 - o) - 0.35f * o;
                b.headX -= 0.25f * k * (1 - o);
                b.open += 0.15f * k + 0.95f * o;
                b.headZ += Mth.sin(t * 2.4f) * 0.05f * o;
            }
            case QilinEntity.MIASMA -> {              // 땅을 굴러 독기를 터뜨린다
                float hit = Mth.clamp((age - 18.0f) / 3.0f, 0, 1);
                b.rear(k * (1 - hit), 0.45f, 4.5f);
                b.crouch(hit * (1.0f - BossPose.ease((age - 28.0f) / 10.0f)), 2.6f);
                b.roll += Mth.sin(t * 2.5f) * 0.05f * k * (1 - hit);
                b.open += 0.6f * hit;
                shake = 0.3f * k;
            }
            case QilinEntity.FROST -> {               // 갈기를 세차게 턴다
                b.neckZ += Mth.sin(t * 0.9f) * 0.3f * k;
                b.headZ += Mth.sin(t * 0.9f - 0.7f) * 0.35f * k;
                b.neckX += 0.2f * k;
                shake = k;
            }
            case QilinEntity.GOLDEN -> {              // 우뚝 서서 앞발로 땅을 구른다
                float p = Mth.sin(t * 0.45f);
                b.lift[0] += Math.max(0.0f, p) * 5.5f * k;
                b.tz[0] -= 2.0f * k;
                b.dy -= 0.8f * k;
                b.neckX -= 0.3f * k;
                b.headX += 0.15f * k;
                blaze = k;
            }
            default -> {
                b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 4.6f, 3.4f);
                b.neckX += 0.18f * Math.min(1.0f, s.walkAnimationSpeed);
                b.pose(s.pose, t);
            }
        }
        for (int i = 0; i < this.mane.length; i++) {
            this.mane[i].yRot += Mth.sin(t * 0.16f - i * 0.7f) * 0.16f + Mth.sin(t * 0.9f - i * 0.5f) * 0.6f * shake;
            this.mane[i].xRot += Mth.sin(t * 0.13f - i * 0.5f) * 0.08f + 0.3f * blaze;
            this.mane[i].zScale = 1.0f + 0.1f * Mth.sin(t * 0.21f - i) + 0.45f * blaze;
        }
        for (int i = 0; i < 4; i++) {
            this.fire[i].zScale = 1.0f + 0.14f * Mth.sin(t * 0.25f + i * 1.6f) + 0.5f * blaze;
            this.fire[i].yRot += Mth.sin(t * 0.18f + i) * 0.08f;
        }
        this.wisk[0].yRot += Mth.sin(t * 0.09f) * 0.2f;
        this.wisk[1].yRot -= Mth.sin(t * 0.09f + 1.0f) * 0.2f;
        this.wisk[0].zRot += Mth.sin(t * 0.12f) * 0.1f;
        this.wisk[1].zRot -= Mth.sin(t * 0.12f + 0.6f) * 0.1f;
        this.beard.xRot += Mth.sin(t * 0.11f) * 0.12f - b.headX * 0.5f;
        b.apply(t);
    }
}
