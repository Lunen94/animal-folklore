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
    static final Shape MAMMOTH = new Shape(128, 128, 9.0f, new P[]{
            new P("body", "", 0.0f, 8.0f, 0.0f, -7.0f, -7.0f, -10.0f, 14, 14, 20, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("hump", "body", 0.0f, 0.0f, 0.0f, -5.0f, -10.0f, -9.0f, 10, 4, 10, 0, 57, 0.0f, 0.0f, 0.0f, false),
            new P("skirt", "body", 0.0f, 0.0f, 0.0f, -7.5f, 5.0f, -9.5f, 15, 4, 19, 0, 34, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -4.0f, 10.0f, -1.0f, 0.0f, 0.0f, 2, 6, 2, 96, 71, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 4.0f, -10.0f, -5.0f, -5.0f, -7.0f, 10, 11, 7, 68, 34, 0.0f, 0.0f, 0.0f, false),
            new P("dome", "head", 0.0f, 0.0f, 0.0f, -4.0f, -8.0f, -6.0f, 8, 3, 6, 56, 71, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -5.0f, -2.0f, -2.0f, -1.0f, 0.0f, -1.5f, 1, 4, 3, 16, 82, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 5.0f, -2.0f, -2.0f, 0.0f, 0.0f, -1.5f, 1, 4, 3, 24, 82, 0.0f, 0.0f, 0.0f, true),
            new P("trunk1", "head", 0.0f, 5.0f, -6.0f, -2.0f, 0.0f, -2.0f, 4, 7, 4, 0, 71, 0.15f, 0.0f, 0.0f, false),
            new P("trunk2", "trunk1", 0.0f, 7.0f, 0.0f, -1.5f, 0.0f, -1.5f, 3, 6, 3, 84, 71, -0.5f, 0.0f, 0.0f, false),
            new P("tusk_r", "head", -3.0f, 4.0f, -6.0f, -1.0f, -1.0f, -8.0f, 2, 2, 8, 16, 71, 0.6f, 0.25f, 0.0f, false),
            new P("tusk_r2", "tusk_r", 0.0f, 0.0f, -8.0f, -1.0f, -1.0f, -6.0f, 2, 2, 6, 104, 71, -1.2f, 0.0f, 0.0f, false),
            new P("tusk_l", "head", 3.0f, 4.0f, -6.0f, -1.0f, -1.0f, -8.0f, 2, 2, 8, 36, 71, 0.6f, -0.25f, 0.0f, true),
            new P("tusk_l2", "tusk_l", 0.0f, 0.0f, -8.0f, -1.0f, -1.0f, -6.0f, 2, 2, 6, 0, 82, -1.2f, 0.0f, 0.0f, true),
            new P("leg0", "", -4.0f, 15.0f, -6.0f, -2.5f, 0.0f, -2.5f, 5, 9, 5, 40, 57, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 4.0f, 15.0f, -6.0f, -2.5f, 0.0f, -2.5f, 5, 9, 5, 60, 57, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -4.0f, 15.0f, 6.0f, -2.5f, 0.0f, -2.5f, 5, 9, 5, 80, 57, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 4.0f, 15.0f, 6.0f, -2.5f, 0.0f, -2.5f, 5, 9, 5, 100, 57, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape AUROCHS = new Shape(128, 64, 11.0f, new P[]{
            new P("body", "", 0.0f, 8.0f, 0.0f, -6.0f, -5.0f, -9.0f, 12, 10, 18, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("hump", "body", 0.0f, 0.0f, 0.0f, -5.0f, -7.0f, -8.0f, 10, 3, 7, 36, 28, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -4.0f, 9.0f, -1.0f, 0.0f, 0.0f, 2, 9, 2, 28, 28, 0.15f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 5.0f, -9.0f, -4.0f, -3.0f, -6.0f, 8, 8, 6, 0, 28, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 3.0f, -6.0f, -3.0f, -1.0f, -2.0f, 6, 4, 2, 86, 28, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -4.0f, -1.0f, -3.0f, -3.0f, 0.0f, -1.0f, 3, 1, 2, 14, 42, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 4.0f, -1.0f, -3.0f, 0.0f, 0.0f, -1.0f, 3, 1, 2, 24, 42, 0.0f, 0.0f, 0.0f, true),
            new P("horn_r", "head", -4.0f, -2.0f, -3.0f, -5.0f, -1.0f, -1.0f, 5, 2, 2, 102, 28, 0.0f, 0.3f, 0.3f, false),
            new P("horn_r2", "horn_r", -5.0f, 0.0f, 0.0f, -1.0f, -5.0f, -1.0f, 2, 5, 2, 70, 28, 0.6f, 0.0f, 0.0f, false),
            new P("horn_l", "head", 4.0f, -2.0f, -3.0f, 0.0f, -1.0f, -1.0f, 5, 2, 2, 0, 42, 0.0f, -0.3f, -0.3f, true),
            new P("horn_l2", "horn_l", 5.0f, 0.0f, 0.0f, -1.0f, -5.0f, -1.0f, 2, 5, 2, 78, 28, 0.6f, 0.0f, 0.0f, true),
            new P("leg0", "", -4.0f, 13.0f, -6.0f, -2.0f, 0.0f, -2.0f, 4, 11, 4, 60, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 4.0f, 13.0f, -6.0f, -2.0f, 0.0f, -2.0f, 4, 11, 4, 76, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -4.0f, 13.0f, 6.0f, -2.0f, 0.0f, -2.0f, 4, 11, 4, 92, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 4.0f, 13.0f, 6.0f, -2.0f, 0.0f, -2.0f, 4, 11, 4, 108, 0, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape ENTELODON = new Shape(128, 64, 9.0f, new P[]{
            new P("body", "", 0.0f, 10.0f, 0.0f, -5.0f, -5.0f, -8.0f, 10, 10, 16, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("hump", "body", 0.0f, 0.0f, 0.0f, -4.0f, -7.0f, -8.0f, 8, 3, 8, 12, 26, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -3.0f, 8.0f, -0.5f, 0.0f, 0.0f, 1, 5, 1, 90, 26, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 8.0f, -8.0f, -4.0f, -4.0f, -9.0f, 8, 8, 9, 52, 0, 0.0f, 0.0f, 0.0f, false),
            new P("jaw", "head", 0.0f, 4.0f, -1.0f, -3.5f, 0.0f, -8.0f, 7, 3, 8, 44, 26, 0.0f, 0.0f, 0.0f, false),
            new P("flange_r", "head", -4.0f, 2.0f, -6.0f, -1.0f, 0.0f, -1.5f, 1, 4, 3, 74, 26, 0.0f, 0.0f, 0.0f, false),
            new P("flange_l", "head", 4.0f, 2.0f, -6.0f, 0.0f, 0.0f, -1.5f, 1, 4, 3, 82, 26, 0.0f, 0.0f, 0.0f, true),
            new P("tusk_r", "head", -2.5f, 4.0f, -8.5f, -0.5f, -1.0f, -0.5f, 1, 3, 1, 94, 26, 0.0f, 0.0f, 0.0f, false),
            new P("tusk_l", "head", 2.5f, 4.0f, -8.5f, -0.5f, -1.0f, -0.5f, 1, 3, 1, 98, 26, 0.0f, 0.0f, 0.0f, true),
            new P("ear_r", "head", -3.0f, -4.0f, -1.0f, -1.0f, -3.0f, 0.0f, 2, 3, 1, 102, 26, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 3.0f, -4.0f, -1.0f, -1.0f, -3.0f, 0.0f, 2, 3, 1, 108, 26, 0.0f, 0.0f, 0.0f, true),
            new P("leg0", "", -3.0f, 15.0f, -5.0f, -1.5f, 0.0f, -1.5f, 3, 9, 3, 86, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 3.0f, 15.0f, -5.0f, -1.5f, 0.0f, -1.5f, 3, 9, 3, 98, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -3.0f, 15.0f, 5.0f, -1.5f, 0.0f, -1.5f, 3, 9, 3, 110, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 3.0f, 15.0f, 5.0f, -1.5f, 0.0f, -1.5f, 3, 9, 3, 0, 26, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape IRISH_ELK = new Shape(128, 64, 11.0f, new P[]{
            new P("body", "", 0.0f, 8.0f, 0.0f, -5.0f, -5.0f, -9.0f, 10, 10, 18, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -3.0f, -8.0f, -2.5f, -9.0f, -2.5f, 5, 10, 5, 56, 0, 0.4f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -4.0f, 9.0f, -1.0f, 0.0f, 0.0f, 2, 3, 2, 72, 28, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, -3.0f, -11.5f, -2.5f, -3.0f, -5.0f, 5, 5, 6, 0, 28, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 0.0f, -5.0f, -2.0f, -1.0f, -3.0f, 4, 3, 3, 58, 28, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -2.5f, -2.5f, -1.0f, -2.0f, -0.5f, -1.0f, 2, 1, 2, 88, 28, 0.0f, 0.0f, 0.4f, false),
            new P("ear_l", "head", 2.5f, -2.5f, -1.0f, 0.0f, -0.5f, -1.0f, 2, 1, 2, 96, 28, 0.0f, 0.0f, -0.4f, true),
            new P("antler_r", "head", -2.0f, -3.0f, -1.0f, -7.0f, -0.5f, -0.5f, 7, 1, 1, 104, 28, 0.0f, 0.0f, 0.25f, false),
            new P("palm_r", "antler_r", -7.0f, 0.0f, 0.0f, -7.0f, -7.0f, -0.5f, 8, 7, 1, 22, 28, -1.0f, 0.0f, 0.2f, false),
            new P("tine_r", "palm_r", -7.0f, -7.0f, 0.0f, -0.5f, -3.0f, -0.5f, 1, 3, 1, 80, 28, 0.0f, 0.0f, -0.3f, false),
            new P("antler_l", "head", 2.0f, -3.0f, -1.0f, 0.0f, -0.5f, -0.5f, 7, 1, 1, 0, 39, 0.0f, 0.0f, -0.25f, true),
            new P("palm_l", "antler_l", 7.0f, 0.0f, 0.0f, -1.0f, -7.0f, -0.5f, 8, 7, 1, 40, 28, -1.0f, 0.0f, -0.2f, true),
            new P("tine_l", "palm_l", 7.0f, -7.0f, 0.0f, -0.5f, -3.0f, -0.5f, 1, 3, 1, 84, 28, 0.0f, 0.0f, 0.3f, true),
            new P("leg0", "", -3.0f, 13.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 76, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 3.0f, 13.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 88, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -3.0f, 13.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 100, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 3.0f, 13.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 11, 3, 112, 0, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape MOA = new Shape(128, 64, 10.0f, new P[]{
            new P("body", "", 0.0f, 10.0f, 0.0f, -4.0f, -4.0f, -6.0f, 8, 8, 12, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -2.0f, -5.0f, -1.5f, -12.0f, -1.5f, 3, 13, 3, 40, 0, 0.15f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -2.0f, 6.0f, -3.0f, 0.0f, 0.0f, 6, 4, 4, 76, 0, -0.4f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, -4.0f, -7.0f, -2.0f, -2.0f, -4.0f, 4, 3, 5, 96, 0, 0.0f, 0.0f, 0.0f, false),
            new P("beak", "head", 0.0f, 0.5f, -4.0f, -1.0f, -0.5f, -3.0f, 2, 2, 3, 114, 0, 0.0f, 0.0f, 0.0f, false),
            new P("legR", "", -2.5f, 14.0f, 0.0f, -1.5f, 0.0f, -1.5f, 3, 10, 3, 52, 0, 0.0f, 0.0f, 0.0f, false),
            new P("legL", "", 2.5f, 14.0f, 0.0f, -1.5f, 0.0f, -1.5f, 3, 10, 3, 64, 0, 0.0f, 0.0f, 0.0f, true),
            new P("foot_r", "legR", 0.0f, 10.0f, 0.0f, -2.0f, -1.0f, -3.0f, 4, 1, 4, 0, 20, 0.0f, 0.0f, 0.0f, false),
            new P("foot_l", "legL", 0.0f, 10.0f, 0.0f, -2.0f, -1.0f, -3.0f, 4, 1, 4, 16, 20, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape DODO = new Shape(128, 64, 4.0f, new P[]{
            new P("body", "", 0.0f, 16.0f, 0.0f, -4.0f, -4.0f, -5.0f, 8, 8, 10, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -3.0f, -4.0f, -2.0f, -4.0f, -2.0f, 4, 4, 3, 78, 0, 0.0f, 0.0f, 0.0f, false),
            new P("wing_r", "body", -4.0f, -2.0f, -1.0f, -1.0f, 0.0f, -2.0f, 1, 4, 5, 36, 0, 0.0f, 0.0f, 0.0f, false),
            new P("wing_l", "body", 4.0f, -2.0f, -1.0f, 0.0f, 0.0f, -2.0f, 1, 4, 5, 48, 0, 0.0f, 0.0f, 0.0f, true),
            new P("tail", "body", 0.0f, -3.0f, 5.0f, -2.0f, -2.0f, 0.0f, 4, 4, 2, 106, 0, 0.5f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 10.0f, -6.0f, -2.5f, -4.0f, -3.0f, 5, 5, 4, 60, 0, 0.0f, 0.0f, 0.0f, false),
            new P("beak", "head", 0.0f, -1.0f, -3.0f, -1.5f, -1.0f, -4.0f, 3, 3, 4, 92, 0, 0.0f, 0.0f, 0.0f, false),
            new P("hook", "beak", 0.0f, 1.0f, -4.0f, -1.0f, -0.5f, -1.0f, 2, 2, 1, 8, 18, 0.0f, 0.0f, 0.0f, false),
            new P("legR", "", -2.0f, 20.0f, 0.0f, -1.0f, 0.0f, -1.0f, 2, 4, 2, 118, 0, 0.0f, 0.0f, 0.0f, false),
            new P("legL", "", 2.0f, 20.0f, 0.0f, -1.0f, 0.0f, -1.0f, 2, 4, 2, 0, 18, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape AMMONITE = new Shape(128, 64, 0.0f, new P[]{
            new P("shell", "", 0.0f, 19.0f, 0.0f, -2.0f, -5.0f, -2.0f, 4, 9, 9, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("coil", "shell", 0.0f, 0.0f, 0.0f, -2.5f, -3.0f, 0.0f, 5, 5, 5, 26, 0, 0.0f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 20.0f, -2.0f, -2.5f, -2.0f, -3.0f, 5, 5, 3, 46, 0, 0.0f, 0.0f, 0.0f, false),
            new P("tentacle0", "head", -1.5f, -0.5f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 62, 0, -0.06f, -0.12f, 0.0f, false),
            new P("tentacle1", "head", 0.0f, -1.0f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 74, 0, -0.09f, 0.0f, 0.0f, false),
            new P("tentacle2", "head", 1.5f, -0.5f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 86, 0, -0.06f, 0.12f, 0.0f, false),
            new P("tentacle3", "head", -1.5f, 1.5f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 98, 0, 0.06f, -0.12f, 0.0f, false),
            new P("tentacle4", "head", 0.0f, 2.0f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 110, 0, 0.09f, 0.0f, 0.0f, false),
            new P("tentacle5", "head", 1.5f, 1.5f, -3.0f, -0.5f, -0.5f, -5.0f, 1, 1, 5, 0, 18, 0.06f, 0.12f, 0.0f, false),
    });
    static final Shape TRILOBITE = new Shape(128, 64, 0.0f, new P[]{
            new P("body", "", 0.0f, 23.0f, 0.0f, -3.0f, -1.5f, -4.0f, 6, 2, 9, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("pygidium", "body", 0.0f, 0.0f, 5.0f, -2.5f, -1.0f, 0.0f, 5, 1, 3, 74, 0, 0.0f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 23.0f, -4.0f, -4.0f, -1.5f, -4.0f, 8, 2, 4, 30, 0, 0.0f, 0.0f, 0.0f, false),
            new P("antenna_r", "head", -1.5f, -0.5f, -4.0f, -0.5f, -0.5f, -4.0f, 1, 1, 4, 54, 0, 0.0f, 0.4f, 0.0f, false),
            new P("antenna_l", "head", 1.5f, -0.5f, -4.0f, -0.5f, -0.5f, -4.0f, 1, 1, 4, 64, 0, 0.0f, -0.4f, 0.0f, true),
    });
    static final Shape LOKI_MARE = new Shape(128, 64, 12.0f, new P[]{
            new P("body", "", 0.0f, 8.0f, 0.0f, -4.0f, -4.0f, -9.0f, 8, 8, 18, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -2.0f, -8.0f, -2.0f, -10.0f, -2.0f, 4, 10, 5, 52, 0, 0.5f, 0.0f, 0.0f, false),
            new P("mane", "neck", 0.0f, 0.0f, 0.0f, -1.0f, -10.0f, 2.5f, 2, 10, 1, 36, 26, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -3.0f, 9.0f, -1.5f, 0.0f, 0.0f, 3, 10, 3, 0, 26, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, -2.5f, -12.5f, -2.5f, -2.0f, -7.0f, 5, 5, 7, 12, 26, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -1.5f, -2.0f, -1.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 42, 26, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 1.5f, -2.0f, -1.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 46, 26, 0.0f, 0.0f, 0.0f, true),
            new P("leg0", "", -2.5f, 12.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 70, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 2.5f, 12.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 82, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -2.5f, 12.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 94, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 2.5f, 12.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 106, 0, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape SVADILFARI = new Shape(128, 64, 12.0f, new P[]{
            new P("body", "", 0.0f, 8.0f, 0.0f, -4.0f, -4.0f, -9.0f, 8, 8, 18, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("neck", "body", 0.0f, -2.0f, -8.0f, -2.0f, -10.0f, -2.0f, 4, 10, 5, 52, 0, 0.5f, 0.0f, 0.0f, false),
            new P("mane", "neck", 0.0f, 0.0f, 0.0f, -1.0f, -10.0f, 2.5f, 2, 10, 1, 36, 26, 0.0f, 0.0f, 0.0f, false),
            new P("tail", "body", 0.0f, -3.0f, 9.0f, -1.5f, 0.0f, 0.0f, 3, 10, 3, 0, 26, 0.3f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, -2.5f, -12.5f, -2.5f, -2.0f, -7.0f, 5, 5, 7, 12, 26, 0.0f, 0.0f, 0.0f, false),
            new P("ear_r", "head", -1.5f, -2.0f, -1.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 42, 26, 0.0f, 0.0f, 0.0f, false),
            new P("ear_l", "head", 1.5f, -2.0f, -1.0f, -0.5f, -2.0f, -0.5f, 1, 2, 1, 46, 26, 0.0f, 0.0f, 0.0f, true),
            new P("leg0", "", -2.5f, 12.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 70, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg1", "", 2.5f, 12.0f, -7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 82, 0, 0.0f, 0.0f, 0.0f, true),
            new P("leg2", "", -2.5f, 12.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 94, 0, 0.0f, 0.0f, 0.0f, false),
            new P("leg3", "", 2.5f, 12.0f, 7.0f, -1.5f, 0.0f, -1.5f, 3, 12, 3, 106, 0, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape LOKI_HAWK = new Shape(128, 64, 5.0f, new P[]{
            new P("body", "", 0.0f, 16.0f, 0.0f, -3.0f, -3.0f, -5.0f, 6, 6, 10, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("wing_r", "body", -3.0f, -2.0f, -2.0f, -12.0f, 0.0f, -3.0f, 12, 1, 8, 32, 0, 0.0f, 0.0f, 0.0f, false),
            new P("wing_l", "body", 3.0f, -2.0f, -2.0f, 0.0f, 0.0f, -3.0f, 12, 1, 8, 72, 0, 0.0f, 0.0f, 0.0f, true),
            new P("tail", "body", 0.0f, -2.0f, 5.0f, -3.0f, 0.0f, 0.0f, 6, 1, 6, 18, 16, 0.0f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 13.0f, -5.0f, -2.5f, -3.0f, -4.0f, 5, 5, 4, 0, 16, 0.0f, 0.0f, 0.0f, false),
            new P("beak", "head", 0.0f, -0.5f, -4.0f, -1.0f, -1.0f, -2.0f, 2, 2, 2, 50, 16, 0.0f, 0.0f, 0.0f, false),
            new P("legR", "", -1.5f, 19.0f, 0.0f, -0.5f, 0.0f, -0.5f, 1, 5, 1, 42, 16, 0.0f, 0.0f, 0.0f, false),
            new P("legL", "", 1.5f, 19.0f, 0.0f, -0.5f, 0.0f, -0.5f, 1, 5, 1, 46, 16, 0.0f, 0.0f, 0.0f, true),
    });
    static final Shape LOKI_SEAL = new Shape(128, 64, 0.0f, new P[]{
            new P("body", "", 0.0f, 20.0f, 0.0f, -5.0f, -4.0f, -8.0f, 10, 8, 16, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("flipper_r", "body", -5.0f, 2.0f, -4.0f, -4.0f, 0.0f, -1.5f, 4, 1, 3, 114, 0, 0.0f, 0.0f, -0.3f, false),
            new P("flipper_l", "body", 5.0f, 2.0f, -4.0f, 0.0f, 0.0f, -1.5f, 4, 1, 3, 0, 24, 0.0f, 0.0f, 0.3f, true),
            new P("fluke", "body", 0.0f, 1.0f, 8.0f, -4.0f, -0.5f, 0.0f, 8, 1, 4, 78, 0, 0.0f, 0.0f, 0.0f, false),
            new P("head", "", 0.0f, 18.0f, -8.0f, -3.5f, -3.0f, -6.0f, 7, 6, 6, 52, 0, 0.0f, 0.0f, 0.0f, false),
            new P("snout", "head", 0.0f, 1.0f, -6.0f, -2.0f, -1.0f, -2.0f, 4, 3, 2, 102, 0, 0.0f, 0.0f, 0.0f, false),
    });
    static final Shape LOKI_FLY = new Shape(128, 64, 0.0f, new P[]{
            new P("body", "", 0.0f, 20.0f, 0.0f, -2.0f, -2.0f, -2.0f, 4, 4, 5, 0, 0, 0.0f, 0.0f, 0.0f, false),
            new P("wing_r", "body", -1.0f, -2.0f, 0.0f, -5.0f, 0.0f, -1.0f, 5, 1, 4, 32, 0, 0.0f, 0.0f, 0.3f, false),
            new P("wing_l", "body", 1.0f, -2.0f, 0.0f, 0.0f, 0.0f, -1.0f, 5, 1, 4, 50, 0, 0.0f, 0.0f, -0.3f, true),
            new P("head", "", 0.0f, 20.0f, -2.0f, -2.0f, -2.0f, -3.0f, 4, 4, 3, 18, 0, 0.0f, 0.0f, 0.0f, false),
    });

    static Shape get(String kind) {
        return switch (kind) {
            case "baekrok" -> BAEKROK;
            case "bulgae" -> BULGAE;
            case "glyptodon" -> GLYPTODON;
            case "steller_sea_cow" -> STELLER_SEA_COW;
            case "mammoth" -> MAMMOTH;
            case "aurochs" -> AUROCHS;
            case "entelodon" -> ENTELODON;
            case "irish_elk" -> IRISH_ELK;
            case "moa" -> MOA;
            case "dodo" -> DODO;
            case "ammonite" -> AMMONITE;
            case "trilobite" -> TRILOBITE;
            case "loki_mare" -> LOKI_MARE;
            case "svadilfari" -> SVADILFARI;
            case "loki_hawk" -> LOKI_HAWK;
            case "loki_seal" -> LOKI_SEAL;
            case "loki_fly" -> LOKI_FLY;
            default -> throw new IllegalArgumentException(kind);
        };
    }
}
