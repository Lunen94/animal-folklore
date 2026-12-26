package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 모드 전용 소리 (assets/animalfolklore/sounds.json). 합성 도구: tools/vermilion_sounds.py */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, AnimalFolklore.MODID);

    /** 주작: 매처럼 "삐이이익—" 하고 쉰 목소리로 길게 내려오는 울음. */
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_AMBIENT = register("entity.vermilion_bird.ambient");
    /** 주작: 맞았을 때 짧고 날카로운 "삑!" */
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_HURT = register("entity.vermilion_bird.hurt");
    /** 주작: 기술 쓰기 전·등장할 때 크고 거친 포효. */
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_ROAR = register("entity.vermilion_bird.roar");
    /** 주작: 쓰러질 때 길게 꺾이며 잦아드는 울음. */
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_DEATH = register("entity.vermilion_bird.death");

    /** 불사조: 맞았을 때 높고 맑은 "삐!" (주작보다 높고 덜 쉰 소리). */
    public static final DeferredHolder<SoundEvent, SoundEvent> PHOENIX_HURT = register("entity.phoenix.hurt");
    /** 불사조: 쓰러질 때 높게 꺾이며 잦아드는 울음. */
    public static final DeferredHolder<SoundEvent, SoundEvent> PHOENIX_DEATH = register("entity.phoenix.death");

    /** 우피르: 거친 숨과 낮은 으르렁 (사용자 지적 2026-12-26: 박쥐·팬텀 소리가 새소리 같다). */
    public static final DeferredHolder<SoundEvent, SoundEvent> UPIR_AMBIENT = register("entity.upir.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> UPIR_HURT = register("entity.upir.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> UPIR_DEATH = register("entity.upir.death");
    /** 백호: 낮게 시작해 치솟았다 길게 끄는 호랑이 포효 (산에 메아리친다). */
    public static final DeferredHolder<SoundEvent, SoundEvent> WHITE_TIGER_ROAR = register("entity.white_tiger.roar");
    /** 백호: 평소의 낮은 으르렁. */
    public static final DeferredHolder<SoundEvent, SoundEvent> WHITE_TIGER_GROWL = register("entity.white_tiger.growl");
    /** 백호: 짧고 거친 으르렁 (맞았을 때·덮칠 때). */
    public static final DeferredHolder<SoundEvent, SoundEvent> WHITE_TIGER_SNARL = register("entity.white_tiger.snarl");
    /** 백호: 쓰러질 때 길게 잦아드는 포효. */
    public static final DeferredHolder<SoundEvent, SoundEvent> WHITE_TIGER_DEATH = register("entity.white_tiger.death");
    /** 청룡·기린이 쓰러지는 소리 (엔더 드래곤 소리 대신). */
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_DEATH = register("entity.dragon.death");

    /** 기린 지팡이 우클릭: 기린의 영혼이 내달릴 때 신비로운 울림 (사용자가 준 녹음 앞 3.6초, 끝을 잦아들게). */
    public static final DeferredHolder<SoundEvent, SoundEvent> QILIN_SPIRIT_RELEASE = register("item.qilin_staff.spirit");

    /** 던진 궁니르: 던질 때·맞을 때·돌아올 때 (전용 소리를 넣기 전에는 삼지창 소리, sounds.json). */
    public static final DeferredHolder<SoundEvent, SoundEvent> GUNGNIR_THROW = register("item.gungnir.throw"),
            GUNGNIR_HIT = register("item.gungnir.hit"), GUNGNIR_RETURN = register("item.gungnir.return");

    /** 청룡 스테프: 번개가 터질 때 짧은 전기 방전 소리 (사용자가 준 녹음, 모노·음량 다듬음). */
    public static final DeferredHolder<SoundEvent, SoundEvent> AZURE_STAFF_ZAP = register("item.azure_dragon_staff.zap");

    /** 장산범: 사람을 꾀는 소리 (여자 울음 실제 녹음 + 합성 흐느낌·신음·훌쩍임. 멀리서 들리게 다듬음). */
    public static final DeferredHolder<SoundEvent, SoundEvent> JANGSANBEOM_CRY = register("entity.jangsanbeom.cry");
    /** 장산범: 등 뒤 가까이서 들리는 거친 숨소리 (실제 녹음 + 합성). */
    public static final DeferredHolder<SoundEvent, SoundEvent> JANGSANBEOM_BREATH = register("entity.jangsanbeom.breath");
    /** 장산범: 멀리서 들리는 여자 비명 (실제 녹음). */
    public static final DeferredHolder<SoundEvent, SoundEvent> JANGSANBEOM_SCREAM = register("entity.jangsanbeom.scream");

    private ModSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
