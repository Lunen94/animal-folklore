package com.example.animalfolklore.ancient.client;

/** 자동 생성: tools/ancient_gen.py (손으로 고치지 말 것). 상자: 이름, 부모, 회전축, 상자 시작점, 크기, UV, 회전, 좌우 뒤집기. */
final class AncientShapes {
    private AncientShapes() {}

    record P(String name, String parent, float px, float py, float pz, float x, float y, float z, int w, int h, int d, int u, int v, float rx, float ry, float rz, boolean mirror) {}

    record Shape(int texW, int texH, float legLen, P[] parts) {}

    static final Shape BAEKROK = new Shape(128, 64, 11.0f, new P[]{
            new P("body", "", 0.0f, 9.0f, 0.0f, -4.0f, -4.0f, -8.0f, 8, 8, 16, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -2.0f, -7.0f, -2.0f, -9.0f, -2.0f, 4, 10, 4, 48, 0, 0.35f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -3.0f, 8.0f, -1.0f, 0.0f, 0.0f, 2, 3, 2, 40, 24, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, -1.0f, -10.0f, -2.5f, -3.0f, -4.0f, 5, 5, 5, 0, 24, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 0.0f, -4.0f, -1.5f, -1.0f, -3.0f, 3, 3, 3, 28, 24, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -2.5f, -2.5f, 0.0f, -2.0f, -0.5f, -1.0f, 2, 1, 2, 56, 24, 0.0f, 0.0f, 0.4f, false),
            new P("ear_l", "head", 2.5f, -2.5f, 0.0f, 0.0f, -0.5f, -1.0f, 2, 1, 2, 64, 24, 0.0f, 0.0f, -0.4f, true),
            new P("antler_r", "head", -1.5f, -3.0f, -0.5f, -0.5f, -6.0f, -0.5f, 1, 6, 1, 20, 24, -0.3f, 0.0f, -0.35f, false),
            new P("tine_r1", "antler_r", 0.0f, -3.0f, 0.0f, -0.5f, -3.0f, -0.5f, 1, 3, 1, 48, 24, 0.8f, 0.0f, 0.0f, false),
            new P("tine_r2", "antler_r", 0.0f, -6.0f, 0.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 72, 24, 0.0f, 0.0f, -0.5249999999999999f, false),
            new P("antler_l", "head", 1.5f, -3.0f, -0.5f, -0.5f, -6.0f, -0.5f, 1, 6, 1, 24, 24, -0.3f, 0.0f, 0.35f, false),
            new P("tine_l1", "antler_l", 0.0f, -3.0f, 0.0f, -0.5f, -3.0f, -0.5f, 1, 3, 1, 52, 24, 0.8f, 0.0f, 0.0f, false),
            new P("tine_l2", "antler_l", 0.0f, -6.0f, 0.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 76, 24, 0.0f, 0.0f, 0.5249999999999999f, false),
            new P("leg0", "", -2.5f, 13.0f, -6.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 64, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 2.5f, 13.0f, -6.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 76, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -2.5f, 13.0f, 6.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 88, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 2.5f, 13.0f, 6.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 100, 0, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape BULGAE = new Shape(128, 64, 8.0f, new P[]{
            new P("body", "", 0.0f, 12.0f, 0.0f, -3.0f, -3.0f, -7.0f, 6, 7, 14, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("mane", "body", 0.0f, 0.0f, 0.0f, -4.0f, -4.5f, -8.0f, 8, 8, 6, 40, 0, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -2.0f, 7.0f, -1.5f, -1.5f, 0.0f, 3, 3, 9, 68, 0, 0.5f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 10.0f, -7.0f, -3.0f, -3.0f, -4.0f, 6, 6, 5, 92, 0, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 1.0f, -4.0f, -1.5f, -1.0f, -3.0f, 3, 3, 3, 36, 21, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -2.0f, -3.0f, -1.0f, -1.0f, -3.0f, 0.0f, 2, 3, 1, 48, 21, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 2.0f, -3.0f, -1.0f, -1.0f, -3.0f, 0.0f, 2, 3, 1, 54, 21, 0.0f, 0.0f, 0.0f, true),
            new P("leg0", "", -2.0f, 16.0f, -5.0f, -1.5f, 0.0f, -1.5f, 3, 8, 3, 114, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 2.0f, 16.0f, -5.0f, -1.5f, 0.0f, -1.5f, 3, 8, 3, 0, 21, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -2.0f, 16.0f, 5.0f, -1.5f, 0.0f, -1.5f, 3, 8, 3, 12, 21, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 2.0f, 16.0f, 5.0f, -1.5f, 0.0f, -1.5f, 3, 8, 3, 24, 21, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape GLYPTODON = new Shape(128, 64, 5.0f, new P[]{
            new P("body", "", 0.0f, 15.0f, 0.0f, -6.0f, -5.0f, -9.0f, 12, 9, 18, 68, 0, 0.0f, 0.0f, 0.0f, false),
            new P("shell", "body", 0.0f, 0.0f, 0.0f, -7.0f, -7.0f, -10.0f, 14, 8, 20, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("shell_top", "body", 0.0f, 0.0f, 0.0f, -5.0f, -9.0f, -8.0f, 10, 2, 16, 0, 28, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, 0.0f, 9.0f, -2.0f, -2.0f, 0.0f, 4, 4, 9, 52, 28, -0.25f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 16.0f, -9.0f, -2.5f, -2.0f, -4.0f, 5, 4, 4, 16, 46, 0.0f, 0.0f, 0.0f, false),
            new P("helm", "head", 0.0f, 0.0f, 0.0f, -3.0f, -3.0f, -3.5f, 6, 2, 4, 34, 46, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 0.0f, -4.0f, -1.5f, -0.5f, -2.0f, 3, 3, 2, 54, 46, 0.0f, 0.0f, 0.0f, false),
            new P("leg0", "", -4.0f, 19.0f, -6.0f, -2.0f, 0.0f, -2.0f, 4, 5, 4, 78, 28, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 4.0f, 19.0f, -6.0f, -2.0f, 0.0f, -2.0f, 4, 5, 4, 94, 28, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -4.0f, 19.0f, 6.0f, -2.0f, 0.0f, -2.0f, 4, 5, 4, 110, 28, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 4.0f, 19.0f, 6.0f, -2.0f, 0.0f, -2.0f, 4, 5, 4, 0, 46, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape STELLER_SEA_COW = new Shape(128, 64, 0.0f, new P[]{
            new P("body", "", 0.0f, 18.0f, 0.0f, -6.0f, -5.0f, -10.0f, 12, 10, 20, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("rear", "body", 0.0f, 0.0f, 10.0f, -5.0f, -4.0f, 0.0f, 10, 8, 10, 64, 0, 0.0f, 0.0f, 0.0f, false),
            new P("fluke", "rear", 0.0f, 0.0f, 10.0f, -8.0f, -1.0f, 0.0f, 16, 2, 5, 44, 30, 0.0f, 0.0f, 0.0f, false),
            new P("flipper_r", "body", -6.0f, 3.0f, -6.0f, -5.0f, 0.0f, -1.5f, 5, 1, 3, 86, 30, 0.0f, 0.0f, -0.5f, false),
            new P("flipper_l", "body", 6.0f, 3.0f, -6.0f, 0.0f, 0.0f, -1.5f, 5, 1, 3, 102, 30, 0.0f, 0.0f, 0.5f, true),
            new P("head", "", 0.0f, 18.0f, -10.0f, -3.5f, -3.0f, -6.0f, 7, 6, 6, 0, 30, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 0.5f, -6.0f, -3.0f, -1.5f, -3.0f, 6, 5, 3, 26, 30, 0.0f, 0.0f, 0.0f, false),
    });

    static Shape get(String kind) {
        return switch (kind) {
            case "baekrok" -> BAEKROK;
            case "bulgae" -> BULGAE;
            case "glyptodon" -> GLYPTODON;
            case "steller_sea_cow" -> STELLER_SEA_COW;
            default -> throw new IllegalArgumentException(kind);
        };
    }
}
