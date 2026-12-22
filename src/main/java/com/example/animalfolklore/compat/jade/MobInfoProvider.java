package com.example.animalfolklore.compat.jade;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.AzureDragonEntity;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.entity.BulgasariEntity;
import com.example.animalfolklore.entity.DraugrEntity;
import com.example.animalfolklore.entity.FireRatEntity;
import com.example.animalfolklore.entity.HaetaeEntity;
import com.example.animalfolklore.entity.JiangshiEntity;
import com.example.animalfolklore.entity.KappaEntity;
import com.example.animalfolklore.entity.PhoenixEntity;
import com.example.animalfolklore.entity.PoludnitsaEntity;
import com.example.animalfolklore.entity.RaijuEntity;
import com.example.animalfolklore.entity.RedcapEntity;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.entity.WaterGhostEntity;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 동물설화 몹: 등급·성향, 사방신 영역, 몹별 상태. */
public enum MobInfoProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private static final Identifier UID = AnimalFolklore.id("mob_info");
    private static final String KEY = "afMob";

    private enum Tier {
        GOD(ChatFormatting.LIGHT_PURPLE), GUARDIAN(ChatFormatting.DARK_RED), MIDBOSS(ChatFormatting.GOLD), UPPER_ELITE(ChatFormatting.YELLOW),
        ELITE(ChatFormatting.AQUA), NORMAL(ChatFormatting.WHITE);

        final ChatFormatting color;

        Tier(ChatFormatting color) {
            this.color = color;
        }
    }

    private enum Attitude {
        FRIENDLY(ChatFormatting.GREEN), NEUTRAL(ChatFormatting.YELLOW), HOSTILE(ChatFormatting.RED);

        final ChatFormatting color;

        Attitude(ChatFormatting color) {
            this.color = color;
        }
    }

    private record Info(Tier tier, Attitude attitude) {
    }

    /** 엑셀 정리표와 같은 등급·성향. */
    private static final Map<String, Info> INFO = Map.ofEntries(
            Map.entry("vermilion_bird", new Info(Tier.GUARDIAN, Attitude.HOSTILE)),
            Map.entry("black_tortoise", new Info(Tier.GUARDIAN, Attitude.HOSTILE)),
            Map.entry("white_tiger", new Info(Tier.GUARDIAN, Attitude.HOSTILE)),
            Map.entry("azure_dragon", new Info(Tier.GUARDIAN, Attitude.HOSTILE)),
            Map.entry("haetae", new Info(Tier.MIDBOSS, Attitude.NEUTRAL)),
            Map.entry("bulgasari", new Info(Tier.UPPER_ELITE, Attitude.NEUTRAL)),
            Map.entry("luwu", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("jangsanbeom", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("draugr", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("water_ghost", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("raiju", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("bifang", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("harpy", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("fire_rat", new Info(Tier.UPPER_ELITE, Attitude.NEUTRAL)),
            Map.entry("salamander", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("phoenix", new Info(Tier.ELITE, Attitude.FRIENDLY)),
            Map.entry("poludnitsa", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("chupacabra", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("ghoul", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("gusnsae", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("nurikabe", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("egg_ghost", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("popobawa", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("wendigo", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("gumiho", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("gumiho_clone", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("nue", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("roc", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("hundun", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("qiongqi", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("taowu", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("taotie", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("humbaba", new Info(Tier.MIDBOSS, Attitude.NEUTRAL)),
            Map.entry("garuda", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("shun", new Info(Tier.GOD, Attitude.FRIENDLY)),
            Map.entry("simurgh", new Info(Tier.ELITE, Attitude.FRIENDLY)),
            Map.entry("asena", new Info(Tier.ELITE, Attitude.FRIENDLY)),
            Map.entry("mokele_mbembe", new Info(Tier.UPPER_ELITE, Attitude.NEUTRAL)),
            Map.entry("basilisk", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("wyvern", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("cockatrice", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("anansi", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("kelpie", new Info(Tier.ELITE, Attitude.NEUTRAL)),
            Map.entry("troll", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("werewolf", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("ningen", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("jiangshi", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("redcap", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("dokkaebi_fire", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("kappa", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("eodukshini", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("jackalope", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("bu_darya", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("siren", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("mermaid", new Info(Tier.NORMAL, Attitude.NEUTRAL)),
            Map.entry("pincoya", new Info(Tier.ELITE, Attitude.FRIENDLY)),
            Map.entry("umibozu", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("hrymr", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)), Map.entry("modgudr", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("ganglot", new Info(Tier.ELITE, Attitude.HOSTILE)), Map.entry("ganglati", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("fafnir", new Info(Tier.MIDBOSS, Attitude.HOSTILE)), Map.entry("dvergr", new Info(Tier.NORMAL, Attitude.NEUTRAL)),
            Map.entry("hel_warrior", new Info(Tier.ELITE, Attitude.HOSTILE)), Map.entry("hel_demon", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("dragon_king", new Info(Tier.GOD, Attitude.NEUTRAL)),
            Map.entry("qilin", new Info(Tier.GOD, Attitude.HOSTILE)),
            Map.entry("aspidochelone", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("kraken", new Info(Tier.MIDBOSS, Attitude.HOSTILE)),
            Map.entry("imugi", new Info(Tier.GUARDIAN, Attitude.HOSTILE)),
            Map.entry("caleuche", new Info(Tier.UPPER_ELITE, Attitude.HOSTILE)),
            Map.entry("dead_captain", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("ghost_sailor", new Info(Tier.NORMAL, Attitude.HOSTILE)),
            Map.entry("divine_dragon", new Info(Tier.GOD, Attitude.FRIENDLY)),
            Map.entry("catfish_minister", new Info(Tier.NORMAL, Attitude.FRIENDLY)),
            Map.entry("borovik", new Info(Tier.ELITE, Attitude.NEUTRAL)),
            Map.entry("milk_cap", new Info(Tier.NORMAL, Attitude.NEUTRAL)),
            Map.entry("fly_agaric", new Info(Tier.NORMAL, Attitude.NEUTRAL)),
            Map.entry("chanterelle", new Info(Tier.NORMAL, Attitude.NEUTRAL)),
            Map.entry("tsar_gorokh", new Info(Tier.ELITE, Attitude.HOSTILE)),
            Map.entry("pea_soldier", new Info(Tier.NORMAL, Attitude.HOSTILE)));

    private static String path(Entity e) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        return AnimalFolklore.MODID.equals(id.getNamespace()) ? id.getPath() : null;
    }

    // ------------------------------------------------------------------ 서버 → 클라이언트 (서버에만 있는 값)

    @Override
    public boolean shouldRequestData(EntityAccessor accessor) {
        return path(accessor.getEntity()) != null;
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        Entity e = accessor.getEntity();
        CompoundTag tag = new CompoundTag();
        if (e instanceof VermilionBirdEntity b) {
            tag.putBoolean("p2", b.isPhaseTwo());
            tag.putBoolean("reborn", b.isReborn());
        } else if (e instanceof AzureDragonEntity b) {
            tag.putBoolean("p2", b.isPhaseTwo());
        } else if (e instanceof WhiteTigerEntity b) {
            tag.putBoolean("p2", b.isPhaseTwo());
        } else if (e instanceof BlackTortoiseEntity b) {
            tag.putBoolean("p2", b.isPhaseTwo());
        } else if (e instanceof com.example.animalfolklore.qilin.QilinEntity b) {
            tag.putBoolean("p2", b.isPhaseTwo());
        } else if (e instanceof BulgasariEntity b) {
            tag.putInt("iron", b.getIronEaten());
        } else if (e instanceof WaterGhostEntity g && g.isClinging()) {
            tag.putFloat("grip", g.getGripDamage());
        } else if (e instanceof RaijuEntity r && !r.isWolf() && r.isInCombat()) {
            tag.putInt("evolve", r.ticksToEvolve());
        } else if (e instanceof PoludnitsaEntity p) {
            tag.putInt("left", p.ticksLeft());
        }
        if (!tag.isEmpty()) {
            data.put(KEY, tag);
        }
    }

    // ------------------------------------------------------------------ 화면

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Entity e = accessor.getEntity();
        String path = path(e);
        if (path == null) {
            return;
        }
        Info info = INFO.get(path);
        if (info != null) {
            Attitude attitude = info.attitude();
            if (e instanceof HaetaeEntity h && h.isCompanion()) {
                attitude = Attitude.FRIENDLY;
            }
            tooltip.add(Component.translatable("jade.animalfolklore.tier." + info.tier().name().toLowerCase())
                    .withStyle(info.tier().color)
                    .append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("jade.animalfolklore.attitude." + attitude.name().toLowerCase())
                            .withStyle(attitude.color)));
        }
        CompoundTag tag = accessor.getServerData().getCompoundOrEmpty(KEY);

        // 사방신: 단계 · 영역 · 신수의 저항
        if (StatusProvider.isBoss(e)) {
            boolean p2 = tag.getBooleanOr("p2", false);
            tooltip.add(Component.translatable(p2 ? "jade.animalfolklore.phase2" : "jade.animalfolklore.phase1")
                    .withStyle(p2 ? ChatFormatting.RED : ChatFormatting.GRAY));
            tooltip.add(Component.translatable("jade.animalfolklore.domain." + path).withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.translatable("jade.animalfolklore.guardian_resist").withStyle(ChatFormatting.DARK_AQUA));
            if (e instanceof VermilionBirdEntity bird) {
                line(tooltip, tag.getBooleanOr("reborn", false) ? "reborn_used" : "reborn_ready", ChatFormatting.GOLD);
                if (bird.isPerched()) {
                    line(tooltip, "perched", ChatFormatting.GRAY);
                }
            } else if (e instanceof AzureDragonEntity dragon && dragon.isStorm()) {
                line(tooltip, "storm", ChatFormatting.DARK_PURPLE);
            } else if (e instanceof BlackTortoiseEntity tortoise && tortoise.isSwimmingBoss()) {
                line(tooltip, "swimming", ChatFormatting.AQUA);
            }
            return;
        }

        if (e instanceof HaetaeEntity h) {
            if (h.isStatue()) {
                line(tooltip, "statue", ChatFormatting.GRAY);
            } else if (h.isPinning()) {
                line(tooltip, "pinning", ChatFormatting.RED);
            } else if (h.isCharging()) {
                line(tooltip, "charging", ChatFormatting.RED);
            }
        } else if (e instanceof BulgasariEntity) {
            int iron = tag.getIntOr("iron", 0);
            if (iron > 0) {
                tooltip.add(Component.translatable("jade.animalfolklore.iron_eaten", iron).withStyle(ChatFormatting.GRAY));
            }
        } else if (e instanceof DraugrEntity d && d.isEnraged()) {
            line(tooltip, "enraged", ChatFormatting.RED);
        } else if (e instanceof WaterGhostEntity g && g.isClinging()) {
            int dealt = (int) tag.getFloatOr("grip", 0.0f);
            tooltip.add(Component.translatable("jade.animalfolklore.clinging", dealt, (int) WaterGhostEntity.BREAK_DAMAGE_PUBLIC)
                    .withStyle(ChatFormatting.DARK_AQUA));
        } else if (e instanceof RaijuEntity r) {
            if (r.isWolf()) {
                line(tooltip, "raiju_wolf", ChatFormatting.YELLOW);
            } else {
                line(tooltip, "raiju_weasel", ChatFormatting.GRAY);
                int evolve = tag.getIntOr("evolve", -1);
                if (evolve >= 0) {
                    tooltip.add(Component.translatable("jade.animalfolklore.raiju_evolve", StatusProvider.seconds(evolve))
                            .withStyle(ChatFormatting.YELLOW));
                }
            }
        } else if (e instanceof PoludnitsaEntity) {
            int left = tag.getIntOr("left", -1);
            if (left >= 0) {
                tooltip.add(Component.translatable("jade.animalfolklore.vanish", StatusProvider.seconds(left)).withStyle(ChatFormatting.GRAY));
            }
        } else if (e instanceof JiangshiEntity j && j.isSealed()) {
            line(tooltip, "sealed", ChatFormatting.GOLD);
        } else if (e instanceof KappaEntity k && k.isDishEmpty()) {
            line(tooltip, "dish_empty", ChatFormatting.AQUA);
        } else if (e instanceof RedcapEntity r && r.isCapDry()) {
            line(tooltip, "cap_dry", ChatFormatting.GRAY);
        } else if (e instanceof FireRatEntity f && f.isFleeing()) {
            line(tooltip, "fleeing", ChatFormatting.GRAY);
        } else if (e instanceof PhoenixEntity p && p.isAwakened()) {
            line(tooltip, "awakened", ChatFormatting.GOLD);
        }
    }

    private static void line(ITooltip tooltip, String key, ChatFormatting color) {
        MutableComponent c = Component.translatable("jade.animalfolklore." + key);
        tooltip.add(c.withStyle(color));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
