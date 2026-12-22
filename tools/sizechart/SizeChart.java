import com.example.animalfolklore.aspido.client.AspidoModel;
import com.example.animalfolklore.aspido.client.AspidoRenderState;
import com.example.animalfolklore.client.model.*;
import com.example.animalfolklore.client.renderer.*;
import com.example.animalfolklore.entity.AzureDragonBody;
import com.example.animalfolklore.entity.BossScale;
import com.example.animalfolklore.imugi.ImugiBody;
import com.example.animalfolklore.imugi.ImugiEntity;
import com.example.animalfolklore.imugi.client.ImugiModel;
import com.example.animalfolklore.imugi.client.ImugiRenderState;
import com.example.animalfolklore.kraken.client.KrakenModel;
import com.example.animalfolklore.kraken.client.KrakenRenderState;
import com.example.animalfolklore.ghoul.client.GhoulModel;
import com.example.animalfolklore.nightfolk.client.*;
import com.example.animalfolklore.legend.client.*;
import com.example.animalfolklore.beast.client.*;
import com.example.animalfolklore.peril.client.*;
import com.example.animalfolklore.friend.client.*;
import com.example.animalfolklore.ghoul.client.GhoulRenderState;
import com.example.animalfolklore.mushroom.client.FolkRenderState;
import com.example.animalfolklore.mushroom.client.MushroomFolkModel;
import com.example.animalfolklore.mushroom.client.PeaModel;
import com.example.animalfolklore.palace.client.CatfishMinisterModel;
import com.example.animalfolklore.palace.client.DragonKingModel;
import com.example.animalfolklore.palace.client.PalaceRenderState;
import com.example.animalfolklore.qilin.client.QilinModel;
import com.example.animalfolklore.qilin.client.QilinRenderState;
import com.example.animalfolklore.sea.client.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 크기 비교 그림: 모든 몹 모델을 실제 렌더러 배율로 소프트웨어 렌더링해 PNG로 뽑는다 (게임 실행 없이).
 * java SizeChart <텍스처 폴더> <출력 폴더>
 * 출력: <id>.png (투명 배경, 1블록 = PPB 픽셀, 땅 = 그림 맨 아래에서 ground 픽셀) + chart.json
 */
public final class SizeChart {
    static final int PPB = 32;               // 1블록 = 32픽셀
    static final double YAW = Math.toRadians(-62), PITCH = Math.toRadians(10);

    record Entry(String id, String tex, float scale, Supplier<ModelPart> pose) {}

    static final List<Entry> ENTRIES = new ArrayList<>();
    static String texDir;

    static <S extends EntityRenderState> void add(String id, String tex, float scale, LayerDefinition layer,
                                                  Function<ModelPart, ? extends EntityModel<S>> ctor, Supplier<S> state) {
        ENTRIES.add(new Entry(id, tex, scale, () -> {
            EntityModel<S> m = ctor.apply(layer.bakeRoot());
            try {
                m.setupAnim(state.get());
            } catch (Throwable t) {
                System.out.println("  (setupAnim 실패, 기본 자세: " + id + " " + t + ")");
            }
            return m.root();
        }));
    }

