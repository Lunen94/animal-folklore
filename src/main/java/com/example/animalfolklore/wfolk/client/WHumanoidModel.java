package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 2묶음 사람꼴 열한 종 (텍스처 64x64, 기본 뼈대는 머리 8·몸 8x12x4·팔다리 4x12x4, 작은 종은 렌더러에서 줄인다).
 * 종마다 붙는 것: 스나카케바바(쪽진 머리·긴 옷, 굽은 허리) · 키키모라(닭부리·볏·긴 치마) · 우피르(박쥐 날개) · 코볼트(뾰족 두건·곡괭이)
 * · 브라우니(덥수룩한 머리·수염) · 레프러콘(높은 모자·수염) · 사시(붉은 모자, 외다리) · 코로폭쿠루(머위 잎) · 알룩스(깃털)
 * · 토콜로셰(큰 귀) · 칼루팔릭(긴 머리·등 주머니). UV는 tools/wfolk_gen.py 와 같아야 한다.
 */
public class WHumanoidModel extends EntityModel<WfolkRenderState> {
    public enum Kind { SUNAKAKE, KIKIMORA, UPIR, KOBOLD, BROWNIE, LEPRECHAUN, SACI, KORPOKKUR, ALUX, TOKOLOSHE, QALUPALIK, DVERGR, MUSPEL, HEL_DEAD, DOKKAEBI, KRAMPUS, CURUPIRA, ASWANG, UTTURI, JEOSEUNG, MINOTAUR, GANGLOT, GANGLATI, HRYMR, MODGUDR, HEL_DEMON, HEL_WARRIOR, HEL_GODDESS, ODIN, THOR, LOKI }

    public static ModelLayerLocation layer(Kind k) {
        return new ModelLayerLocation(AnimalFolklore.id(switch (k) {
            case SUNAKAKE -> "sunakake_baba";
            case MUSPEL -> "muspel_minion";
            case JEOSEUNG -> "jeoseung_saja";
            case HEL_GODDESS -> "hel";
            case ODIN -> "odin";
            default -> k.name().toLowerCase(java.util.Locale.ROOT);
        }), "main");
    }

    private final Kind kind;
    private final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg;
    private final ModelPart rightWing, leftWing, leaf, tongue, beanArmor;

    public WHumanoidModel(ModelPart root, Kind kind) {
        super(root);
        this.kind = kind;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        boolean wings = kind == Kind.UPIR || kind == Kind.ASWANG || kind == Kind.HEL_DEMON;
        this.rightWing = wings ? this.body.getChild("right_wing") : null;
        this.leftWing = wings ? this.body.getChild("left_wing") : null;
        this.beanArmor = kind == Kind.UTTURI ? this.body.getChild("bean_armor") : null;
        this.tongue = kind == Kind.ASWANG || kind == Kind.KRAMPUS ? this.head.getChild("tongue") : null;
        this.leaf = kind == Kind.KORPOKKUR ? this.rightArm.getChild("leaf") : null;
    }

