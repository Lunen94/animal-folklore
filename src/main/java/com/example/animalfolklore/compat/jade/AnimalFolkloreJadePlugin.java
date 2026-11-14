package com.example.animalfolklore.compat.jade;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.block.AzureDragonAltarBlock;
import com.example.animalfolklore.block.BlackTortoiseAltarBlock;
import com.example.animalfolklore.block.VermilionAltarBlock;
import com.example.animalfolklore.block.WhiteTigerAltarBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade(WAILA 후속) 연동. Jade가 깔려 있을 때만 Jade가 이 클래스를 찾아 불러온다 (선택 의존).
 * <ul>
 *   <li>동물설화 몹: 등급·성향, 사방신 영역·신수의 저항, 몹별 상태(분노·진화·붙잡기 등)</li>
 *   <li>모든 생물: 출혈·마비 겹, 기절, 기절 면역, 약화로 줄어든 보스 피해</li>
 *   <li>사방신 제단: 필요한 공물</li>
 * </ul>
 */
@WailaPlugin(AnimalFolklore.MODID)
public class AnimalFolkloreJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(StatusProvider.INSTANCE, LivingEntity.class);
        registration.registerEntityDataProvider(MobInfoProvider.INSTANCE, Mob.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(MobInfoProvider.INSTANCE, Mob.class);
        registration.registerEntityComponent(StatusProvider.INSTANCE, LivingEntity.class);
        registration.registerBlockComponent(AltarProvider.INSTANCE, VermilionAltarBlock.class);
        registration.registerBlockComponent(AltarProvider.INSTANCE, BlackTortoiseAltarBlock.class);
        registration.registerBlockComponent(AltarProvider.INSTANCE, WhiteTigerAltarBlock.class);
        registration.registerBlockComponent(AltarProvider.INSTANCE, AzureDragonAltarBlock.class);
    }
}
