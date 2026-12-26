package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.server.level.ServerLevel;

/** 발전과제 탭 순서: 바닐라 → 모드 이름순. 같은 모드의 탭은 늘 붙어 있고, 우리 탭은 장비·수호신·북유럽·제작 순서. */
public final class TabOrder {
    private static final List<String> VANILLA = List.of("story/root", "nether/root", "end/root", "adventure/root", "husbandry/root");
    private static final List<String> OURS = List.of("gear", "guardian", "norse", "craft");
    private static final Comparator<AdvancementNode> ORDER = Comparator.<AdvancementNode>comparingInt(n -> space(n).equals("minecraft") ? 0 : 1).thenComparing(TabOrder::space).thenComparingInt(TabOrder::rank).thenComparing(n -> n.holder().id().getPath());

    private TabOrder() {
    }

    private static String space(AdvancementNode n) {
        return n.holder().id().getNamespace();
    }

    private static int rank(AdvancementNode n) {
        String path = n.holder().id().getPath(), space = space(n);
        int i = space.equals("minecraft") ? VANILLA.indexOf(path) : space.equals(AnimalFolklore.MODID) ? OURS.indexOf(path.split("/")[0]) : 0;
        return i < 0 ? 99 : i;
    }

    public static void sort(Set<AdvancementNode> roots) {
        List<AdvancementNode> all = new ArrayList<>(roots);
        all.sort(ORDER);
        roots.clear();
        roots.addAll(all);
    }

    /** 자동 시험: 화면이 받는 순서를 그대로 받아 적는다. */
    public static void selfTest(ServerLevel level) {
        List<String> got = new ArrayList<>();
        AdvancementTree tree = level.getServer().getAdvancements().tree();
        tree.setListener(new AdvancementTree.Listener() {
            @Override
            public void onAddAdvancementRoot(AdvancementNode node) {
                if (node.advancement().display().isPresent()) got.add(node.holder().id().toString());
            }

            @Override
            public void onRemoveAdvancementRoot(AdvancementNode node) {
            }

            @Override
            public void onAddAdvancementTask(AdvancementNode node) {
            }

            @Override
            public void onRemoveAdvancementTask(AdvancementNode node) {
            }

            @Override
            public void onAdvancementsCleared() {
            }
        });
        tree.setListener(null);
        System.out.println("SMOKE taborder " + got);
    }
}