    public static LayerDefinition create(Kind k) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.ZERO);
        boolean slim = k == Kind.HEL_GODDESS;   // 가는 팔 (3 폭)
        PartDefinition rArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(slim ? -2 : -3, -2, -2, slim ? 3 : 4, 12, 4), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, slim ? 3 : 4, 12, 4), PartPose.offset(5, 2, 0));
        boolean oneLeg = k == Kind.SACI;
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(oneLeg ? 0 : -1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", oneLeg ? CubeListBuilder.create() : CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(1.9f, 12, 0));
        switch (k) {
            case SUNAKAKE -> {
                head.addOrReplaceChild("bun", CubeListBuilder.create().texOffs(32, 0).addBox(-2, -3, -2, 4, 3, 4), PartPose.offset(0, -8, 2));
                body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 0, -2.5f, 9, 12, 5), PartPose.offset(0, 10, 0));
            }
            case KIKIMORA -> {
                head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -1, -3, 2, 2, 3), PartPose.offsetAndRotation(0, -3, -4, 0.3f, 0, 0));
                head.addOrReplaceChild("comb", CubeListBuilder.create().texOffs(42, 0).addBox(-0.5f, -3, -2, 1, 3, 4), PartPose.offset(0, -8, 0));
                body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 0, -2.5f, 9, 12, 5), PartPose.offset(0, 10, 0));
            }
            case UPIR -> {
                body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 32).addBox(-12, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(-1, 1, 2, 0, 0.5f, 0));
                body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 32).mirror().addBox(0, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(1, 1, 2, 0, -0.5f, 0));
            }
            case KOBOLD -> {
                PartDefinition hood = head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -3, -4.5f, 9, 3, 9), PartPose.offset(0, -7, 0));
                hood.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(36, 32).addBox(-2, -3, -2, 4, 3, 4), PartPose.offsetAndRotation(0, -3, 1, -0.3f, 0, 0));
                PartDefinition pick = rArm.addOrReplaceChild("pick", CubeListBuilder.create().texOffs(52, 32).addBox(-0.5f, -5, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                pick.addOrReplaceChild("pick_head", CubeListBuilder.create().texOffs(36, 40).addBox(-3, 0, -0.5f, 6, 1, 1), PartPose.offset(0, -5, 0));
            }
            case BROWNIE -> {
                head.addOrReplaceChild("mop", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -3, -4.5f, 9, 3, 9), PartPose.offset(0, -6.5f, 0));
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(36, 32).addBox(-3, 0, -0.5f, 6, 4, 1), PartPose.offset(0, -2, -4.6f));   // 얼굴보다 살짝 앞 (겹치면 깜빡임)
            }
            case LEPRECHAUN -> {
                PartDefinition brim = head.addOrReplaceChild("brim", CubeListBuilder.create().texOffs(0, 32).addBox(-5, 0, -5, 10, 1, 10), PartPose.offset(0, -9, 0));
                brim.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(40, 32).addBox(-3, -5, -3, 6, 5, 6), PartPose.ZERO);
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(0, 44).addBox(-4, 0, -0.5f, 8, 4, 1), PartPose.offset(0, -2, -4.6f));   // 얼굴보다 살짝 앞 (겹치면 깜빡임)
            }
            case SACI -> {
                PartDefinition cap = head.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -3, -4.5f, 9, 3, 9), PartPose.offset(0, -6.5f, 0));
                cap.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(36, 32).addBox(-1.5f, -3, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(0, -3, 2, -0.6f, 0, 0));
            }
            case KORPOKKUR -> {
                PartDefinition stem = rArm.addOrReplaceChild("leaf", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, 0, -0.5f, 1, 14, 1), PartPose.offset(-1, 9, 0));
                stem.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(4, 32).addBox(-7, 0, -7, 14, 1, 14), PartPose.offset(0, 14, 0));
            }
            case ALUX -> head.addOrReplaceChild("feather", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, -5, -1, 1, 5, 2), PartPose.offsetAndRotation(0, -8, 2, -0.3f, 0, 0));
            case TOKOLOSHE -> {
                head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(0, 32).addBox(-3, -2, -0.5f, 3, 4, 1), PartPose.offsetAndRotation(-4, -5, 0, 0, 0, -0.3f));
                head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0, -2, -0.5f, 3, 4, 1), PartPose.offsetAndRotation(4, -5, 0, 0, 0, 0.3f));
            }
            case DVERGR -> {
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(0, 32).addBox(-4, 0, -0.5f, 8, 8, 1), PartPose.offset(0, -3, -4.6f));   // 얼굴보다 살짝 앞 (겹치면 깜빡임)
                head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(18, 32).addBox(-4.5f, -2, -4.5f, 9, 2, 9), PartPose.offset(0, -7, 0));
                PartDefinition ham = rArm.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(56, 32).addBox(-0.5f, -5, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                ham.addOrReplaceChild("hammer_head", CubeListBuilder.create().texOffs(0, 44).addBox(-2, -1.5f, -1.5f, 4, 3, 3), PartPose.offset(0, -5, 0));
            }
            case MUSPEL -> {
                head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(0, 32).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(-3, -7, 0, 0, 0, -0.4f));
                head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(3, -7, 0, 0, 0, 0.4f));
            }
            case HEL_DEAD -> body.addOrReplaceChild("rags", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 0, -2.5f, 9, 6, 5), PartPose.offset(0, 9, 0));
            case DOKKAEBI -> {   // 한국 도깨비: 삐죽삐죽 뻗친 검은 머리, 덥수룩한 수염, 흰 바지저고리, 나무 방망이 (뿔·호피 없음)
                float[][] tufts = {{-3, -8, -2, -0.3f, 0, -0.6f}, {0, -8, -2.5f, -0.5f, 0, 0}, {3, -8, -2, -0.3f, 0, 0.6f}, {-2, -8, 1.5f, 0.5f, 0, -0.4f}, {2, -8, 1.5f, 0.5f, 0, 0.4f}, {0, -8, 3, 0.8f, 0, 0}};
                for (int i = 0; i < tufts.length; i++) {
                    float[] t = tufts[i];
                    head.addOrReplaceChild("tuft" + i, CubeListBuilder.create().texOffs(0, 32).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(t[0], t[1], t[2], t[3], t[4], t[5]));
                }
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(8, 32).addBox(-4, 0, -0.5f, 8, 3, 1), PartPose.offset(0, -1, -4.6f));   // 얼굴보다 살짝 앞 (겹치면 깜빡임)
                PartDefinition club = rArm.addOrReplaceChild("club", CubeListBuilder.create().texOffs(26, 32).addBox(-1, -8, -1, 2, 8, 2), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                // 민무늬 나무 방망이: 자루에서 끝으로 갈수록 굵어지는 한 자루 (망치처럼 가로 머리를 달지 않는다)
                PartDefinition clubMid = club.addOrReplaceChild("club_mid", CubeListBuilder.create().texOffs(24, 46).addBox(-1.5f, -6, -1.5f, 3, 6, 3), PartPose.offset(0, -8, 0));
                clubMid.addOrReplaceChild("club_end", CubeListBuilder.create().texOffs(40, 46).addBox(-2, -7, -2, 4, 7, 4), PartPose.offset(0, -6, 0));
                root.getChild("right_leg").addOrReplaceChild("baji", CubeListBuilder.create().texOffs(36, 32).addBox(-2.5f, 0, -2.5f, 5, 9, 5), PartPose.ZERO);    // 펑퍼짐한 바지
                root.getChild("left_leg").addOrReplaceChild("baji", CubeListBuilder.create().texOffs(36, 32).mirror().addBox(-2.5f, 0, -2.5f, 5, 9, 5), PartPose.ZERO);
            }
            case KRAMPUS -> {
                head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(0, 32).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(-3, -7, 1, -0.5f, 0, -0.5f));
                head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(3, -7, 1, -0.5f, 0, 0.5f));
                head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, -1.5f, -4.2f, -0.2f, 0, 0));
                body.addOrReplaceChild("fur", CubeListBuilder.create().texOffs(12, 32).addBox(-4.5f, 0, -2.5f, 9, 6, 5), PartPose.offset(0, 9, 0));
            }
            case CURUPIRA -> {
                head.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -3, -1, 9, 6, 6), PartPose.offset(0, -7, 0));
                root.getChild("right_leg").addOrReplaceChild("foot", CubeListBuilder.create().texOffs(30, 32).addBox(-2, 0, 0, 4, 2, 3), PartPose.offset(0, 10, 2));
                root.getChild("left_leg").addOrReplaceChild("foot", CubeListBuilder.create().texOffs(30, 32).addBox(-2, 0, 0, 4, 2, 3), PartPose.offset(0, 10, 2));
            }
            case ASWANG -> {
                body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 32).addBox(-12, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(-1, 1, 2, 0, 0.5f, 0));
                body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 32).mirror().addBox(0, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(1, 1, 2, 0, -0.5f, 0));
                head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, -0.5f, -8, 1, 1, 8), PartPose.offset(0, -1.5f, -4));
            }
            case UTTURI -> {
                body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 32).addBox(-4, 0, 0, 4, 6, 1), PartPose.offsetAndRotation(-4, 2, 1, 0, 0.4f, 0.2f));
                body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0, 0, 0, 4, 6, 1), PartPose.offsetAndRotation(4, 2, 1, 0, -0.4f, -0.2f));
                head.addOrReplaceChild("topknot", CubeListBuilder.create().texOffs(10, 32).addBox(-1, -2, -1, 2, 2, 2), PartPose.offset(0, -8, 0));
                body.addOrReplaceChild("bean_armor", CubeListBuilder.create().texOffs(18, 32).addBox(-4.5f, -0.5f, -2.5f, 9, 13, 5), PartPose.ZERO);
                // 완전체(콩 갑옷)에서만 보이는 것들: 크게 펼친 날개, 어깨받이, 팔토시·바지 덧옷, 오른손 환도
                body.addOrReplaceChild("great_wing_r", CubeListBuilder.create().texOffs(0, 50).addBox(-8, -10, 0, 8, 12, 1), PartPose.offsetAndRotation(-1.5f, 4, 2.6f, 0.15f, 0.5f, 0.35f));
                body.addOrReplaceChild("great_wing_l", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0, -10, 0, 8, 12, 1), PartPose.offsetAndRotation(1.5f, 4, 2.6f, 0.15f, -0.5f, -0.35f));
                rArm.addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(18, 50).addBox(-3.5f, -2.6f, -2.5f, 5, 2, 5), PartPose.ZERO);
                root.getChild("left_arm").addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(18, 50).mirror().addBox(-1.5f, -2.6f, -2.5f, 5, 2, 5), PartPose.ZERO);
                rArm.addOrReplaceChild("sleeve", CubeListBuilder.create().texOffs(32, 0).addBox(-3, -2, -2, 4, 12, 4, new CubeDeformation(0.25f)), PartPose.ZERO);
                root.getChild("left_arm").addOrReplaceChild("sleeve", CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-1, -2, -2, 4, 12, 4, new CubeDeformation(0.25f)), PartPose.ZERO);
                root.getChild("right_leg").addOrReplaceChild("pants", CubeListBuilder.create().texOffs(48, 0).addBox(-2, 0, -2, 4, 12, 4, new CubeDeformation(0.3f)), PartPose.ZERO);
                root.getChild("left_leg").addOrReplaceChild("pants", CubeListBuilder.create().texOffs(48, 0).mirror().addBox(-2, 0, -2, 4, 12, 4, new CubeDeformation(0.3f)), PartPose.ZERO);
                PartDefinition sword = rArm.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(52, 32).addBox(-0.5f, -1, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-1, 10, -1, 1.2f, 0, 0));
                sword.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(46, 44).addBox(-1.5f, -1.5f, -1.5f, 3, 1, 3), PartPose.ZERO);
                sword.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(46, 32).addBox(-0.5f, -11.5f, -1, 1, 10, 2), PartPose.ZERO);
            }
            case JEOSEUNG -> {
                PartDefinition brim = head.addOrReplaceChild("brim", CubeListBuilder.create().texOffs(0, 32).addBox(-6, 0, -6, 12, 1, 12), PartPose.offset(0, -8.5f, 0));
                brim.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(48, 32).addBox(-2, -3, -2, 4, 3, 4), PartPose.ZERO);
                body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 48).addBox(-4.5f, 0, -2.5f, 9, 10, 5), PartPose.offset(0, 11, 0));
            }
            case MINOTAUR -> {
                head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(0, 32).addBox(-6, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(-3, -6, 0, 0, 0, 0.4f));
                head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(3, -6, 0, 0, 0, -0.4f));
                head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(16, 32).addBox(-2, -3, -2, 4, 3, 2), PartPose.offset(0, -1, -4));
                body.addOrReplaceChild("loincloth", CubeListBuilder.create().texOffs(28, 32).addBox(-4.5f, 0, -2.5f, 9, 4, 5), PartPose.offset(0, 10, 0));
            }
            case GANGLOT -> {   // 헬의 하녀: 긴 머리 여인, 땅까지 내려오는 민무늬 흰 토가 (한쪽 어깨로 걸친 주름 자락)
                head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.5f, -4.5f, 9, 2, 9), PartPose.ZERO);
                head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(36, 32).addBox(-4.5f, -5, 2.5f, 9, 14, 2), PartPose.ZERO);   // 등까지 내려온 긴 머리
                body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5f, 0, -2.5f, 9, 12, 5), PartPose.offset(0, 10, 0));
                body.addOrReplaceChild("drape", CubeListBuilder.create().texOffs(28, 46).addBox(-1.5f, 0, -2.6f, 3, 13, 5), PartPose.offsetAndRotation(-3.5f, -0.5f, 0, 0, 0, -0.55f));
            }
            case GANGLATI -> {   // 헬의 하인: 짧은 머리 사내, 무릎까지 오는 민무늬 흰 토가 (한쪽 어깨로 걸친 주름 자락)
                body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5f, 0, -2.5f, 9, 7, 5), PartPose.offset(0, 10, 0));
                body.addOrReplaceChild("drape", CubeListBuilder.create().texOffs(28, 46).addBox(-1.5f, 0, -2.6f, 3, 13, 5), PartPose.offsetAndRotation(-3.5f, -0.5f, 0, 0, 0, -0.55f));
            }
            case HRYMR -> {   // 서리 거인 선봉장: 중갑, 얼음 가시 돋은 어깨갑, 털 목도리, 두 팔에 두꺼운 큰 방패 (칼 없이 방패로 들이받는다)
                head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.5f, -4.5f, 9, 4, 9), PartPose.ZERO);
                head.addOrReplaceChild("nasal", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5f, 0, -1, 1, 4, 1), PartPose.offset(0, -5, -4.6f));
                body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(32, 45).addBox(-5, -1, -3, 10, 2, 6), PartPose.offset(0, 0.5f, 0));
                body.addOrReplaceChild("tasset", CubeListBuilder.create().texOffs(24, 53).addBox(-4.5f, 0, -2.5f, 9, 4, 5), PartPose.offset(0, 10, 0));
                for (String side : new String[]{"r", "l"}) {
                    boolean r = side.equals("r");
                    PartDefinition arm = root.getChild(r ? "right_arm" : "left_arm");
                    PartDefinition pad = arm.addOrReplaceChild(side + "_pauldron", CubeListBuilder.create().texOffs(40, 32).addBox(-3, -2.5f, -3, 6, 4, 6), PartPose.offset(r ? -1 : 1, -1, 0));
                    pad.addOrReplaceChild(side + "_spike0", CubeListBuilder.create().texOffs(24, 45).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(r ? -1.5f : 1.5f, -2.5f, -1, 0.2f, 0, r ? -0.5f : 0.5f));
                    pad.addOrReplaceChild(side + "_spike1", CubeListBuilder.create().texOffs(24, 45).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(r ? -1 : 1, -2.5f, 1.5f, -0.35f, 0, r ? -0.3f : 0.3f));
                    arm.addOrReplaceChild(side + "_shield", CubeListBuilder.create().texOffs(0, 45).addBox(-5, -7, -2, 10, 14, 2), PartPose.offset(r ? -1 : 1, 7, -2.2f));   // 두께 있는 큰 방패
                }
            }
            case MODGUDR -> {   // 걀라르브루의 수문장: 헝클어진 긴 머리, 두 손에 도끼
                head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.5f, -1.5f, 9, 14, 7), PartPose.ZERO);   // 앞면이 몸·팔 앞면과 겹치지 않게 반 칸 뒤로
                for (String side : new String[]{"r", "l"}) {
                    PartDefinition arm = root.getChild(side.equals("r") ? "right_arm" : "left_arm");
                    PartDefinition haft = arm.addOrReplaceChild(side + "_axe", CubeListBuilder.create().texOffs(32, 32).addBox(-0.5f, -11, -0.5f, 1, 14, 1), PartPose.offsetAndRotation(side.equals("r") ? -1 : 1, 9, -1, Mth.HALF_PI, 0, 0));
                    PartDefinition socket = haft.addOrReplaceChild(side + "_axe_socket", CubeListBuilder.create().texOffs(36, 32).addBox(-1, -1.5f, -1, 2, 3, 2), PartPose.offset(0, -9.5f, 0));
                    socket.addOrReplaceChild(side + "_axe_head", CubeListBuilder.create().texOffs(44, 32).addBox(-0.5f, -3.5f, -6, 1, 7, 6), PartPose.offset(0, 0, -1));   // 수염 도끼날 (모양은 텍스처의 투명으로)
                }
                body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(32, 48).addBox(-4.5f, 0, -2.5f, 9, 6, 5), PartPose.offset(0, 10, 0));
            }
            case HEL_DEMON -> {   // 헬을 따르는 작은 악마: 뿔, 박쥐 날개, 갈래 꼬리, 쇠스랑
                head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(0, 32).addBox(-1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(-2.5f, -7.5f, -1, -0.3f, 0, -0.35f));
                head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(2.5f, -7.5f, -1, -0.3f, 0, 0.35f));
                body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 32).addBox(-12, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(-1, 1, 2, 0, 0.5f, 0));
                body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 32).mirror().addBox(0, 0, 0, 12, 10, 1), PartPose.offsetAndRotation(1, 1, 2, 0, -0.5f, 0));
                PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5f, -0.5f, 0, 1, 1, 9), PartPose.offsetAndRotation(0, 10, 2, 0.6f, 0, 0));
                tail.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(20, 52).addBox(-1.5f, -0.5f, 0, 3, 1, 2), PartPose.offset(0, 0, 9));
                PartDefinition fork = rArm.addOrReplaceChild("fork", CubeListBuilder.create().texOffs(0, 42).addBox(-0.5f, -10, -0.5f, 1, 16, 1), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                fork.addOrReplaceChild("prongs", CubeListBuilder.create().texOffs(4, 42).addBox(-2, -3, -0.5f, 5, 1, 1), PartPose.offset(0, -10, 0));
            }
            case HEL_GODDESS -> {   // 헬: 반은 산 사람·반은 서리 낀 죽음의 여왕. 은빛 긴 머리, 검은 가지 관, 붉은 드레스와 털 망토, 푸른 불꽃 지팡이
                head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(28, 32).addBox(-4, 0, 0, 8, 14, 1), PartPose.offset(0, -8, 4.1f));
                head.addOrReplaceChild("lock_r", CubeListBuilder.create().texOffs(52, 32).addBox(-1, 0, -0.5f, 2, 8, 1), PartPose.offset(-3.4f, -6, -4.2f));
                head.addOrReplaceChild("lock_l", CubeListBuilder.create().texOffs(52, 32).mirror().addBox(-1, 0, -0.5f, 2, 8, 1), PartPose.offset(3.4f, -6, -4.2f));
                float[][] tine = {{-3.2f, -0.55f, 3}, {-1.6f, -0.25f, 4}, {0, 0, 5}, {1.6f, 0.25f, 4}, {3.2f, 0.55f, 3}};
                for (int i = 0; i < tine.length; i++) {
                    head.addOrReplaceChild("tine" + i, CubeListBuilder.create().texOffs(46, 32).addBox(-0.5f, -tine[i][2], -0.5f, 1, tine[i][2], 1),
                            PartPose.offsetAndRotation(tine[i][0], -7.8f, -1.5f, -0.15f, 0, tine[i][1]));
                }
                body.addOrReplaceChild("gown", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 0, -2.5f, 9, 13, 5), PartPose.offset(0, 10, 0));
                body.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 50).addBox(-5.5f, -0.5f, -3, 11, 3, 6), PartPose.ZERO);
                PartDefinition staff = rArm.addOrReplaceChild("staff", CubeListBuilder.create().texOffs(58, 32).addBox(-0.5f, -18, -0.5f, 1, 24, 1), PartPose.offsetAndRotation(-0.5f, 9, -1, 0.55f, 0, 0));
                staff.addOrReplaceChild("gem", CubeListBuilder.create().texOffs(46, 44).addBox(-1, -3, -1, 2, 3, 2), PartPose.offset(0, -18, 0));
            }
            case ODIN -> {   // 오딘: 황금 갑옷, 두 뿔 달린 황금 투구, 긴 흰 수염, 외눈(안대), 푸른 망토, 창 궁니르
                PartDefinition helm = head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.6f, -4.5f, 9, 3, 9), PartPose.ZERO);
                for (int sd = -1; sd <= 1; sd += 2) {
                    PartDefinition horn = helm.addOrReplaceChild(sd < 0 ? "horn_r" : "horn_l", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5f, -5, -0.5f, 1, 5, 1),
                            PartPose.offsetAndRotation(sd * 4.2f, -7.5f, 0, 0, 0, sd * 0.6f));
                    horn.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(40, 32).addBox(-0.5f, -4, -0.5f, 1, 4, 1), PartPose.offsetAndRotation(0, -4.8f, 0, 0, 0, -sd * 0.7f));
                }
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(0, 44).addBox(-4, 0, -0.5f, 8, 5, 1), PartPose.offset(0, -2.5f, -4.6f));
                body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(18, 44).addBox(-5, 0, 0, 10, 18, 1), PartPose.offsetAndRotation(0, 0.2f, 2.2f, 0.08f, 0, 0));
                rArm.addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(44, 38).addBox(-3.5f, -2.6f, -2.5f, 5, 3, 5), PartPose.ZERO);
                PartDefinition lArm = root.getChild("left_arm");
                lArm.addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(44, 38).mirror().addBox(-1.5f, -2.6f, -2.5f, 5, 3, 5), PartPose.ZERO);
                PartDefinition spear = rArm.addOrReplaceChild("spear", CubeListBuilder.create().texOffs(60, 0).addBox(-0.5f, -20, -0.5f, 1, 28, 1), PartPose.offsetAndRotation(-1, 9, -1, 0.55f, 0, 0));
                spear.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(40, 0).addBox(-2, -1, -0.5f, 4, 1, 1), PartPose.offset(0, -20, 0));
                spear.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5f, -6, -1.5f, 1, 6, 3), PartPose.offset(0, -21, 0));
            }
            case LOKI -> {   // 로키: 삐죽 솟은 붉은 머리, 뾰족한 귀, 높이 선 깃, 금빛 수 놓은 청록 장포 자락, 매듭지은 금빛 띠, 짧은 망토
                head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.5f, -4.5f, 9, 2, 9), PartPose.ZERO);
                float[][] spikes = {{-2.5f, -0.3f, 0.35f}, {0, -0.5f, 0}, {2.5f, -0.3f, -0.35f}, {-1.2f, -0.9f, 0.2f}, {1.4f, -0.9f, -0.2f}};
                for (int i = 0; i < spikes.length; i++)
                    head.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(36, 32).addBox(-1, -4, -1, 2, 4, 2),
                            PartPose.offsetAndRotation(spikes[i][0], -8.0f, -1.5f + i * 0.8f, spikes[i][1], 0, spikes[i][2]));
                for (int sd = -1; sd <= 1; sd += 2)
                    head.addOrReplaceChild(sd < 0 ? "ear_r" : "ear_l", CubeListBuilder.create().texOffs(44, 32).addBox(-0.5f, -3, -0.5f, 1, 3, 1),
                            PartPose.offsetAndRotation(sd * 4.3f, -3.5f, 0.5f, -0.3f, 0, sd * 1.0f));
                body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(0, 43).addBox(-4, -3, 0, 8, 3, 1), PartPose.offsetAndRotation(0, 0.5f, 1.4f, -0.2f, 0, 0));
                for (int sd = -1; sd <= 1; sd += 2)
                    body.addOrReplaceChild(sd < 0 ? "collar_r" : "collar_l", CubeListBuilder.create().texOffs(18, 43).addBox(-0.5f, -3, -2, 1, 3, 4), PartPose.offsetAndRotation(sd * 4.0f, 0.5f, -0.3f, 0, 0, sd * 0.3f));
                body.addOrReplaceChild("coat", CubeListBuilder.create().texOffs(0, 50).addBox(-4.5f, 0, -2.5f, 9, 9, 5), PartPose.offset(0, 10, 0));
                PartDefinition sash = body.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(28, 50).addBox(-4.5f, 0, -2.5f, 9, 2, 5), PartPose.offset(0, 8.5f, 0));
                sash.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(56, 50).addBox(-1, -0.5f, -0.5f, 2, 2, 1), PartPose.offset(1.5f, 1, -2.8f));
                sash.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(56, 53).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(1, 2, -2.8f, -0.1f, 0, 0.12f));
                sash.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(56, 53).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(2.3f, 2, -2.8f, -0.1f, 0, -0.1f));
                body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(40, 38).addBox(-5, 0, 0, 10, 11, 1), PartPose.offsetAndRotation(0, 0.3f, 2.2f, 0.12f, 0, 0));
            }
            case THOR -> {   // 토르: 날개 투구, 층층이 흘러내린 붉은 수염, 두 자락으로 나부끼는 붉은 망토와 둥근 망토 고리, 넓은 힘의 띠(메긴기외르드)와 둥근 금 버클, 가죽 팔목 보호대, 묠니르
                PartDefinition helm = head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -8.6f, -4.5f, 9, 3, 9), PartPose.ZERO);
                for (int sd = -1; sd <= 1; sd += 2) {
                    PartDefinition wing = helm.addOrReplaceChild(sd < 0 ? "wing_r" : "wing_l", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5f, -5, 0, 1, 5, 4),
                            PartPose.offsetAndRotation(sd * 4.6f, -6.5f, -1.5f, 0.35f, 0, sd * 0.25f));
                    wing.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(46, 32).addBox(-0.5f, -3, 0, 1, 3, 3), PartPose.offsetAndRotation(0, -4.5f, 1.5f, 0.5f, 0, 0));
                }
                head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(0, 44).addBox(-4, 0, -1, 8, 4, 2), PartPose.offset(0, -3, -4.4f));          // 볼까지 덮은 수염
                head.addOrReplaceChild("beard_mid", CubeListBuilder.create().texOffs(20, 44).addBox(-3, 0, -1, 6, 3, 2), PartPose.offsetAndRotation(0, 1, -4.4f, 0.12f, 0, 0));   // 턱 아래로
                head.addOrReplaceChild("beard_tip", CubeListBuilder.create().texOffs(36, 44).addBox(-1.5f, 0, -1, 3, 2, 2), PartPose.offsetAndRotation(0, 3.8f, -4.1f, 0.2f, 0, 0));
                head.addOrReplaceChild("moustache", CubeListBuilder.create().texOffs(46, 44).addBox(-3, 0, -0.5f, 6, 1, 1), PartPose.offset(0, -3.4f, -5.2f));
                PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 50).addBox(-5, 0, 0, 10, 10, 1), PartPose.offsetAndRotation(0, 0.2f, 2.2f, 0.1f, 0, 0));
                cape.addOrReplaceChild("cape_low", CubeListBuilder.create().texOffs(22, 50).addBox(-5.5f, 0, 0, 11, 10, 1), PartPose.offsetAndRotation(0, 10, 0, 0.15f, 0, 0));
                for (int sd = -1; sd <= 1; sd += 2)
                    body.addOrReplaceChild(sd < 0 ? "clasp_r" : "clasp_l", CubeListBuilder.create().texOffs(46, 50).addBox(-1.5f, -1.5f, -0.5f, 3, 3, 1), PartPose.offset(sd * 3.0f, 1.5f, -2.4f));
                PartDefinition belt = body.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(32, 0).addBox(-4.5f, 0, -2.5f, 9, 2, 5), PartPose.offset(0, 9, 0));
                belt.addOrReplaceChild("buckle", CubeListBuilder.create().texOffs(46, 50).addBox(-1.5f, -1.5f, -0.5f, 3, 3, 1), PartPose.offset(0, 1, -2.7f));
                rArm.addOrReplaceChild("bracer", CubeListBuilder.create().texOffs(32, 7).addBox(-3.5f, 5.5f, -2.5f, 5, 4, 5), PartPose.ZERO);
                root.getChild("left_arm").addOrReplaceChild("bracer", CubeListBuilder.create().texOffs(32, 7).mirror().addBox(-1.5f, 5.5f, -2.5f, 5, 4, 5), PartPose.ZERO);
                PartDefinition ham = rArm.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(60, 32).addBox(-0.5f, -5, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                ham.addOrReplaceChild("hammer_head", CubeListBuilder.create().texOffs(46, 38).addBox(-2.5f, -1.5f, -1.5f, 5, 3, 3), PartPose.offset(0, -5, 0));
            }
            case HEL_WARRIOR -> {   // 헬의 망자 전사: 녹슨 투구와 칼, 해진 갑옷
                body.addOrReplaceChild("rags", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 0, -2.5f, 9, 6, 5), PartPose.offset(0, 9, 0));
                head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(0, 44).addBox(-4.5f, -8.5f, -4.5f, 9, 4, 9), PartPose.ZERO);
                PartDefinition sword = rArm.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5f, -1, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-1, 9, -1, Mth.HALF_PI, 0, 0));
                sword.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(40, 32).addBox(-1, -10, -0.5f, 2, 10, 1), PartPose.offset(0, -1, 0));
            }
            case QALUPALIK -> {
                head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 32).addBox(-4, 0, 0, 8, 14, 1), PartPose.offset(0, -8, 4));
                body.addOrReplaceChild("amauti", CubeListBuilder.create().texOffs(18, 32).addBox(-4, 0, 0, 8, 10, 3), PartPose.offset(0, 2, 2));
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float pos = s.walkAnimationPos, spd = s.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6662f) * spd;
        this.rightLeg.xRot = swing * 1.2f;
        this.leftLeg.xRot = -swing * 1.2f;
        this.rightArm.xRot = -swing * 0.9f;
        this.leftArm.xRot = swing * 0.9f;
        if (this.kind == Kind.SACI) this.rightLeg.xRot = Math.abs(swing) * 0.4f;      // 외다리로 콩콩
        if (this.kind == Kind.SUNAKAKE || this.kind == Kind.QALUPALIK || this.kind == Kind.HEL_DEAD || this.kind == Kind.HEL_WARRIOR) {                // 굽은 허리
            this.body.xRot = 0.35f;
            this.head.z = -2.5f;
            this.head.y = 1.0f;
            this.rightArm.z = this.leftArm.z = -2.0f;
        }
        if (this.kind == Kind.HEL_DEAD && s.hunting) {   // 두 팔을 앞으로 뻗고 걸어온다
            this.rightArm.xRot = -1.4f + Mth.sin(s.ageInTicks * 0.1f) * 0.05f;
            this.leftArm.xRot = -1.4f - Mth.sin(s.ageInTicks * 0.1f) * 0.05f;
        }
        if (s.attackTime > 0) {
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot -= a * 1.6f;
            if (this.kind == Kind.SUNAKAKE) this.rightArm.zRot = -a * 0.6f;              // 모래 뿌리기
            if (this.kind == Kind.DOKKAEBI) this.rightArm.xRot = -2.6f + a * 2.2f;           // 방망이를 치켜들었다 내리친다
            if (this.kind == Kind.MODGUDR) this.leftArm.xRot -= Mth.sin(Math.min(1.0f, s.attackTime * 1.6f) * Mth.PI) * 1.6f;   // 쌍도끼: 왼손이 뒤따라 내리친다
        }
        if (this.kind == Kind.ASWANG) {
            boolean beast = s.role >= 1;
            this.rightWing.visible = this.leftWing.visible = beast;
            this.tongue.visible = beast && (s.hunting || s.attackTime > 0);
            this.tongue.zScale = 1.0f + Mth.sin(s.attackTime * Mth.PI) * 1.5f;
            this.rightLeg.visible = this.leftLeg.visible = s.role != 2;
            if (s.role == 2) s.airborne = true;
        }
        if (this.beanArmor != null) {   // 아기장수 → 콩 갑옷을 입은 진짜 장수
            boolean full = s.role == 1;
            this.beanArmor.visible = full;
            this.body.getChild("right_wing").visible = this.body.getChild("left_wing").visible = !full;
            this.body.getChild("great_wing_r").visible = this.body.getChild("great_wing_l").visible = full;
            for (ModelPart arm : new ModelPart[]{this.rightArm, this.leftArm}) {
                arm.getChild("pauldron").visible = full;
                arm.getChild("sleeve").visible = full;
            }
            this.rightArm.getChild("sword").visible = full;
            this.rightLeg.getChild("pants").visible = this.leftLeg.getChild("pants").visible = full;
            if (full) {
                float flap = Mth.sin(s.ageInTicks * (s.airborne ? 0.5f : 0.08f)) * (s.airborne ? 0.35f : 0.06f);
                this.body.getChild("great_wing_r").yRot = 0.5f + flap;
                this.body.getChild("great_wing_l").yRot = -0.5f - flap;
                if (s.hunting) this.leftArm.xRot = -0.6f;   // 싸울 땐 왼손을 앞으로 뻗어 호령
            }
        }
        if (this.kind == Kind.MINOTAUR && s.role == 1) {   // 돌진: 머리를 낮춘다
            this.head.xRot = 0.7f;
        }
        if (this.kind == Kind.MODGUDR && s.role == 1) {   // 광란: 두 도끼를 번갈아 휘두르며 몸을 앞으로
            this.body.xRot = 0.25f;
            this.rightArm.xRot = -1.8f + Mth.sin(s.ageInTicks * 0.9f) * 1.2f;
            this.leftArm.xRot = -1.8f - Mth.sin(s.ageInTicks * 0.9f) * 1.2f;
        }
        if (this.kind == Kind.HRYMR) {   // 두 방패를 앞으로 세운 자세, 칠 때는 두 방패로 함께 밀어붙인다
            float bash = s.attackTime > 0 ? Mth.sin(s.attackTime * Mth.PI) : 0;
            this.rightArm.xRot = -0.55f - bash * 0.9f;
            this.leftArm.xRot = -0.55f - bash * 0.9f;
            this.rightArm.zRot = 0.08f;
            this.leftArm.zRot = -0.08f;
        }
        if (this.kind == Kind.ODIN) {   // 창을 세워 든 왕. 칠 때는 창을 앞으로 내지른다
            float a = s.attackTime > 0 ? Mth.sin(s.attackTime * Mth.PI) : 0;
            this.rightArm.xRot = -0.55f - a * 0.9f;
            this.rightArm.zRot = 0.05f;
            this.leftArm.xRot = s.hunting ? -0.9f : -0.1f + swing * 0.5f;
            this.leftArm.zRot = s.hunting ? -0.35f : -0.08f;
        }
        if (this.kind == Kind.HEL_GODDESS) {   // 곧게 선 여왕: 오른손엔 지팡이를 세워 들고, 왼손은 우아하게. 칠 때는 왼손을 뻗어 저주를 건다
            float a = s.attackTime > 0 ? Mth.sin(s.attackTime * Mth.PI) : 0;
            float breathe = Mth.sin(s.ageInTicks * 0.06f);
            this.rightLeg.xRot *= 0.4f;
            this.leftLeg.xRot *= 0.4f;
            this.rightArm.xRot = -0.55f + breathe * 0.03f - a * 0.5f;
            this.rightArm.zRot = 0.05f;
            this.leftArm.xRot = (s.hunting ? -1.1f : -0.12f + swing * 0.25f) - a * 1.2f;
            this.leftArm.zRot = s.hunting ? -0.25f : -0.12f;
            this.leftArm.yRot = s.hunting ? -0.2f : 0.0f;
            this.head.zRot = 0.06f;
            this.body.xRot = 0.0f;
        }
        if (this.kind == Kind.KRAMPUS) this.tongue.xRot = -0.2f + Mth.sin(s.ageInTicks * 0.15f) * 0.15f;
        if (this.rightWing != null) {
            float flap = s.airborne ? Mth.sin(s.ageInTicks * 0.9f) * 0.9f : 0.35f + Mth.sin(s.ageInTicks * 0.08f) * 0.1f;
            this.rightWing.yRot = flap;
            this.leftWing.yRot = -flap;
        }
        if (this.leaf != null) {
            this.rightArm.xRot = s.hiding ? -2.6f : -3.0f + Mth.sin(s.ageInTicks * 0.1f) * 0.05f;   // 잎을 머리 위로 든다
            if (s.hiding) {
                for (ModelPart p : new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm}) p.y += 5.0f;
                this.rightLeg.xRot = this.leftLeg.xRot = -1.5f;
                this.rightLeg.y = this.leftLeg.y = 17.0f;
                this.rightLeg.z = this.leftLeg.z = -3.0f;
            }
        }
        if (s.riding) {   // 바닐라 HumanoidModel 의 말 타기 자세: 다리를 벌려 앞으로, 팔은 고삐 쪽으로
            this.rightArm.xRot += -0.6283f;
            this.leftArm.xRot += -0.6283f;
            this.rightLeg.xRot = -1.4137f;
            this.rightLeg.yRot = 0.3142f;
            this.rightLeg.zRot = 0.0785f;
            this.leftLeg.xRot = -1.4137f;
            this.leftLeg.yRot = -0.3142f;
            this.leftLeg.zRot = -0.0785f;
        } else if (s.sitting) {
            for (ModelPart p : new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm}) p.y += 6.0f;
            this.rightLeg.xRot = this.leftLeg.xRot = -1.5f;
            this.rightLeg.y = this.leftLeg.y = 18.0f;
        }
    }
}