    /** 렌더 상태를 모델의 setupAnim 인자 형으로 알아서 만든다. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void addM(String id, String tex, float scale, LayerDefinition layer, Function<ModelPart, ? extends EntityModel<?>> ctor) {
        addM(id, tex, scale, layer, ctor, -1);
    }

    /** role >= 0 이면 렌더 상태의 role 필드를 그 값으로 (예: 우투리 완전체). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void addM(String id, String tex, float scale, LayerDefinition layer, Function<ModelPart, ? extends EntityModel<?>> ctor, int role) {
        ENTRIES.add(new Entry(id, tex, scale, () -> {
            EntityModel m = ctor.apply(layer.bakeRoot());
            try {
                Class<?> st = null;
                for (Class<?> c = m.getClass(); c != null && st == null; c = c.getSuperclass()) {
                    for (java.lang.reflect.Method me : c.getDeclaredMethods()) {
                        if (me.getName().equals("setupAnim") && me.getParameterCount() == 1 && !me.isBridge() && !me.isSynthetic()) { st = me.getParameterTypes()[0]; break; }
                    }
                }
                Object state = st.getDeclaredConstructor().newInstance();
                if (role >= 0) {
                    for (Class<?> c = st; c != null; c = c.getSuperclass()) {
                        try { java.lang.reflect.Field f = c.getDeclaredField("role"); f.setAccessible(true); f.setInt(state, role); break; } catch (NoSuchFieldException ignored) { }
                    }
                }
                m.setupAnim((EntityRenderState) state);
            } catch (Throwable t) {
                System.out.println("  (setupAnim 실패, 기본 자세: " + id + " " + t + ")");
            }
            return m.root();
        }));
    }

    public static void main(String[] args) throws Exception {
        texDir = args[0];
        File out = new File(args[1]);
        out.mkdirs();
        float S = BossScale.S;
        add("chupacabra", "chupacabra", 1f, ChupacabraModel.createBodyLayer(), ChupacabraModel::new, ChupacabraRenderState::new);
        add("haetae", "haetae", 1f, HaetaeModel.createBodyLayer(), HaetaeModel::new, HaetaeRenderState::new);
        add("phoenix", "phoenix", 1f, PhoenixModel.createBodyLayer(), PhoenixModel::new, PhoenixRenderState::new);
        add("jiangshi", "jiangshi", 1f, JiangshiModel.createBodyLayer(), JiangshiModel::new, JiangshiRenderState::new);
        add("redcap", "redcap", 1f, RedcapModel.createBodyLayer(), RedcapModel::new, RedcapRenderState::new);
        add("bulgasari", "bulgasari", 1f, BulgasariModel.createBodyLayer(), BulgasariModel::new, BulgasariRenderState::new);
        add("vermilion_bird", "vermilion_bird", 6f * S, VermilionBirdModel.createBodyLayer(), VermilionBirdModel::new, () -> {
            VermilionBirdRenderState s = new VermilionBirdRenderState();
            s.perched = true;
            return s;
        });
        add("dokkaebi_fire", "dokkaebi_fire", 1f, DokkaebiFireModel.createBodyLayer(), DokkaebiFireModel::new, DokkaebiFireRenderState::new);
        add("kappa", "kappa", 1f, KappaModel.createBodyLayer(), KappaModel::new, KappaRenderState::new);
        add("eodukshini", "eodukshini", 1f, EodukshiniModel.createBodyLayer(), EodukshiniModel::new, EodukshiniRenderState::new);
        add("jackalope", "jackalope", 1f, JackalopeModel.createBodyLayer(), JackalopeModel::new, JackalopeRenderState::new);
        add("fire_rat", "fire_rat", 2.15f, FireRatModel.createBodyLayer(), FireRatModel::new, FireRatRenderState::new);
        add("black_tortoise", "black_tortoise", 10f * S, BlackTortoiseModel.createBodyLayer(), BlackTortoiseModel::new, BlackTortoiseRenderState::new);
        add("white_tiger", "white_tiger", 6f * S, WhiteTigerModel.createBodyLayer(), WhiteTigerModel::new, WhiteTigerRenderState::new);
        add("azure_dragon", "azure_dragon", AzureDragonBody.SCALE, AzureDragonModel.createBodyLayer(), AzureDragonModel::new, AzureDragonRenderState::new);
        add("jangsanbeom", "jangsanbeom", 1.6f, JangsanbeomModel.createBodyLayer(), JangsanbeomModel::new, LivingEntityRenderState::new);
        add("draugr", "draugr", 1.25f, DraugrModel.createBodyLayer(), DraugrModel::new, DraugrRenderState::new);
        add("water_ghost", "water_ghost", 1f, WaterGhostModel.createBodyLayer(), WaterGhostModel::new, WaterGhostRenderState::new);
        add("raiju", "raiju", (float) com.example.animalfolklore.entity.RaijuEntity.WEASEL_SCALE, RaijuModel.createBodyLayer(), RaijuModel::new, RaijuRenderState::new);
        add("raiju_wolf", "raiju", (float) com.example.animalfolklore.entity.RaijuEntity.WOLF_SCALE, RaijuModel.createBodyLayer(), RaijuModel::new, () -> {
            RaijuRenderState s = new RaijuRenderState();
            s.wolf = true;
            return s;
        });
        add("harpy", "harpy", 1.15f, HarpyModel.createBodyLayer(), HarpyModel::new, HarpyRenderState::new);
        add("poludnitsa", "poludnitsa", 1f, PoludnitsaModel.createBodyLayer(), PoludnitsaModel::new, PoludnitsaRenderState::new);
        add("ghoul", "ghoul", 1f, GhoulModel.createBodyLayer(), GhoulModel::new, GhoulRenderState::new);
        add("roc", "roc", 2.0f, RocModel.createBodyLayer(), RocModel::new, BeastRenderState::new);
        add("hundun", "hundun", 2.0f * 6.5f, HundunModel.createBodyLayer(), HundunModel::new, PerilRenderState::new);
        add("qiongqi", "qiongqi", 1.7f * 7.0f, QiongqiModel.createBodyLayer(), QiongqiModel::new, PerilRenderState::new);
        add("taowu", "taowu", 1.7f * 4.9f, TaowuModel.createBodyLayer(), TaowuModel::new, PerilRenderState::new);
        add("taotie", "taotie", 2.2f * 4.0f, TaotieModel.createBodyLayer(), TaotieModel::new, PerilRenderState::new);
        add("humbaba", "humbaba", 1.8f * 1.3f, HumbabaModel.createBodyLayer(), HumbabaModel::new, PerilRenderState::new);
        add("garuda", "garuda", 1.6f * 4.7f, GarudaModel.createBodyLayer(), GarudaModel::new, PerilRenderState::new);
        add("shun", "shun", 2.6f, ShunModel.createBodyLayer(), ShunModel::new, PerilRenderState::new);
        add("simurgh", "simurgh", 1.6f, SimurghModel.createBodyLayer(), SimurghModel::new, FriendRenderState::new);
        add("asena", "asena", 1.3f, AsenaModel.createBodyLayer(), AsenaModel::new, FriendRenderState::new);
        add("simurgh_totem", "simurgh_totem", 1.0f, SimurghTotemModel.createBodyLayer(), SimurghTotemModel::new, FriendRenderState::new);
        add("mokele_mbembe", "mokele_mbembe", 1.5f, MokeleModel.createBodyLayer(), MokeleModel::new, BeastRenderState::new);
        add("basilisk", "basilisk", 1.3f, BasiliskModel.createBodyLayer(), BasiliskModel::new, BeastRenderState::new);
        for (int st = 0; st <= 2; st++) {
            final int state = st;
            add(st == 0 ? "wyvern" : "wyvern_" + st, "wyvern", 1.7f, WyvernModel.createBodyLayer(), WyvernModel::new, () -> {
                BeastRenderState s = new BeastRenderState();
                s.wyvernState = state;
                return s;
            });
        }
        add("cockatrice", "cockatrice", 1.4f, CockatriceModel.createBodyLayer(), CockatriceModel::new, BeastRenderState::new);
        add("nue", "nue", 1.25f, NueModel.createBodyLayer(), NueModel::new, () -> {
            LegendRenderState s = new LegendRenderState();
            s.grounded = true;
            return s;
        });
        add("anansi", "anansi", 1.5f, AnansiModel.createBodyLayer(), AnansiModel::new, LegendRenderState::new);
        add("kelpie", "kelpie", 1f, KelpieModel.createBodyLayer(), KelpieModel::new, LegendRenderState::new);
        add("troll", "troll", 1.6f, TrollModel.createBodyLayer(), TrollModel::new, LegendRenderState::new);
        add("werewolf", "werewolf", 1.15f, WerewolfModel.createBodyLayer(), WerewolfModel::new, LegendRenderState::new);
        add("ningen", "ningen", 2.5f, NingenModel.createBodyLayer(), NingenModel::new, () -> {
            LegendRenderState s = new LegendRenderState();
            s.awake = true;
            return s;
        });
        add("gusnsae", "gusnsae", 1f, GusnsaeModel.createBodyLayer(), GusnsaeModel::new, NightfolkRenderState::new);
        add("nurikabe", "nurikabe", 1f, NurikabeModel.createBodyLayer(), NurikabeModel::new, NightfolkRenderState::new);
        add("egg_ghost", "egg_ghost", 1f, EggGhostModel.createBodyLayer(), EggGhostModel::new, () -> {
            NightfolkRenderState s = new NightfolkRenderState();
            s.turned = true;
            return s;
        });
        add("popobawa", "popobawa", 1f, PopobawaModel.createBodyLayer(), PopobawaModel::new, NightfolkRenderState::new);
        add("wendigo", "wendigo", 1f, WendigoModel.createBodyLayer(), WendigoModel::new, NightfolkRenderState::new);
        add("gumiho", "gumiho", 1f, GumihoModel.createBodyLayer(), GumihoModel::new, NightfolkRenderState::new);
        add("gumiho_fox", "gumiho", 1f, GumihoModel.createBodyLayer(), GumihoModel::new, () -> {
            NightfolkRenderState s = new NightfolkRenderState();
            s.fox = true;
            return s;
        });
        add("ghoul_revealed", "ghoul", 1f, GhoulModel.createBodyLayer(), GhoulModel::new, () -> {
            GhoulRenderState s = new GhoulRenderState();
            s.revealed = true;
            return s;
        });
        add("salamander", "salamander", 2.5f, SalamanderModel.createBodyLayer(), SalamanderModel::new, SalamanderRenderState::new);
        add("milk_cap", "milk_cap", 0.62f, MushroomFolkModel.createBodyLayer(), MushroomFolkModel::new, FolkRenderState::new);
        add("fly_agaric", "fly_agaric", 0.86f, MushroomFolkModel.createBodyLayer(), MushroomFolkModel::new, FolkRenderState::new);
        add("chanterelle", "chanterelle", 0.74f, MushroomFolkModel.createBodyLayer(), MushroomFolkModel::new, FolkRenderState::new);
        add("borovik", "borovik", 1.55f, MushroomFolkModel.createBodyLayer(), MushroomFolkModel::new, FolkRenderState::new);
        add("pea_soldier", "pea_soldier", 0.8f, PeaModel.createBodyLayer(), PeaModel::new, FolkRenderState::new);
        add("tsar_gorokh", "tsar_gorokh", 1.6f, PeaModel.createBodyLayer(), PeaModel::new, FolkRenderState::new);
        add("siren", "siren", 0.85f, MerfolkModel.createBodyLayer(), MerfolkModel::new, SeaMobRenderState::new);
        add("mermaid", "mermaid", 0.85f, MerfolkModel.createBodyLayer(), MerfolkModel::new, SeaMobRenderState::new);
        add("bu_darya", "bu_darya", 1.0f, BuDaryaModel.createBodyLayer(), BuDaryaModel::new, SeaMobRenderState::new);
        add("pincoya", "pincoya", 0.95f, PincoyaModel.createBodyLayer(), PincoyaModel::new, SeaMobRenderState::new);
        add("umibozu", "umibozu", 3.6f, UmibozuModel.createBodyLayer(), UmibozuModel::new, SeaMobRenderState::new);
        add("dragon_king", "dragon_king", 2.6f, DragonKingModel.createBodyLayer(), DragonKingModel::new, PalaceRenderState::new);
        add("catfish_minister", "catfish_minister", 0.86f, CatfishMinisterModel.createBodyLayer(), CatfishMinisterModel::new, PalaceRenderState::new);
        add("qilin", "qilin", 3.6f, QilinModel.createBodyLayer(), QilinModel::new, QilinRenderState::new);
        add("kraken", "kraken", 6.0f, KrakenModel.createBodyLayer(), KrakenModel::new, () -> {
            KrakenRenderState s = new KrakenRenderState();
            s.holding = true;
            return s;
        });
        add("imugi", "imugi", ImugiBody.SCALE, ImugiModel.createBodyLayer(), ImugiModel::new, () -> {
            ImugiRenderState s = new ImugiRenderState();
            s.bossState = ImugiEntity.REAR;
            s.stateAge = 40;
            return s;
        });
        add("aspidochelone", "aspidochelone", 4.0f, AspidoModel.createBodyLayer(), AspidoModel::new, AspidoRenderState::new);
        add("divine_dragon", "divine_dragon", AzureDragonBody.SCALE * 0.8f, AzureDragonModel.createBodyLayer(), AzureDragonModel::new, AzureDragonRenderState::new);
        add("luwu", "luwu", 2.4f * 3.5f, com.example.animalfolklore.midboss.client.LuwuModel.createBodyLayer(), com.example.animalfolklore.midboss.client.LuwuModel::new, com.example.animalfolklore.midboss.client.LuwuRenderState::new);
        add("bifang", "bifang", 3.0f * 2.1f, com.example.animalfolklore.midboss.client.BifangModel.createBodyLayer(), com.example.animalfolklore.midboss.client.BifangModel::new, com.example.animalfolklore.midboss.client.BifangRenderState::new);
        addM("sapsal", "sapsal", 1.0f, com.example.animalfolklore.kelite.client.SapsalModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.SapsalModel(r));
        addM("dokkaebi", "dokkaebi", 1.35f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.DOKKAEBI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.DOKKAEBI));
        addM("jiha_yeojanggun", "jiha_yeojanggun", 1.0f, com.example.animalfolklore.kfolk.client.JangseungModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.JangseungModel(r));
        addM("cheonha_daejanggun", "cheonha_daejanggun", 1.0f, com.example.animalfolklore.kfolk.client.JangseungModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.JangseungModel(r));
        addM("yongma", "yongma", 1.0f, com.example.animalfolklore.kelite.client.QuadBeastModel.create(false), r -> new com.example.animalfolklore.kelite.client.QuadBeastModel(r, false));
        addM("wanyudo", "wanyudo", 1.0f, com.example.animalfolklore.kelite.client.WheelModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.WheelModel(r));
        addM("kui", "kui", 1.0f, com.example.animalfolklore.kelite.client.KuiModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.KuiModel(r));
        addM("nure_onna", "nure_onna", 1.0f, com.example.animalfolklore.kelite.client.NureOnnaModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.NureOnnaModel(r));
        addM("centaur", "centaur", 1.0f, com.example.animalfolklore.kelite.client.QuadBeastModel.create(true), r -> new com.example.animalfolklore.kelite.client.QuadBeastModel(r, true));
        addM("black_shuck", "black_shuck", 1.3f, com.example.animalfolklore.kelite.client.BigDogModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.BigDogModel(r));
        addM("skoll", "skoll", 1.3f, com.example.animalfolklore.kelite.client.BigDogModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.BigDogModel(r));
        addM("hati", "hati", 1.3f, com.example.animalfolklore.kelite.client.BigDogModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.BigDogModel(r));
        addM("bunyip", "bunyip", 1.5f, com.example.animalfolklore.kelite.client.BigDogModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.BigDogModel(r));
        addM("amarok", "amarok", 1.7f, com.example.animalfolklore.uelite.client.AmarokModel.createBodyLayer(), r -> new com.example.animalfolklore.uelite.client.AmarokModel(r));
        addM("garm", "garm", 1.7f, com.example.animalfolklore.uelite.client.GarmModel.createBodyLayer(), r -> new com.example.animalfolklore.uelite.client.GarmModel(r));
        addM("fenrir", "fenrir", 2.2f * 4.2f, com.example.animalfolklore.norse.client.FenrirModel.createBodyLayer(), r -> new com.example.animalfolklore.norse.client.FenrirModel(r));
        addM("pooka", "pooka", 1.0f, com.example.animalfolklore.kelite.client.PookaModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.PookaModel(r));
        addM("gu", "gu", 2.0f, com.example.animalfolklore.kelite.client.GuModel.createBodyLayer(), r -> new com.example.animalfolklore.kelite.client.GuModel(r));
        addM("krampus", "krampus", 1.15f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KRAMPUS), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KRAMPUS));
        addM("curupira", "curupira", 0.85f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.CURUPIRA), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.CURUPIRA));
        addM("aswang", "aswang", 1.0f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ASWANG), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ASWANG));
        addM("utturi", "utturi", 0.75f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UTTURI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UTTURI));
        addM("utturi_full", "utturi", 1.3f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UTTURI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UTTURI), 1);
        addM("jeoseung_saja", "jeoseung_saja", 1.05f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.JEOSEUNG), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.JEOSEUNG));
        addM("minotaur", "minotaur", 1.45f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MINOTAUR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MINOTAUR));
        addM("baekdaek", "baekdaek", 1.1f, com.example.animalfolklore.kelite.client.QuadBeastModel.create(false), r -> new com.example.animalfolklore.kelite.client.QuadBeastModel(r, false));
        addM("olgoi_khorkhoi", "olgoi_khorkhoi", 1.0f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("son_gaksi", "son_gaksi", 1.0f, com.example.animalfolklore.kfolk.client.KHumanoidModel.sonGaksi(), r -> new com.example.animalfolklore.kfolk.client.KHumanoidModel(r, true, true));
        addM("mongdal_ghost", "mongdal_ghost", 1.0f, com.example.animalfolklore.kfolk.client.KHumanoidModel.mongdal(), r -> new com.example.animalfolklore.kfolk.client.KHumanoidModel(r, false, true));
        addM("gaekgwi", "gaekgwi", 1.0f, com.example.animalfolklore.kfolk.client.KHumanoidModel.gaekgwi(), r -> new com.example.animalfolklore.kfolk.client.KHumanoidModel(r, false, false));
        addM("agwi", "agwi", 1.0f, com.example.animalfolklore.kfolk.client.KHumanoidModel.agwi(), r -> new com.example.animalfolklore.kfolk.client.KHumanoidModel(r, false, true));
        addM("broom_dokkaebi", "broom_dokkaebi", 1.0f, com.example.animalfolklore.kfolk.client.BroomModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.BroomModel(r));
        addM("ampaengi", "ampaengi", 1.0f, com.example.animalfolklore.kfolk.client.AmpaengiModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.AmpaengiModel(r));
        addM("jangseung", "jangseung", 1.0f, com.example.animalfolklore.kfolk.client.JangseungModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.JangseungModel(r));
        addM("byeoljubu", "byeoljubu", 1.0f, com.example.animalfolklore.kfolk.client.ByeoljubuModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.ByeoljubuModel(r));
        addM("giant_centipede", "giant_centipede", 1.0f, com.example.animalfolklore.kfolk.client.CentipedeModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.CentipedeModel(r));
        addM("giant_serpent", "giant_serpent", 1.0f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("giant_toad", "giant_toad", 1.0f, com.example.animalfolklore.kfolk.client.ToadModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.ToadModel(r));
        addM("sunakake_baba", "sunakake_baba", 0.85f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SUNAKAKE), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SUNAKAKE));
        addM("kikimora", "kikimora", 0.85f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KIKIMORA), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KIKIMORA));
        addM("upir", "upir", 1.0f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UPIR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.UPIR));
        addM("kobold", "kobold", 0.55f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KOBOLD), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KOBOLD));
        addM("brownie", "brownie", 0.5f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.BROWNIE), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.BROWNIE));
        addM("leprechaun", "leprechaun", 0.5f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.LEPRECHAUN), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.LEPRECHAUN));
        addM("saci", "saci", 0.7f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SACI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SACI));
        addM("korpokkur", "korpokkur", 0.32f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KORPOKKUR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.KORPOKKUR));
        addM("alux", "alux", 0.4f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ALUX), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ALUX));
        addM("tokoloshe", "tokoloshe", 0.55f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.TOKOLOSHE), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.TOKOLOSHE));
        addM("qalupalik", "qalupalik", 0.9f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.QALUPALIK), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.QALUPALIK));
        addM("dvergr", "dvergr", 0.62f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.DVERGR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.DVERGR));
        addM("muspel_minion", "muspel_minion", 1.05f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MUSPEL), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MUSPEL));
        addM("hel_dead", "hel_dead", 1.0f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_DEAD), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_DEAD));
        addM("fafnir", "fafnir", 2.4f, com.example.animalfolklore.norse.client.FafnirModel.createBodyLayer(), r -> new com.example.animalfolklore.norse.client.FafnirModel(r));
        addM("surtr", "surtr", 2.6f * 2.6f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MUSPEL), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MUSPEL));
        addM("hel", "hel", 1.5f * 5.2f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_GODDESS), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_GODDESS));
        addM("odin", "odin", 2.5f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ODIN), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.ODIN));
        addM("thor", "thor", 2.9f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.THOR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.THOR));
        addM("loki", "loki", 2.65f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.LOKI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.LOKI));
        addM("thor_armored", "thor_armored", 2.9f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.THOR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.THOR));
        addM("karakasa", "karakasa", 1.0f, com.example.animalfolklore.wfolk.client.KarakasaModel.createBodyLayer(), r -> new com.example.animalfolklore.wfolk.client.KarakasaModel(r));
        addM("kamaitachi", "kamaitachi", 1.0f, com.example.animalfolklore.wfolk.client.KamaitachiModel.createBodyLayer(), r -> new com.example.animalfolklore.wfolk.client.KamaitachiModel(r));
        addM("ovinnik", "ovinnik", 1.0f, com.example.animalfolklore.wfolk.client.OvinnikModel.createBodyLayer(), r -> new com.example.animalfolklore.wfolk.client.OvinnikModel(r));
        addM("krasue", "krasue", 1.0f, com.example.animalfolklore.wfolk.client.KrasueModel.createBodyLayer(), r -> new com.example.animalfolklore.wfolk.client.KrasueModel(r));
        add("jormungandr", "jormungandr", 1.2f * 3.4f, com.example.animalfolklore.norse.client.JormungandrModel.createBodyLayer(), com.example.animalfolklore.norse.client.JormungandrModel::new, PerilRenderState::new);
        addM("goinn", "goinn", 1.4f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("moinn", "moinn", 1.4f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("grafvitnir", "grafvitnir", 1.4f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("grabakr", "grabakr", 1.4f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("grafvolludr", "grafvolludr", 1.8f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("ofnir", "ofnir", 1.8f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("svafnir", "svafnir", 1.8f, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), r -> new com.example.animalfolklore.kfolk.client.SerpentModel(r));
        addM("nidhogg", "nidhogg", 2.0f * 6.0f, com.example.animalfolklore.norse.client.NidhoggModel.createBodyLayer(), r -> new com.example.animalfolklore.norse.client.NidhoggModel(r));
        addM("sleipnir", "sleipnir", 2.0f, com.example.animalfolklore.kelite.client.QuadBeastModel.create(false, true), r -> new com.example.animalfolklore.kelite.client.QuadBeastModel(r, false));
        addM("svadilfari", "svadilfari", 1.5f, com.example.animalfolklore.ancient.client.AncientModel.create("svadilfari"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "svadilfari"));
        addM("baekrok", "baekrok", 1.1f, com.example.animalfolklore.ancient.client.AncientModel.create("baekrok"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "baekrok"));
        addM("bulgae", "bulgae", 1.15f, com.example.animalfolklore.ancient.client.AncientModel.create("bulgae"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "bulgae"));
        addM("glyptodon", "glyptodon", 1.3f, com.example.animalfolklore.ancient.client.AncientModel.create("glyptodon"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "glyptodon"));
        addM("mammoth", "mammoth", 2.0f, com.example.animalfolklore.ancient.client.AncientModel.create("mammoth"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "mammoth"));
        addM("aurochs", "aurochs", 1.3f, com.example.animalfolklore.ancient.client.AncientModel.create("aurochs"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "aurochs"));
        addM("entelodon", "entelodon", 1.25f, com.example.animalfolklore.ancient.client.AncientModel.create("entelodon"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "entelodon"));
        addM("irish_elk", "irish_elk", 1.35f, com.example.animalfolklore.ancient.client.AncientModel.create("irish_elk"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "irish_elk"));
        addM("moa", "moa", 1.5f, com.example.animalfolklore.ancient.client.AncientModel.create("moa"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "moa"));
        addM("dodo", "dodo", 1.0f, com.example.animalfolklore.ancient.client.AncientModel.create("dodo"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "dodo"));
        addM("ammonite", "ammonite", 1.2f, com.example.animalfolklore.ancient.client.AncientModel.create("ammonite"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "ammonite"));
        addM("trilobite", "trilobite", 1.0f, com.example.animalfolklore.ancient.client.AncientModel.create("trilobite"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "trilobite"));
        addM("steller_sea_cow", "steller_sea_cow", 1.8f, com.example.animalfolklore.ancient.client.AncientModel.create("steller_sea_cow"), r -> new com.example.animalfolklore.ancient.client.AncientModel(r, "steller_sea_cow"));
        addM("ganglot", "ganglot", 1.0f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.GANGLOT), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.GANGLOT));
        addM("ganglati", "ganglati", 1.0f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.GANGLATI), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.GANGLATI));
        addM("hel_warrior", "hel_warrior", 1.2f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_WARRIOR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_WARRIOR));
        addM("hrymr", "hrymr", 2.8f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HRYMR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HRYMR));
        addM("modgudr", "modgudr", 2.6f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MODGUDR), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.MODGUDR));
        addM("hel_demon", "hel_demon", 0.6f, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_DEMON), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_DEMON));
        add("ghost_sailor", "ghost_sailor", 1.0f, SkeletonModel.createBodyLayer(), SkeletonModel::new, SkeletonRenderState::new);
        add("dead_captain", "dead_captain", 1.2f, SkeletonModel.createBodyLayer(), SkeletonModel::new, SkeletonRenderState::new);
        ENTRIES.add(new Entry("steve", "@steve", 0.9375f, () -> {
            PlayerModel m = new PlayerModel(LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot(), false);
            try {
                m.setupAnim(new AvatarRenderState());
            } catch (Throwable t) {
                System.out.println("  (steve setupAnim 실패 " + t + ")");
            }
            return m.root();
        }));

        StringBuilder json = new StringBuilder("[\n");
        for (Entry e : ENTRIES) {
            try {
                double[] info = render(e, new File(out, e.id + ".png"));
                json.append(String.format("{\"id\":\"%s\",\"w\":%.3f,\"h\":%.3f,\"top\":%.3f,\"bottom\":%.3f,\"ground\":%d,\"height\":%d},%n",
                        e.id, info[0], info[1], info[2], info[3], (int) info[4], (int) info[5]));
                System.out.println("OK " + e.id + String.format(" 높이 %.2f블록, 폭 %.2f블록", info[2] - Math.min(0, info[3]), info[0]));
            } catch (Throwable t) {
                System.out.println("FAIL " + e.id + " " + t);
                t.printStackTrace(System.out);
            }
        }
        if (json.length() > 2) json.setLength(json.length() - 2);
        json.append("\n]\n");
        try (PrintWriter w = new PrintWriter(new File(out, "chart.json"), "UTF-8")) {
            w.print(json);
        }
    }

    // ------------------------------------------------------------------ 렌더링

    record Tri(float[] p0, float[] p1, float[] p2) {}   // [sx, sy, depth, u, v]

    static BufferedImage texture(String name) throws Exception {
        if (name.equals("@steve")) {
            InputStream in = SizeChart.class.getClassLoader().getResourceAsStream("assets/minecraft/textures/entity/player/wide/steve.png");
            if (in != null) return ImageIO.read(in);
            BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);   // 기본 색 (텍스처를 못 찾음)
            for (int x = 0; x < 64; x++) for (int y = 0; y < 64; y++) {
                int c = y < 16 ? 0xFFB98A6E : y < 32 ? (x >= 16 && x < 40 ? 0xFF00A8A8 : 0xFF2C2FA0) : 0xFF2C2FA0;
                img.setRGB(x, y, c);
            }
            return img;
        }
        return ImageIO.read(new File(texDir, name + ".png"));
    }

    /** 보이지 않게 해 둔 부분의 경로 ("/wolf/head" 꼴, ModelPart.visit과 같은 규칙). */
    @SuppressWarnings("unchecked")
    static void hiddenPaths(ModelPart part, String path, java.util.Set<String> out) {
        java.util.Map<String, ModelPart> children = null;
        for (java.lang.reflect.Field f : ModelPart.class.getDeclaredFields()) {
            if (java.util.Map.class.isAssignableFrom(f.getType())) {
                try {
                    f.setAccessible(true);
                    children = (java.util.Map<String, ModelPart>) f.get(part);
                } catch (Throwable t) {
                    System.out.println("  (자식 목록을 못 읽음: " + t + ")");
                }
                break;
            }
        }
        if (children == null) return;
        for (java.util.Map.Entry<String, ModelPart> c : children.entrySet()) {
            String cp = path + "/" + c.getKey();
            if (!c.getValue().visible) out.add(cp);
            hiddenPaths(c.getValue(), cp, out);
        }
    }

