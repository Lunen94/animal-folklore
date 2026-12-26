package com.example.animalfolklore.gear;

/**
 * 공중에서 점프 키를 '다시' 눌렀는지 (사용자 지적 2026-12-26: 점프를 한 번만 눌러도 2단 점프가 된다).
 * 키 입력과 땅에서 떨어진 이동이 같은 틱에 서버에 닿으면 첫 점프도 공중에서 누른 것처럼 보인다.
 * 그래서 땅을 떠나는 순간의 누름은 세지 않고, 발이 떨어진 뒤 {@link #DELAY}틱이 지나야 나간다. 그보다 일찍 다시 눌렀으면 그때까지 기다렸다 나간다.
 */
final class AirPress {
    static final int DELAY = 5;
    private int air;
    private boolean held, waiting, used;

    /** 한 틱. 지금 2단 점프가 나가야 하면 true (땅에 닿기 전 한 번). */
    boolean tick(boolean grounded, boolean jump) {
        boolean pressed = jump && !this.held;
        this.held = jump;
        if (grounded) {
            this.air = 0;
            this.waiting = this.used = false;
            return false;
        }
        this.air++;
        if (pressed && this.air > 1) this.waiting = true;   // 떠오른 첫 틱의 누름은 땅에서 뛴 그 점프다
        if (!this.waiting || this.used || this.air < DELAY) return false;
        this.waiting = false;
        this.used = true;
        return true;
    }

    int airTicks() {
        return this.air;
    }

    // ---- 개발용 (CI 서버 시험) ----
    /** G/g = 땅(누름/뗌), A/a = 공중(누름/뗌). 나간 틱 번호들. */
    private static String run(String s) {
        AirPress p = new AirPress();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (p.tick(Character.toLowerCase(c) == 'g', Character.isUpperCase(c))) out.append(i).append(' ');
        }
        return out.isEmpty() ? "none" : out.toString().trim();
    }

    static void selfTest() {
        System.out.println("SMOKE airpress same-tick " + run("ggAAAaaaaaaag") + " | input first " + run("ggGAAaaaaaaag") + " | held " + run("ggAAAAAAAAAAGAAAAAAAAG")
                + " | second press " + run("ggAAaaaaAAaaaag") + " | quick double " + run("ggAaAaaaaaaag") + " | third press " + run("ggAAaaaaAAaaAAaag") + " | off a ledge " + run("ggaaaaaaAaaag") + " | next jump too " + run("ggAaaaaaAaaagGAaaaaaAaag"));
    }
}
