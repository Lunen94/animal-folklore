package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.ModelPart;

/** 만들어진 모델(…Geo)에서 이름으로 부위를 찾는다. */
public final class Parts {
    private Parts() {}

    public static ModelPart find(ModelPart root, String paths, String name) {
        for (String e : paths.split(";")) {
            if (!e.startsWith(name + "=")) continue;
            ModelPart p = root;
            for (String n : e.substring(name.length() + 1).split("/")) p = p.getChild(n);
            return p;
        }
        throw new IllegalArgumentException(name);
    }

    public static boolean has(String paths, String name) {
        return paths.startsWith(name + "=") || paths.contains(";" + name + "=");
    }

    /** name0, name1 … 이 이어지는 만큼. */
    public static ModelPart[] chain(ModelPart root, String paths, String name) {
        int n = 0;
        while (has(paths, name + n)) n++;
        ModelPart[] out = new ModelPart[n];
        for (int i = 0; i < n; i++) out[i] = find(root, paths, name + i);
        return out;
    }
}