    /** @return {폭, 깊이, 위 끝 y, 아래 끝 y, 땅 픽셀, 그림 높이} (블록) */
    static double[] render(Entry e, File file) throws Exception {
        ModelPart root = e.pose.get();
        BufferedImage tex = texture(e.tex);
        PoseStack pose = new PoseStack();
        pose.scale(e.scale, e.scale, e.scale);
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        Matrix4f cam = new Matrix4f().rotateX((float) PITCH).rotateY((float) YAW);
        List<float[][]> quads = new ArrayList<>();
        double[] world = {1e9, -1e9, 1e9, -1e9, 1e9, -1e9};   // x, y, z 범위 (월드, 블록)
        java.util.Set<String> hidden = new java.util.HashSet<>();
        hiddenPaths(root, "", hidden);
        java.util.Map<String, double[]> groups = new java.util.LinkedHashMap<>();   // 부위 판정용: 경로 앞 두 단계마다 상자
        root.visit(pose, (p, path, index, cube) -> {
            for (String h : hidden) if (path.equals(h) || path.startsWith(h + "/")) return;   // 숨긴 부분 (예: 라이주 족제비/늑대)
            String[] seg = path.split("/");
            String gk = seg.length > 2 ? "/" + seg[1] + "/" + seg[2] : path;
            double[] g = groups.computeIfAbsent(gk, k -> new double[]{1e9, -1e9, 1e9, -1e9, 1e9, -1e9});
            Matrix4f m = p.pose();
            for (ModelPart.Polygon poly : cube.polygons) {
                ModelPart.Vertex[] vs = poly.vertices();
                float[][] q = new float[vs.length][];
                for (int i = 0; i < vs.length; i++) {
                    Vector3f w = m.transformPosition(vs[i].worldX(), vs[i].worldY(), vs[i].worldZ(), new Vector3f());
                    world[0] = Math.min(world[0], w.x); world[1] = Math.max(world[1], w.x);
                    world[2] = Math.min(world[2], w.y); world[3] = Math.max(world[3], w.y);
                    world[4] = Math.min(world[4], w.z); world[5] = Math.max(world[5], w.z);
                    g[0] = Math.min(g[0], w.x); g[1] = Math.max(g[1], w.x); g[2] = Math.min(g[2], w.y); g[3] = Math.max(g[3], w.y);
                    g[4] = Math.min(g[4], w.z); g[5] = Math.max(g[5], w.z);
                    Vector3f c = cam.transformPosition(w, new Vector3f());
                    q[i] = new float[]{c.x, c.y, c.z, vs[i].u(), vs[i].v(), w.x, w.y, w.z};
                }
                quads.add(q);
            }
        });
        // 화면 범위
        double minX = 1e9, maxX = -1e9, minY = 1e9, maxY = -1e9;
        for (float[][] q : quads) for (float[] v : q) {
            minX = Math.min(minX, v[0]); maxX = Math.max(maxX, v[0]);
            minY = Math.min(minY, v[1]); maxY = Math.max(maxY, v[1]);
        }
        Vector3f groundCam = cam.transformPosition(new Vector3f(0, 0, 0), new Vector3f());
        minY = Math.min(minY, groundCam.y);
        int pad = 4;
        int W = (int) Math.ceil((maxX - minX) * PPB) + pad * 2, H = (int) Math.ceil((maxY - minY) * PPB) + pad * 2;
        if ((long) W * H > 40_000_000L) throw new IllegalStateException("too big " + W + "x" + H);
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        float[] zbuf = new float[W * H];
        java.util.Arrays.fill(zbuf, Float.NEGATIVE_INFINITY);
        Vector3f light = new Vector3f(-0.45f, 0.75f, 0.5f).normalize();
        int tw = tex.getWidth(), th = tex.getHeight();
        for (float[][] q : quads) {
            if (q.length < 3) continue;
            // 면 밝기 (월드 법선)
            Vector3f a = new Vector3f(q[0][5], q[0][6], q[0][7]), b = new Vector3f(q[1][5], q[1][6], q[1][7]), c = new Vector3f(q[2][5], q[2][6], q[2][7]);
            Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
            float shade = 1f;
            if (n.lengthSquared() > 1e-12) {
                n.normalize();
                shade = 0.62f + 0.38f * Math.abs(n.dot(light));
            }
            for (int t = 1; t + 1 < q.length; t++) {
                raster(img, zbuf, W, H, minX, maxY, pad, q[0], q[t], q[t + 1], tex, tw, th, shade);
            }
        }
        ImageIO.write(img, "png", file);
        // 부위 상자 (블록, 몸 기준: 앞 = -z, 위 = +y, 발 = y 0)
        try (PrintWriter w = new PrintWriter(new File(file.getParentFile(), e.id + ".parts.json"), "UTF-8")) {
            StringBuilder sb = new StringBuilder("[");
            for (var en : groups.entrySet()) {
                double[] g = en.getValue();
                if (g[0] > g[1]) continue;
                if (sb.length() > 1) sb.append(",");
                sb.append(String.format(java.util.Locale.ROOT, "{\"n\":\"%s\",\"b\":[%.3f,%.3f,%.3f,%.3f,%.3f,%.3f]}", en.getKey(), g[0], g[2], g[4], g[1], g[3], g[5]));
            }
            w.print(sb.append("]"));
        }
        int groundPx = (int) Math.round((groundCam.y - minY) * PPB) + pad;
        return new double[]{world[1] - world[0], world[5] - world[4], world[3], world[2], groundPx, H};
    }

