package org.binfinite.trashfall.audio;
/** Desktop presentation dependency; the engine never calls it. */
public interface AudioService extends AutoCloseable {
    void play(String cue);
    void stopAll();
    void configure(AudioPreferences preferences);
    default String status(){return "Sound unavailable";}
    void close();
    static AudioService silent(){return new AudioService(){public void play(String cue){}public void stopAll(){}public void configure(AudioPreferences p){}public void close(){}};}
}
