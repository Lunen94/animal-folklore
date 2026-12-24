import com.example.animalfolklore.kelite.client.EliteRenderState;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import com.example.animalfolklore.norse.client.*;
import com.example.animalfolklore.peril.client.PerilRenderState;
import java.io.File;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 새 보스 모델을 진짜 모델 클래스와 움직임 코드로 그린다 (게임 화면 아님). java BossShots <텍스처 폴더> <출력 폴더> */
public final class BossShots {
    static File out;

    static <S extends LivingEntityRenderState> void shot(String id, String tex, float scale, LayerDefinition l, java.util.function.Function<ModelPart, ? extends EntityModel<? super S>> f, S s, float age, float walk) throws Exception {
        s.ageInTicks = age;
        s.walkAnimationPos = walk * 7.0f;
        s.walkAnimationSpeed = walk > 0 ? 0.6f : 0.0f;
        EntityModel<? super S> m = f.apply(l.bakeRoot());
        m.setupAnim(s);
        SizeChart.render(new SizeChart.Entry(id, tex, scale, () -> m.root()), new File(out, id + ".png"));
        System.out.println("OK " + id);
    }

    public static void main(String[] a) throws Exception {
        SizeChart.texDir = a[0];
        out = new File(a[1]);
        out.mkdirs();
        for (int i = 0; i < 4; i++) {
            EliteRenderState s = new EliteRenderState();
            s.act = i == 2 ? 1 : 0;
            s.attackTime = i == 3 ? 0.4f : 0;
            shot("surtr" + i, "surtr", 6, SurtrModel.createBodyLayer(), SurtrModel::new, s, 20 + i * 9, i == 1 ? 0.6f : 0);
            EliteRenderState h = new EliteRenderState();
            h.act = s.act;
            h.attackTime = s.attackTime;
            shot("hel" + i, "hel", 6, HelModel.createBodyLayer(), HelModel::new, h, 20 + i * 9, i == 1 ? 0.6f : 0);
            PerilRenderState p = new PerilRenderState();
            p.mode = i == 2 ? 3 : i == 1 ? 1 : 0;
            p.hunting = i > 0;
            p.yRot = i == 3 ? 40 : 0;
            shot("jorm" + i, "jormungandr", 1.6f, JormungandrModel.createBodyLayer(), JormungandrModel::new, p, 20 + i * 30, 0);
            KfolkRenderState n = new KfolkRenderState();
            n.hunting = i > 0;
            n.attackTime = i == 3 ? 0.5f : 0;
            n.yRot = i == 2 ? 45 : 0;
            shot("nid" + i, "nidhogg", 2.6f, NidhoggModel.createBodyLayer(), NidhoggModel::new, n, 5 + i * 12, 0);
        }
    }
}
