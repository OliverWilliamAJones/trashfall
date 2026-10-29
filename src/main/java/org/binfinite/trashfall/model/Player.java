package org.binfinite.trashfall.model;

/** Statistics only; GameEngine owns the Player and exposes read-only values. */
public final class Player {
    public static final int MAX_HP = 3;
    private int hp = MAX_HP;
    private int score;
    private int combo;

    public void correctSort() {
        score = Math.addExact(score, 1);
        combo = Math.addExact(combo, 1);
    }
    public void wrongSort() { hp = Math.max(0, hp - 1); combo = 0; }
    public void resetForLevel(int startScore) {
        if (startScore < 0) throw new IllegalArgumentException("Score cannot be negative");
        score = startScore;
        hp = MAX_HP;
        combo = 0;
    }
    public int getHp() { return hp; }
    public int getScore() { return score; }
    public int getCombo() { return combo; }
}
