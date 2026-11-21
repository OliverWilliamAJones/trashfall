package org.binfinite.trashfall.engine;

/** Presentation-only active time. No random source, awards or toolkit dependencies. */
public final class StoryFinale {
    public static final double DURATION=4.60;
    // Authored WAV wind-up is 0.32s; its burst lands with the visible burst at 2.53s.
    public static final double SOUND_AT=2.21;
    public enum Phase { WIPE, ENLARGE, DEFEAT, EMPTY }
    public record Snapshot(Phase phase,double elapsed,double fraction,String frame) { }
    private static final String[] FRAMES={"shock","sag","compress","silhouette","burst","fragments","sparse","last","empty"};
    private static final int[] MILLIS={420,440,320,100,360,420,420,320,200};
    private StoryFinale() { }
    public static Snapshot at(double seconds){
        if(!Double.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("Invalid finale time");
        if(seconds<.75)return new Snapshot(Phase.WIPE,seconds,seconds/.75,"defeat-shock");
        if(seconds<1.25)return new Snapshot(Phase.ENLARGE,seconds,(seconds-.75)/.5,"defeat-shock");
        if(seconds>=4.25)return new Snapshot(Phase.EMPTY,seconds,Math.min(1,(seconds-4.25)/.35),"defeat-empty");
        double ms=(seconds-1.25)*1000,end=0;String frame="defeat-empty";
        for(int i=0;i<MILLIS.length;i++){end+=MILLIS[i];if(ms<end-1e-7){frame="defeat-"+FRAMES[i];break;}}
        return new Snapshot(Phase.DEFEAT,seconds,(seconds-1.25)/3,frame);
    }
}
