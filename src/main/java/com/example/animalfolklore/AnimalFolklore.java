package com.example.animalfolklore;

import com.example.animalfolklore.entity.PhoenixEvents;
import com.example.animalfolklore.item.DewCollecting;
import com.example.animalfolklore.item.RelicEvents;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import com.example.animalfolklore.registry.ModVillagers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * 동물설화 (Animal Folklore) - 세계의 전설·구전 속 생물을 추가하는 모드.
 * 몹을 추가할 때는 registry 패키지에 등록하고, entity / client 패키지에 클래스를 만든다.
 */
@Mod(AnimalFolklore.MODID)
public class AnimalFolklore {
    public static final String MODID = "animalfolklore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnimalFolklore(IEventBus modEventBus, ModContainer modContainer) {
        // 바다 설화 몹 · 용궁 (다른 레지스트리보다 먼저 불러 등록 목록에 넣는다)
        com.example.animalfolklore.combat.HealthCap.init(modEventBus);
        com.example.animalfolklore.entity.BossScale.init();
        com.example.animalfolklore.combat.BossDrops.init();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.Allies::onProjectile);   // 타고 있는 동물은 제 투사체에 안 맞는다
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.FriendRespawn::onTick);
        com.example.animalfolklore.sea.SeaMobs.init(modEventBus);
        com.example.animalfolklore.palace.PalaceRegistry.init(modEventBus);
        com.example.animalfolklore.mushroom.MushroomRegistry.init(modEventBus);   // 버섯들의 전쟁
        com.example.animalfolklore.ghoul.GhoulRegistry.init(modEventBus);         // 구울 (사막의 식시귀)
        com.example.animalfolklore.nightfolk.NightfolkRegistry.init(modEventBus); // 밤길의 요괴들 (일반급 5종)
        com.example.animalfolklore.kfolk.KfolkRegistry.init(modEventBus);
        com.example.animalfolklore.vermin.VerminRegistry.init(modEventBus);
        com.example.animalfolklore.craft.CraftRegistry.init(modEventBus);         // 드랍 재료 장비 (털옷·뼈 갑옷·광배·엄니검·비늘 방패·이야기 나무)
        com.example.animalfolklore.craft.SkyRegistry.init(modEventBus); // 하늘·번개 장비 (목걸이·하늘 깃털 갑옷·천상의 궁·라이주 갑옷·번개구슬 완드)
        com.example.animalfolklore.fiend.FiendRegistry.init(modEventBus);   // 사흉 특수 아이템 (도철 항아리·궁기의 약탈장갑)
        com.example.animalfolklore.craft.GuardianLineRegistry.init(modEventBus);   // 주작·현무·백호 계열 (반지·망토·허리띠, 갑옷 6종, 창·부채·채찍·방패·장갑·도끼)
        com.example.animalfolklore.folkgear.FolkGearRegistry.init(modEventBus);   // 누리카베 투구 · 인어의 비늘 바지       // 독충 일반급 4종 + 독충 장비         // 한국 설화 일반급 11종 (신규 구상 1묶음)
        com.example.animalfolklore.wfolk.WfolkRegistry.init(modEventBus);         // 세계 설화 일반급 15종 (신규 구상 2묶음)
        com.example.animalfolklore.norse.dvergr.DvergrRegistry.init(modEventBus);   // 드베르그 마을 · 파프니르 · 오리할콘·아다만타이트
        com.example.animalfolklore.norse.NorseRegistry.init(modEventBus);         // 네더 북유럽 라인 (신규 구상 4장)
        com.example.animalfolklore.craft.KeepEnchantRecipe.init(modEventBus);   // 장비를 재료로 쓰는 조합은 마법부여를 옮긴다
        modEventBus.addListener(com.example.animalfolklore.gear.GearRegistry::onModifyComponents);   // 장비 전부 마법 부여대에서 마법부여
        modEventBus.addListener(com.example.animalfolklore.compat.FarmingFoodBalance::onModifyComponents);   // 농작물 모드가 있으면 음식 허기 절반
        com.example.animalfolklore.kelite.KeliteRegistry.init(modEventBus);       // 신규 엘리트 (신규 구상 2장)
        com.example.animalfolklore.uelite.UeliteRegistry.init(modEventBus);       // 신규 상급 엘리트 (신규 구상 3장)
        com.example.animalfolklore.legend.LegendRegistry.init(modEventBus);       // 세계의 엘리트 요괴 6종
        com.example.animalfolklore.beast.BeastRegistry.init(modEventBus);         // 전설의 괴수 (상급 엘리트 4종)
        com.example.animalfolklore.peril.PerilRegistry.init(modEventBus);         // 독립 중간보스 (사흉·훔바바·가루다)
        com.example.animalfolklore.friend.FriendRegistry.init(modEventBus);
        com.example.animalfolklore.standin.StandInRegistry.init(modEventBus);   // 대타 (시험용)
        com.example.animalfolklore.ancient.AncientRegistry.init(modEventBus);     // 멸종·설화 동물 (가축·동반자)       // 우호 신수 (시무르그·아세나)
        com.example.animalfolklore.ship.ShipRegistry.init(modEventBus);   // 대형 선박
        com.example.animalfolklore.qilin.QilinRegistry.init(modEventBus);   // 기린 (신급 최종 보스)
        com.example.animalfolklore.gear.GearRegistry.init(modEventBus);
        com.example.animalfolklore.gear.MythicGear.init();                       // 이무기 금속가죽·창, 얼어붙은 오리할콘 전쟁장비
        com.example.animalfolklore.gear.BeastGear.init(modEventBus);              // 신수 갑주 5벌·무기 5종 (일반 제작법)
        com.example.animalfolklore.pet.PetRegistry.init(modEventBus);
        com.example.animalfolklore.aspido.AspidoRegistry.init(modEventBus);
        com.example.animalfolklore.kraken.KrakenRegistry.init(modEventBus);   // 크라켄 (중간보스)
        com.example.animalfolklore.imugi.ImugiRegistry.init(modEventBus);     // 이무기 (사방신급) · 신룡 · 신역의 제단
        com.example.animalfolklore.midboss.MidbossRegistry.init(modEventBus); // 사방신의 중간보스 (필방 · 혼의 핵심 재료)
        com.example.animalfolklore.caleuche.CaleucheRegistry.init(modEventBus); // 칼레우체 (유령선)   // 아스피도켈론 (중간보스)   // 영혼 노리개 · 영물   // 신수 장비 · 한계 돌파 · 새 마법부여 · 오행 상극
        ModBlocks.register(modEventBus);
        ModEffects.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModVillagers.register(modEventBus);
        ModStructures.register(modEventBus);
        com.example.animalfolklore.registry.ModSounds.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.kfolk.GhostDawn::onTick);   // 귀신류는 날이 밝으면 사라진다
        if (Boolean.getBoolean("animalfolklore.dev")) {
            NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::dumpTabs);
            NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::dumpFacts);
        }
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::register);   // 개발용 단면도 명령
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerDen);   // 개발용 보금자리 짓기
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerDenAt);   // 개발용: 바이옴 찾아 짓고 블록 덩어리 남기기
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerStruct);
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerImugi);
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerNaglfar);
        if (Boolean.getBoolean("animalfolklore.dev")) NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.dev.DevSection::registerSasin);   // 개발용: 구조물 짓고 블록 덩어리 남기기
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.world.StructureProtection::onDetonate);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.world.StructureProtection::onBreak);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.world.StructureProtection::onPlace);
        NeoForge.EVENT_BUS.addListener(PhoenixEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(PhoenixEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(DewCollecting::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(RelicEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.item.ElementWard::onDamage);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BleedingEvents::onApplicable);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BleedingEvents::onAdded);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BleedingEvents::onExpired);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BleedingEvents::onRemove);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.BossEffects::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BlindfoldEffect::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BlindfoldEffect::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.PetRescue::onJoin);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.uelite.UtturiEntity::onArrowImpact);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BlindfoldEffect::onAdded);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BlindfoldEffect::onExpired);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.effect.BlindfoldEffect::onRemove);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.EliteEncounters::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.entity.PoludnitsaEntity::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RelicEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RelicEvents::onVisibility);
        // 최대 체력 증가 (산삼·천도복숭아·불로장생 영약)
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.item.LifeBonus::onClone);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.item.LifeBonus::onRespawn);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.item.LifeBonus::onLogin);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.village.PeachTrades::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(com.example.animalfolklore.village.PeachTrades::onWandererTrades);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) ->
                { RelicEvents.forget(e.getEntity().getUUID()); com.example.animalfolklore.gear.DivineGearEvents.forget(e.getEntity().getUUID()); });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
