package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.EliteVisual;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;

/** 엘리트 공용 렌더러 (종류마다 모델·텍스처·그림자·크기·발광). */
public class EliteRenderer<T extends Mob> extends MobRenderer<T, EliteRenderState, EntityModel<? super EliteRenderState>> {
    protected final Identifier texture;
    private final float scale;
    private final boolean glow;

    public EliteRenderer(EntityRendererProvider.Context ctx, EntityModel<? super EliteRenderState> model, String name, float shadow, float scale, boolean glow) {
        super(ctx, model, shadow * scale);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
        this.glow = glow;
    }

    @Override
    public EliteRenderState createRenderState() {
        return new EliteRenderState();
    }

    @Override
    public void extractRenderState(T e, EliteRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive() || e.getTarget() != null;
        s.airborne = !e.onGround();
        s.sitting = e instanceof TamableAnimal t && t.isInSittingPose();
        s.riding = e.isPassenger();
        s.barding = "";
        s.bardingColor = -1;
        if (e instanceof net.minecraft.world.entity.animal.equine.AbstractHorse) {
            net.minecraft.world.item.ItemStack a = e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
            if (!a.isEmpty()) {
                s.barding = BardingLayer.material(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(a.getItem()).getPath());
                if (s.barding.equals("leather")) s.bardingColor = net.minecraft.world.item.component.DyedItemColor.getOrDefault(a, 0xFFA06540) | 0xFF000000;
            }
        }
        if (e instanceof com.example.animalfolklore.kelite.SapsalEntity) {   // 삽살개 갑옷 · 바닐라 늑대 갑옷
            net.minecraft.world.item.ItemStack a = e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY);
            if (a.is(net.minecraft.world.item.Items.WOLF_ARMOR)) {
                s.barding = "sapsal_wolf";
                var dye = a.get(net.minecraft.core.component.DataComponents.DYED_COLOR);
                if (dye != null) s.bardingColor = dye.rgb() | 0xFF000000;
            } else if (!a.isEmpty()) {
                s.barding = "sapsal_armor";
            }
        }
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        s.left = com.example.animalfolklore.client.geo.BossPose.left(e, partial);
        s.act = e instanceof EliteVisual v0 ? v0.visualAct(partial) : 0.0f;
        if (e instanceof EliteVisual v) {
            s.form = v.visualForm();
            s.role = s.form;
            s.flag = v.visualFlag();
        }
    }

    /** 마갑 겹 그림을 단다 (armor = 같은 모양을 조금 부풀린 모델). */
    @SuppressWarnings("unchecked")
    public EliteRenderer<T> withBarding(EntityModel<EliteRenderState> armor) {
        this.addLayer(new BardingLayer((net.minecraft.client.renderer.entity.RenderLayerParent<EliteRenderState, EntityModel<? super EliteRenderState>>) (Object) this, armor));
        return this;
    }

    /** 스스로 빛나는 부분을 덧그린다 (textures/entity/<이름>_glow.png). */
    public EliteRenderer<T> withGlow(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        return this;
    }

    @Override
    protected void scale(EliteRenderState s, PoseStack pose) {
        float k = this.scale * (s.isBaby ? 0.5f : 1.0f);   // 새끼는 절반 (번식하는 동물)
        if (k != 1.0f) pose.scale(k, k, k);
    }

    @Override
    protected int getBlockLightLevel(T e, BlockPos pos) {
        return this.glow ? 15 : super.getBlockLightLevel(e, pos);
    }

    @Override
    public Identifier getTextureLocation(EliteRenderState s) {
        return this.texture;
    }
}
