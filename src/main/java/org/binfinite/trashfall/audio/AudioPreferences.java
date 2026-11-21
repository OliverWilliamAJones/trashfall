package org.binfinite.trashfall.audio;
public record AudioPreferences(double volume,boolean muted) {
    public AudioPreferences {if(!Double.isFinite(volume)||volume<0||volume>1)throw new IllegalArgumentException("Invalid sound volume");}
    public static AudioPreferences defaults(){return new AudioPreferences(.45,false);}
}
