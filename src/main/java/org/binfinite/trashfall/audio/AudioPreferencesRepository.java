package org.binfinite.trashfall.audio;
import java.nio.file.*;
import java.io.*;
import java.util.Properties;
/** Preferences are independent of progress and score resets. */
public final class AudioPreferencesRepository {
    private final Path file;
    public AudioPreferencesRepository(Path file){this.file=file.toAbsolutePath();}
    public AudioPreferences load()throws IOException {
        if(Files.notExists(file))return AudioPreferences.defaults();var p=new Properties();
        try(var r=Files.newBufferedReader(file)){
            p.load(r);if(p.size()!=3 || !"1".equals(p.getProperty("version")) || !("true".equals(p.getProperty("muted"))||"false".equals(p.getProperty("muted"))))throw new IllegalArgumentException("Invalid preferences");
            return new AudioPreferences(Double.parseDouble(p.getProperty("volume")),Boolean.parseBoolean(p.getProperty("muted")));
        }catch(IllegalArgumentException e){throw new IOException("Invalid audio preferences",e);}
    }
    public void save(AudioPreferences prefs)throws IOException {
        Files.createDirectories(file.getParent());var temp=Files.createTempFile(file.getParent(),"audio-",".tmp");
        try{
            var p=new Properties();p.setProperty("version","1");p.setProperty("volume",Double.toString(prefs.volume()));p.setProperty("muted",Boolean.toString(prefs.muted()));
            try(var w=Files.newBufferedWriter(temp)){p.store(w,"TrashFall audio preferences");}
            try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
}
