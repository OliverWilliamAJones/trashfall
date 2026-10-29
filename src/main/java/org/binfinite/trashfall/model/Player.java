package org.binfinite.trashfall.model;

/** Statistics only; GameEngine owns the Player and exposes read-only values. */
public final class Player {
    public static final int MAX_HP = 3;
    private int hp = MAX_HP;
    private int score;
    private int combo;

    public void correctSort() {
        correctSort(1);
    }
    public void correctSort(int points) {
        if (points != 1 && points != 2) throw new IllegalArgumentException("Correct sorts award 1 or 2 points");
        score = Math.addExact(score, points);
        combo = Math.addExact(combo, 1);
    }
    public void wrongSort() { wrongSort(false); }
    public void wrongSort(boolean protectedByShield) {
        if (!protectedByShield) hp = Math.max(0, hp - 1);
        combo = 0;
    }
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
