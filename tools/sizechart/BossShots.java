import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.model.*;
import com.example.animalfolklore.client.renderer.*;
import com.example.animalfolklore.aspido.client.*;
import com.example.animalfolklore.imugi.client.*;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import com.example.animalfolklore.kraken.client.*;
import com.example.animalfolklore.palace.client.*;
import com.example.animalfolklore.midboss.client.*;
import com.example.animalfolklore.norse.client.*;
import com.example.animalfolklore.peril.client.*;
import com.example.animalfolklore.qilin.client.*;
import java.io.File;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 새 보스 모델을 진짜 모델 클래스와 움직임 코드로 그린다 (게임 화면 아님). java BossShots <텍스처 폴더> <출력 폴더> [이름…] */
public final class BossShots {
    static File out;
    static java.util.Set<String> only;

    interface Setup<S> { void at(S s, int i); }

    /** 이름, 그림, 크기, 모델, 상태 여섯 가지. walk[i] = 걷는 정도. */
    static <S extends LivingEntityRenderState> void boss(String id, float scale, LayerDefinition l, java.util.function.Function<ModelPart, ? extends EntityModel<? super S>> f, java.util.function.Supplier<S> state, int n, Setup<S> set) {
        if (!only.isEmpty() && !only.contains(id)) return;
        for (int i = 0; i < n; i++) {
            try {
                S s = state.get();
                s.ageInTicks = 20 + i * 11;
                if (i == 1) {
                    s.walkAnimationPos = 6.2f;
                    s.walkAnimationSpeed = 0.8f;
                }
                set.at(s, i);
                EntityModel<? super S> m = f.apply(l.bakeRoot());
                m.setupAnim(s);
                SizeChart.render(new SizeChart.Entry(id + i, id, scale, () -> m.root()), new File(out, id + "_" + i + ".png"));
                System.out.println("OK " + id + i);
            } catch (Throwable t) {
                System.out.println("FAILED " + id + i + " " + t);
                t.printStackTrace(System.out);
            }
        }
    }

    static BossPose wind(int kind) { return new BossPose(kind, 1, 0); }
    static BossPose hit(int kind) { return new BossPose(kind, 0.35f, 0.3f); }

