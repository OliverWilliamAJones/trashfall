package org.binfinite.trashfall.audio;

import javax.sound.sampled.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.binfinite.trashfall.model.StoryCatalog;

/** Cached PCM, four persistent output voices, no device/decoding work on the FX thread.
 * SourceDataLine avoids closing/reopening Clips for differently sized cues. */
public final class DesktopAudioService implements AudioService {
    record Pcm(AudioFormat format,byte[] bytes,double gain) { }
    private final Map<String,Pcm> sounds=new ConcurrentHashMap<>();
    private final Set<SourceDataLine> lines=ConcurrentHashMap.newKeySet();
    private final ThreadLocal<SourceDataLine> voice=new ThreadLocal<>();
    private final AtomicLong epoch=new AtomicLong();
    private final AtomicBoolean warned=new AtomicBoolean();
    private final ExecutorService loader=Executors.newSingleThreadExecutor(r->{var t=new Thread(r,"trashfall-pcm-loader");t.setDaemon(true);return t;});
    private final ThreadPoolExecutor output=new ThreadPoolExecutor(4,4,0,TimeUnit.SECONDS,new ArrayBlockingQueue<>(4),r->{var t=new Thread(r,"trashfall-audio-voice");t.setDaemon(true);return t;},new ThreadPoolExecutor.DiscardPolicy());
    private volatile AudioPreferences prefs=AudioPreferences.defaults();
    private volatile boolean ready,closed;
    private volatile String diagnostic="Loading sound";
    private final CompletableFuture<Void> loaded;
    public interface LineProvider {SourceDataLine open(AudioFormat format)throws LineUnavailableException;}
    private final LineProvider devices;
    public DesktopAudioService(){this(AudioSystem::getSourceDataLine);}
    public DesktopAudioService(LineProvider devices){
        this.devices=devices;
        loaded=CompletableFuture.runAsync(()->{
            try{
                var gains=StoryCatalog.resource("audio.properties");for(String id:gains.stringPropertyNames())sounds.put(id,decode(id,Double.parseDouble(gains.getProperty(id))));
                ready=true;diagnostic="Sound ready";
            }catch(Exception e){fail(e);}
        },loader);
    }
    static Pcm decode(String id,double gain)throws Exception {
        var resource=DesktopAudioService.class.getResource("/assets/showman/audio/"+id+".wav");if(resource==null)throw new java.io.IOException("Missing cue "+id);
        try(var stream=AudioSystem.getAudioInputStream(resource)){
            var f=stream.getFormat();if(f.getChannels()!=1 || f.getSampleSizeInBits()!=16 || f.getSampleRate()!=44100 || f.isBigEndian() || !f.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED))throw new java.io.IOException("Unsupported approved PCM");
            return new Pcm(f,stream.readAllBytes(),Math.clamp(gain,0,1));
        }
    }
    private void fail(Exception e){diagnostic="No audio device; play continues silently";if(warned.compareAndSet(false,true))System.err.println("TrashFall sound disabled: "+e.getClass().getSimpleName());}
    @Override public void play(String id){
        var p=prefs;var pcm=sounds.get(id);if(!ready || closed || p.muted() || p.volume()==0 || pcm==null || warned.get())return;
        long generation=epoch.get(),requested=System.nanoTime();
        output.execute(()->{
            if(generation!=epoch.get() || System.nanoTime()-requested>150_000_000L || closed)return;
            try{
                var line=voice.get();if(line==null){line=devices.open(pcm.format());line.open(pcm.format(),4096);lines.add(line);voice.set(line);diagnostic="Sound output available";}
                line.flush();line.start();byte[] data=pcm.bytes().clone();double gain=pcm.gain()*p.volume();
                for(int i=0;i<data.length;i+=2){int sample=(short)((data[i]&255)|(data[i+1]<<8));int scaled=(int)(sample*gain);data[i]=(byte)scaled;data[i+1]=(byte)(scaled>>8);}
                for(int pos=0;pos<data.length && generation==epoch.get() && !closed;){int length=Math.min(1024,data.length-pos);line.write(data,pos,length);pos+=length;}
                if(generation==epoch.get() && !closed)line.drain();line.stop();line.flush();
            }catch(Exception e){fail(e);}
        });
    }
    @Override public void stopAll(){epoch.incrementAndGet();output.getQueue().clear();for(var line:lines){line.stop();line.flush();}}
    @Override public void configure(AudioPreferences value){prefs=Objects.requireNonNull(value);if(value.muted() || value.volume()==0)stopAll();}
    @Override public String status(){return prefs.muted()?"Muted":diagnostic;}
    public CompletableFuture<Void> loaded(){return loaded;}
    public int decodedCount(){return sounds.size();}
    @Override public void close(){closed=true;stopAll();output.shutdownNow();loader.shutdownNow();for(var line:lines)line.close();lines.clear();}
}
