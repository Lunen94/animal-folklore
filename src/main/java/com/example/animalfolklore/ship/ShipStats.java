package com.example.animalfolklore.ship;

/**
 * 배마다 다른 성능. 거북선이 가장 세다: 노꾼이 있어 맞바람에도 85% 로 가고, 가장 빠르고 잘 돌며,
 * 대포 14문 + 용머리 화포, 장전이 빠르고, 들이받기(충파)와 지붕 쇠꼬챙이까지 있다.
 */
public record ShipStats(float maxSpeed, float maxBack, double windFloor, float turnRate, int reload) {
    public static final ShipStats SAILBOAT = new ShipStats(0.35f, 0.12f, 0.55, 1.1f, 50);
    public static final ShipStats GALLEON = new ShipStats(0.32f, 0.10f, 0.55, 0.8f, 50);
    public static final ShipStats TURTLE_SHIP = new ShipStats(0.40f, 0.20f, 0.85, 1.25f, 30);

    public static ShipStats of(String design) {
        return switch (design) {
            case "galleon" -> GALLEON;
            case "turtle_ship" -> TURTLE_SHIP;
            default -> SAILBOAT;
        };
    }
}