    static void raster(BufferedImage img, float[] zbuf, int W, int H, double minX, double maxY, int pad,
                       float[] a, float[] b, float[] c, BufferedImage tex, int tw, int th, float shade) {
        double ax = (a[0] - minX) * PPB + pad, ay = (maxY - a[1]) * PPB + pad;
        double bx = (b[0] - minX) * PPB + pad, by = (maxY - b[1]) * PPB + pad;
        double cx = (c[0] - minX) * PPB + pad, cy = (maxY - c[1]) * PPB + pad;
        double area = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay);
        if (Math.abs(area) < 1e-9) return;
        int x0 = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, cx))));
        int x1 = Math.min(W - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, cx))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, cy))));
        int y1 = Math.min(H - 1, (int) Math.ceil(Math.max(ay, Math.max(by, cy))));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double px = x + 0.5, py = y + 0.5;
                double w0 = ((bx - px) * (cy - py) - (cx - px) * (by - py)) / area;
                double w1 = ((cx - px) * (ay - py) - (ax - px) * (cy - py)) / area;
                double w2 = 1 - w0 - w1;
                if (w0 < -1e-6 || w1 < -1e-6 || w2 < -1e-6) continue;
                float z = (float) (w0 * a[2] + w1 * b[2] + w2 * c[2]);
                int idx = y * W + x;
                if (z <= zbuf[idx]) continue;
                double u = w0 * a[3] + w1 * b[3] + w2 * c[3], v = w0 * a[4] + w1 * b[4] + w2 * c[4];
                int tx = Math.floorMod((int) Math.floor(u * tw), tw), ty = Math.floorMod((int) Math.floor(v * th), th);
                int argb = tex.getRGB(tx, ty);
                if ((argb >>> 24) < 26) continue;
                zbuf[idx] = z;
                int r = (int) (((argb >> 16) & 255) * shade), g = (int) (((argb >> 8) & 255) * shade), bl = (int) ((argb & 255) * shade);
                img.setRGB(x, y, 0xFF000000 | (r << 16) | (g << 8) | bl);
            }
        }
    }
}
