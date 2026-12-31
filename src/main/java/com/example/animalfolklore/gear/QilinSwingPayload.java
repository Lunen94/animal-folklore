package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 클라 → 서버: 기린·청룡 지팡이를 허공에 휘둘렀다 (좌클릭). 서버가 기린의 기운 / 낙뢰를 쏜다. */
public record QilinSwingPayload() implements CustomPacketPayload {
    public static final QilinSwingPayload INSTANCE = new QilinSwingPayload();
    public static final Type<QilinSwingPayload> TYPE = new Type<>(AnimalFolklore.id("qilin_swing"));
    public static final StreamCodec<RegistryFriendlyByteBuf, QilinSwingPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(QilinSwingPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                if (QilinStaff.holds(sp)) QilinStaff.swing(sp);
                else if (com.example.animalfolklore.craft.CommonGear.holdsSickle(sp)) com.example.animalfolklore.craft.CommonGear.swing(sp);
                else if (AzureStaff.holds(sp)) AzureStaff.swing(sp, null);
                else if (com.example.animalfolklore.craft.SkyEvents.holdsWand(sp)) com.example.animalfolklore.craft.SkyEvents.swing(sp, null);
                else if (com.example.animalfolklore.craft.SpoilsGear.holdsWand(sp)) com.example.animalfolklore.craft.SpoilsGear.swing(sp, null);
                else if (com.example.animalfolklore.craft.GuardianLineEvents.holdsFan(sp)) com.example.animalfolklore.craft.GuardianLineEvents.fanShot(sp);
                else if (com.example.animalfolklore.craft.GuardianLineEvents.holdsSpear(sp)) com.example.animalfolklore.craft.GuardianLineEvents.spearCrackle(sp);
            }
        });
    }
}