    public static void main(String[] a) throws Exception {
        SizeChart.texDir = a[0];
        out = new File(a[1]);
        out.mkdirs();
        only = new java.util.HashSet<>(java.util.Arrays.asList(a).subList(2, a.length));
        int[] tiger = {com.example.animalfolklore.entity.WhiteTigerEntity.PROWL, com.example.animalfolklore.entity.WhiteTigerEntity.PROWL, com.example.animalfolklore.entity.WhiteTigerEntity.POUNCE, com.example.animalfolklore.entity.WhiteTigerEntity.POUNCE,
                com.example.animalfolklore.entity.WhiteTigerEntity.CLAWS, com.example.animalfolklore.entity.WhiteTigerEntity.ROAR, com.example.animalfolklore.entity.WhiteTigerEntity.SPIKES, com.example.animalfolklore.entity.WhiteTigerEntity.RESTING};
        float[] tigerAge = {0, 0, 12, 26, 13, 28, 13, 60};
        BossShots.<WhiteTigerRenderState>boss("white_tiger", 3, WhiteTigerModel.createBodyLayer(), WhiteTigerModel::new, WhiteTigerRenderState::new, 8, (s, i) -> { s.bossState = tiger[i]; s.stateAge = tigerAge[i]; });
        int[] luwu = {2, 2, 0, 3, 4, 5, 6, 9};
        BossShots.<LuwuRenderState>boss("luwu", 3, LuwuModel.createBodyLayer(), LuwuModel::new, LuwuRenderState::new, 8, (s, i) -> { s.state = luwu[i]; s.stateAge = i == 6 ? 3 : 14; });
        BossShots.<PerilRenderState>boss("taowu", 3, TaowuModel.createBodyLayer(), TaowuModel::new, PerilRenderState::new, 8, (s, i) -> { s.mode = i == 2 ? 1 : i == 3 ? 2 : 0; s.modeAge = 30; if (i == 4) s.pose = wind(1); if (i == 5) s.pose = wind(7); if (i == 6) s.pose = wind(10); if (i == 7) s.attackTime = 0.35f; });
        BossShots.<PerilRenderState>boss("qiongqi", 3, QiongqiModel.createBodyLayer(), QiongqiModel::new, PerilRenderState::new, 7, (s, i) -> { s.flying = i == 2 || i == 3; if (i == 3) s.pose = wind(2); if (i == 4) s.pose = wind(4); if (i == 5) s.pose = hit(4); if (i == 6) s.attackTime = 0.35f; });
        BossShots.<PerilRenderState>boss("taotie", 3, TaotieModel.createBodyLayer(), TaotieModel::new, PerilRenderState::new, 6, (s, i) -> { s.mode = i < 2 ? 0 : i - 1; s.modeAge = 30; if (i == 5) { s.mode = 0; s.pose = wind(1); } });
        BossShots.<EliteRenderState>boss("fenrir", 3, FenrirModel.createBodyLayer(), FenrirModel::new, EliteRenderState::new, 8, (s, i) -> { s.hunting = i > 0; if (i == 2) s.pose = wind(1); if (i == 3) s.airborne = true; if (i == 4) s.pose = wind(5); if (i == 5) s.pose = hit(5); if (i == 6) s.attackTime = 0.3f; if (i == 7) s.sitting = true; });
        BossShots.<HaetaeRenderState>boss("haetae", 3, HaetaeModel.createBodyLayer(), HaetaeModel::new, HaetaeRenderState::new, 6, (s, i) -> { s.statue = i == 2; s.charging = i == 3; s.pinning = i == 4; if (i == 5) s.biteProgress = 0.3f; });
        BossShots.<QilinRenderState>boss("qilin", 3, QilinModel.createBodyLayer(), QilinModel::new, QilinRenderState::new, 8, (s, i) -> { int[] c = {0, 0, 1, 2, 3, 5, 8, 6}; s.cast = c[i]; s.castAge = i == 2 ? 7 : 20; });
        BossShots.<RaijuRenderState>boss("raiju", 5, RaijuModel.createBodyLayer(), RaijuModel::new, RaijuRenderState::new, 8, (s, i) -> { s.wolf = i < 5; int[] c = {0, 0, 1, 2, 5, 0, 1, 2}; s.state = c[i]; s.stateAge = 20; });
        int[] az = {2, 2, 3, 3, 5, 4, 6, 2};
        BossShots.<AzureDragonRenderState>boss("azure_dragon", 3, AzureDragonModel.createBodyLayer(), AzureDragonModel::new, AzureDragonRenderState::new, 8, (s, i) -> { s.bossState = az[i]; s.stateAge = i == 2 ? com.example.animalfolklore.entity.AzureDragonEntity.BREATH_WINDUP - 3 : 60; s.waveTime = i * 23; s.waveSpeed = s.waveCoil = 1; s.storm = i > 3; s.coiled = i == 7; });
        int[] im = {0, 1, 2, 3, 3, 4, 7, 8};
        BossShots.<ImugiRenderState>boss("imugi", 3, ImugiModel.createBodyLayer(), ImugiModel::new, ImugiRenderState::new, 8, (s, i) -> { s.bossState = im[i]; s.stateAge = i == 3 ? com.example.animalfolklore.imugi.ImugiEntity.FANG_WINDUP - 2 : i == 4 ? com.example.animalfolklore.imugi.ImugiEntity.FANG_WINDUP + 4 : 40; s.waveTime = i * 23; });
        int[] vb = {1, 1, 2, 2, 3, 3, 4, 7};
        BossShots.<VermilionBirdRenderState>boss("vermilion_bird", 3, VermilionBirdModel.createBodyLayer(), VermilionBirdModel::new, VermilionBirdRenderState::new, 8, (s, i) -> { s.bossState = vb[i]; s.stateAge = i == 2 ? 16 : i == 4 ? 22 : 36; s.perched = i == 7; });
        int[] bf = {0, 0, 1, 4, 3, 6, 8, 9};
        BossShots.<BifangRenderState>boss("bifang", 3, BifangModel.createBodyLayer(), BifangModel::new, BifangRenderState::new, 8, (s, i) -> { s.state = bf[i]; s.flying = i > 1 && i < 6; s.stateAge = 22; });
        int[] bt = {1, 1, 2, 3, 3, 5, 5, 11};
        BossShots.<BlackTortoiseRenderState>boss("black_tortoise", 3, BlackTortoiseModel.createBodyLayer(), BlackTortoiseModel::new, BlackTortoiseRenderState::new, 8, (s, i) -> { s.bossState = bt[i]; s.stateAge = i == 3 ? 18 : i == 5 ? 17 : i == 6 ? 20.5f : 26; });
        int[] kr = {0, 0, 0, 4, 4, 1, 2, 3};
        BossShots.<KrakenRenderState>boss("kraken", 3, KrakenModel.createBodyLayer(), KrakenModel::new, KrakenRenderState::new, 8, (s, i) -> { s.cast = kr[i]; s.castAge = i == 4 ? 12 : 6; s.holding = i > 1; });
        BossShots.<AspidoRenderState>boss("aspidochelone", 3, AspidoModel.createBodyLayer(), AspidoModel::new, AspidoRenderState::new, 8, (s, i) -> { s.cast = i < 2 ? 0 : i - 1; s.castAge = i == 7 ? 6 : 15; });
        BossShots.<KfolkRenderState>boss("fafnir", 3, FafnirModel.createBodyLayer(), FafnirModel::new, KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 0; if (i == 2) s.pose = wind(1); if (i == 3) s.pose = wind(4); if (i == 4) s.pose = hit(4); if (i == 5) s.pose = wind(6); if (i == 6) s.pose = hit(6); if (i == 7) s.attackTime = 0.35f; });
        BossShots.<EliteRenderState>boss("thor", 3, ThorModel.createBodyLayer(), ThorModel::new, EliteRenderState::new, 8, (s, i) -> { s.flag = i > 2; if (i == 2) s.attackTime = 0.3f; if (i == 3) s.pose = wind(2); if (i == 4) s.pose = hit(2); if (i == 5) s.pose = wind(3); if (i == 6) s.pose = wind(1); if (i == 7) s.pose = hit(1); });
        BossShots.<EliteRenderState>boss("odin", 3, OdinModel.createBodyLayer(), OdinModel::new, EliteRenderState::new, 8, (s, i) -> { if (i == 2) s.attackTime = 0.6f; if (i == 3) s.pose = wind(1); if (i == 4) s.pose = hit(1); if (i == 5) s.pose = wind(2); if (i == 6) s.pose = hit(2); s.riding = i == 7; });
        BossShots.<EliteRenderState>boss("loki", 3, LokiModel.createBodyLayer(), LokiModel::new, EliteRenderState::new, 6, (s, i) -> { if (i == 2) s.attackTime = 0.35f; if (i == 3) s.pose = wind(1); if (i == 4) s.pose = hit(1); if (i == 5) s.pose = wind(3); });
        BossShots.<PerilRenderState>boss("shun", 3, ShunModel.createBodyLayer(), ShunModel::new, PerilRenderState::new, 6, (s, i) -> { s.mode = i == 2 ? 1 : i == 3 ? 2 : 0; s.modeAge = 30; if (i == 4) s.pose = wind(3); if (i == 5) s.attackTime = 0.6f; });
        BossShots.<PalaceRenderState>boss("dragon_king", 3, DragonKingModel.createBodyLayer(), DragonKingModel::new, PalaceRenderState::new, 8, (s, i) -> { s.cast = i < 2 ? 0 : i < 4 ? 1 : i < 7 ? i - 2 : 0; s.castAge = i == 2 ? 13 : 24; s.angry = i > 1; if (i == 7) s.attackTime = 0.6f; });
        BossShots.<PerilRenderState>boss("humbaba", 3, HumbabaModel.createBodyLayer(), HumbabaModel::new, PerilRenderState::new, 8, (s, i) -> { s.count = 7 - i / 2; s.hunting = i > 0; s.mode = i == 2 ? 1 : i == 3 ? 2 : 0; s.modeAge = 20; if (i == 4) s.pose = wind(2); if (i == 5) s.pose = hit(2); if (i == 6) s.pose = hit(10); if (i == 7) s.attackTime = 0.35f; });
        BossShots.<com.example.animalfolklore.wfolk.client.WfolkRenderState>boss("qalupalik", 3, com.example.animalfolklore.wfolk.client.QalupalikModel.createBodyLayer(), com.example.animalfolklore.wfolk.client.QalupalikModel::new, com.example.animalfolklore.wfolk.client.WfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1 && i < 6; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i == 4) s.attackTime = 0.25f; if (i == 5) s.attackTime = 0.55f; if (i > 5) { s.isInWater = true; s.airborne = true; s.walkAnimationSpeed = i == 7 ? 0.8f : 0; s.walkAnimationPos = 3; } });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_centipede", 3, com.example.animalfolklore.kfolk.client.CentipedeModel.createBodyLayer(), com.example.animalfolklore.kfolk.client.CentipedeModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_serpent", 3, com.example.animalfolklore.kfolk.client.SerpentModel.createBodyLayer(), com.example.animalfolklore.kfolk.client.SerpentModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_toad", 3, com.example.animalfolklore.kfolk.client.ToadModel.createBodyLayer(), com.example.animalfolklore.kfolk.client.ToadModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); if (i > 3) s.tongue = i - 3; });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_wasp", 3, com.example.animalfolklore.vermin.client.WaspModel.createBodyLayer(), com.example.animalfolklore.vermin.client.WaspModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_scorpion", 3, com.example.animalfolklore.vermin.client.ScorpionModel.createBodyLayer(), com.example.animalfolklore.vermin.client.ScorpionModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_moth", 3, com.example.animalfolklore.vermin.client.MothModel.createBodyLayer(), com.example.animalfolklore.vermin.client.MothModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kfolk.client.KfolkRenderState>boss("giant_venom_spider", 3, com.example.animalfolklore.vermin.client.VenomSpiderModel.createBodyLayer(), com.example.animalfolklore.vermin.client.VenomSpiderModel::new, com.example.animalfolklore.kfolk.client.KfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.kelite.client.EliteRenderState>boss("gu", 3, com.example.animalfolklore.kelite.client.GuModel.createBodyLayer(), com.example.animalfolklore.kelite.client.GuModel::new, com.example.animalfolklore.kelite.client.EliteRenderState::new, 8, (s, i) -> { s.flag = i == 0; s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.wfolk.client.WfolkRenderState>boss("kobold", 3, com.example.animalfolklore.wfolk.client.KoboldModel.createBodyLayer(), com.example.animalfolklore.wfolk.client.KoboldModel::new, com.example.animalfolklore.wfolk.client.WfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackTime = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.wfolk.client.WfolkRenderState>boss("upir", 3, com.example.animalfolklore.wfolk.client.UpirModel.createBodyLayer(), com.example.animalfolklore.wfolk.client.UpirModel::new, com.example.animalfolklore.wfolk.client.WfolkRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 5) { s.airborne = true; s.ageInTicks = i == 6 ? 3 : 9; } else if (i > 3) s.attackTime = 0.3f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.JiangshiRenderState>boss("jiangshi", 3, com.example.animalfolklore.client.model.JiangshiModel.createBodyLayer(), com.example.animalfolklore.client.model.JiangshiModel::new, com.example.animalfolklore.client.renderer.JiangshiRenderState::new, 8, (s, i) -> { s.hopping = i == 2 || i == 3; if (i > 3) s.attackProgress = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.RedcapRenderState>boss("redcap", 3, com.example.animalfolklore.client.model.RedcapModel.createBodyLayer(), com.example.animalfolklore.client.model.RedcapModel::new, com.example.animalfolklore.client.renderer.RedcapRenderState::new, 8, (s, i) -> { s.aggressive = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.attackProgress = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.ChupacabraRenderState>boss("chupacabra", 3, com.example.animalfolklore.client.model.ChupacabraModel.createBodyLayer(), com.example.animalfolklore.client.model.ChupacabraModel::new, com.example.animalfolklore.client.renderer.ChupacabraRenderState::new, 8, (s, i) -> { s.hunting = i > 1; if (i == 3) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i == 1) { s.walkAnimationPos = 6; s.walkAnimationSpeed = 0.9f; } if (i > 3) s.biteProgress = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.KappaRenderState>boss("kappa", 3, com.example.animalfolklore.client.model.KappaModel.createBodyLayer(), com.example.animalfolklore.client.model.KappaModel::new, com.example.animalfolklore.client.renderer.KappaRenderState::new, 8, (s, i) -> { if (i == 1) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } if (i == 2) s.bow = 1.0f; if (i == 3) s.isInWater = true; if (i > 3) s.attackProgress = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.WaterGhostRenderState>boss("water_ghost", 3, com.example.animalfolklore.client.model.WaterGhostModel.createBodyLayer(), com.example.animalfolklore.client.model.WaterGhostModel::new, com.example.animalfolklore.client.renderer.WaterGhostRenderState::new, 8, (s, i) -> { if (i == 1) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } s.chasing = i == 2 || i == 3 || i == 7; s.clinging = i == 4 || i == 5; s.isInWater = i > 5; });
        BossShots.<com.example.animalfolklore.client.renderer.EodukshiniRenderState>boss("eodukshini", 3, com.example.animalfolklore.client.model.EodukshiniModel.createBodyLayer(), com.example.animalfolklore.client.model.EodukshiniModel::new, com.example.animalfolklore.client.renderer.EodukshiniRenderState::new, 8, (s, i) -> { if (i == 1) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } s.aggressive = i > 1; if (i > 3) s.attackProgress = 0.18f * (i - 3); });
        BossShots.<com.example.animalfolklore.client.renderer.DraugrRenderState>boss("draugr", 3, com.example.animalfolklore.client.model.DraugrModel.createBodyLayer(), com.example.animalfolklore.client.model.DraugrModel::new, com.example.animalfolklore.client.renderer.DraugrRenderState::new, 8, (s, i) -> { if (i == 1) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } s.enraged = i == 2 || i == 3; s.leftSwing = i > 5; if (i > 3) s.attackTime = i % 2 == 0 ? 0.3f : 0.65f; });
        BossShots.<com.example.animalfolklore.ghoul.client.GhoulRenderState>boss("ghoul", 3, com.example.animalfolklore.ghoul.client.GhoulModel.createBodyLayer(), com.example.animalfolklore.ghoul.client.GhoulModel::new, com.example.animalfolklore.ghoul.client.GhoulRenderState::new, 10, (s, i) -> { s.revealed = i > 3; if (i == 1 || i == 5) { s.walkAnimationPos = 4; s.walkAnimationSpeed = 0.9f; } s.eating = i == 2 || i == 8; s.down = i == 3 || i == 9; if (i == 6) s.attackTime = 0.3f; if (i == 7) s.attackTime = 0.65f; });
        BossShots.<com.example.animalfolklore.client.renderer.HarpyRenderState>boss("harpy", 3, com.example.animalfolklore.client.model.HarpyModel.createBodyLayer(), com.example.animalfolklore.client.model.HarpyModel::new, com.example.animalfolklore.client.renderer.HarpyRenderState::new, 8, (s, i) -> { s.ageInTicks = i * 3.5f; s.state = i < 3 ? 1 : i < 5 ? 2 : i < 7 ? 3 : 4; });
        BossShots.<com.example.animalfolklore.client.renderer.JackalopeRenderState>boss("jackalope", 3, com.example.animalfolklore.client.model.JackalopeModel.createBodyLayer(), com.example.animalfolklore.client.model.JackalopeModel::new, com.example.animalfolklore.client.renderer.JackalopeRenderState::new, 8, (s, i) -> { if (i > 0) { s.walkAnimationSpeed = 0.9f; s.walkAnimationPos = (i - 1) * 1.75f; } if (i > 5) { s.charging = true; if (i == 6) s.walkAnimationSpeed = 0; } });
        BossShots.<com.example.animalfolklore.client.renderer.FireRatRenderState>boss("fire_rat", 3, com.example.animalfolklore.client.model.FireRatModel.createBodyLayer(), com.example.animalfolklore.client.model.FireRatModel::new, com.example.animalfolklore.client.renderer.FireRatRenderState::new, 8, (s, i) -> { if (i > 0) { s.walkAnimationSpeed = 0.9f; s.walkAnimationPos = i * 1.6f; } s.fleeing = i > 4; });
        BossShots.<com.example.animalfolklore.client.renderer.SalamanderRenderState>boss("salamander", 3, com.example.animalfolklore.client.model.SalamanderModel.createBodyLayer(), com.example.animalfolklore.client.model.SalamanderModel::new, com.example.animalfolklore.client.renderer.SalamanderRenderState::new, 8, (s, i) -> { if (i > 0 && i < 5) { s.walkAnimationSpeed = 0.9f; s.walkAnimationPos = i * 1.75f; } s.spitting = i > 4; });
        BossShots.<com.example.animalfolklore.client.renderer.DokkaebiFireRenderState>boss("dokkaebi_fire", 3, com.example.animalfolklore.client.model.DokkaebiFireModel.createBodyLayer(), com.example.animalfolklore.client.model.DokkaebiFireModel::new, com.example.animalfolklore.client.renderer.DokkaebiFireRenderState::new, 8, (s, i) -> { s.ageInTicks = i * 5; });
        for (var k : new com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind[]{com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SUNAKAKE, com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.HEL_WARRIOR})
            BossShots.<com.example.animalfolklore.wfolk.client.WfolkRenderState>boss(k == com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind.SUNAKAKE ? "sunakake_baba" : "hel_warrior", 3, com.example.animalfolklore.wfolk.client.WHumanoidModel.create(k), r -> new com.example.animalfolklore.wfolk.client.WHumanoidModel(r, k), com.example.animalfolklore.wfolk.client.WfolkRenderState::new, 2, (s, i) -> { });
    }
}
