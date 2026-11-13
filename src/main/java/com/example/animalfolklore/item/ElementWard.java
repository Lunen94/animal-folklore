package com.example.animalfolklore.item;

import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 속성 막이 장비.
 * <ul>
 *   <li><b>화염</b>: 화완포 두루마기(장신구 몸 칸) + 살라만더 비늘 장갑(장신구 손 칸).
 *       한 부위마다 불 피해 -25%. 주작의 열기는 한 부위면 절반, 두 부위면 완전히 막는다.</li>
 * </ul>
 */
public final class ElementWard {
    private ElementWard() {}

    /** 차고 있는 화염 막이 장비 수 (0~2). */
    public static int fire(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return 0;
        }
        int n = 0;
        if (Accessories.isWearing(player, "body", ModItems.FIRE_RAT_ROBE.get())) {
            n++;
        }
        if (Accessories.isWearing(player, "hands", ModItems.SALAMANDER_GLOVES.get())) {
            n++;
        }
        return n;
    }

    /**
     * 차고 있는 방한 장비 수 (0~2). 현무의 혹한을 한 부위면 절반, 두 부위면 막는다.
     * 빅풋 털모자(머리 칸)·웬디고 얼음심장 허리띠(허리 칸)가 들어오면 여기서 센다. 지금은 아직 없다.
     */
    public static int cold(LivingEntity entity) {
        return 0;
    }

    /**
     * 차고 있는 칼바람 막이 장비 수 (0~2): 쇠바늘 팔찌(팔찌 칸) + 흰 털 망토(등 칸).
     * 백호의 칼바람과 출혈 효과 피해를 한 부위면 절반, 두 부위면 막는다.
     */
    public static int metal(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return 0;
        }
        int n = 0;
        if (Accessories.isWearing(player, "bracelet", ModItems.BRISTLE_BRACELET.get())) {
            n++;   // 쇠바늘 팔찌 (불가살이의 쇠바늘)
        }
        if (Accessories.isWearing(player, "back", ModItems.JANGSANBEOM_CLOAK.get())) {
            n++;   // 흰 털 망토 (장산범의 털)
        }
        return n;
    }

    /** 차고 있는 번개 막이 장비 수 (0~2). 청룡 2단계의 번개 두르기를 한 부위면 절반(마비 안 쌓임), 두 부위면 막는다. 장비는 아직 없다. */
    public static int storm(LivingEntity entity) {
        return 0;
    }

    /** 불 피해를 장비 수만큼 줄인다 (주작의 열기는 주작 쪽에서 따로 계산). */
    public static void onDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (!source.is(DamageTypeTags.IS_FIRE) || source.is(VermilionBirdEntity.HEAT_DAMAGE)) {
            return;
        }
        int pieces = fire(event.getEntity());
        if (pieces > 0) {
            event.setNewDamage(event.getNewDamage() * (1.0f - 0.25f * pieces));
        }
    }
}
