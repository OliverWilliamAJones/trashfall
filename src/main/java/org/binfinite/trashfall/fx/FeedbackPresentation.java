package org.binfinite.trashfall.fx;

import org.binfinite.trashfall.model.*;
import java.util.ArrayDeque;

/** Disposable visual state. Neither this clock nor the toast can change game rules. */
final class FeedbackPresentation {
    static final double TOAST_SECONDS = 1.1;
    static final double HIGHLIGHT_SECONDS = 1.0;
    private int attempt = -1;
    private long observedSequence;
    private SortResult observedSort;
    private SortResult highlighted;
    private double highlightRemaining;
    private RewardNotice current;
    private double elapsed;
    private final ArrayDeque<RewardNotice> pending = new ArrayDeque<>();

    void observe(int attemptId, GameState state, SortResult result, RewardNotice notice) {
        if (attempt != attemptId) { clear(); attempt = attemptId; }
        if (state != GameState.RUNNING && state != GameState.CHALLENGE && state != GameState.FEEDBACK && state != GameState.PAUSED) {
            clear(); return;
        }
        // The engine retains the same immutable result object until another landing.
        if (result != observedSort) {
            observedSort = result;
            highlighted = result != null && !result.correct() ? result : null;
            highlightRemaining = highlighted == null ? 0 : HIGHLIGHT_SECONDS;
        }
        if (notice != null && notice.sequence() > observedSequence) {
            observedSequence = notice.sequence();
            if (current == null) { current = notice; elapsed = 0; }
            else {
                // Keep at most two waiting visuals, favoring recent awards under rapid input.
                if (pending.size() == 2) pending.removeFirst();
                pending.addLast(notice);
            }
        }
    }
    void advance(double seconds, boolean running) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid visual time");
        if (!running) return;
        highlightRemaining = Math.max(0, highlightRemaining - seconds);
        if (highlightRemaining < 1e-9) highlighted = null;
        if (current != null) {
            elapsed += seconds;
            if (elapsed >= TOAST_SECONDS) {
                current = pending.pollFirst(); elapsed = 0; // Never fast-forward a queued acquisition.
            }
        }
    }
    void clear() {
        attempt = -1; observedSequence = 0; observedSort = null; highlighted = null;
        highlightRemaining = 0; current = null; elapsed = 0; pending.clear();
    }
    SortResult highlighted() { return highlighted; }
    RewardNotice current() { return current; }
    double elapsed() { return elapsed; }
    int queued() { return pending.size(); }
}
