package org.binfinite.trashfall.audio;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import javax.sound.sampled.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class AudioTest {
    @TempDir Path temp;
    static class Fake implements AudioService {
        final List<String> cues=new ArrayList<>();boolean muted;int stops;
        public void play(String cue){if(!muted)cues.add(cue);}public void stopAll(){stops++;}public void configure(AudioPreferences p){muted=p.muted();if(muted)stopAll();}public void close(){stopAll();}
    }
    @Test void everyApprovedPcmDecodesWithoutMixerAndMissingResourceIsSafe()throws Exception {
        var gains=StoryCatalog.resource("audio.properties");assertEquals(36,gains.size());
        for(String id:gains.stringPropertyNames()){
            var pcm=DesktopAudioService.decode(id,Double.parseDouble(gains.getProperty(id)));assertTrue(pcm.bytes().length>100);assertEquals(44100,pcm.format().getSampleRate());assertEquals(1,pcm.format().getChannels());assertTrue(pcm.gain()>0&&pcm.gain()<=1);
        }assertThrows(java.io.IOException.class,()->DesktopAudioService.decode("missing",.5));
        var attempted=new CountDownLatch(1);try(var service=new DesktopAudioService(format->{attempted.countDown();throw new LineUnavailableException("test device absent");})){
            service.loaded().get(5,TimeUnit.SECONDS);assertEquals(36,service.decodedCount());service.play("ui-confirm");assertTrue(attempted.await(5,TimeUnit.SECONDS));service.stopAll();service.configure(new AudioPreferences(.5,true));service.play("monster-enter");
        }
    }
    @Test void isolatedPreferencesSurviveProgressAndScoreResets()throws Exception {
        var config=new LaunchConfig(true,temp.resolve("progress.properties"));var normal=new LaunchConfig(false,temp.resolve("progress.properties"));assertNotEquals(config.preferencesFile(),normal.preferencesFile());
        var repo=new AudioPreferencesRepository(config.preferencesFile());assertEquals(AudioPreferences.defaults(),repo.load());var value=new AudioPreferences(.27,true);repo.save(value);
        var game=new GameEngine(config);game.resetProgress();game.clearHighScores();assertEquals(value,repo.load());assertFalse(Files.exists(normal.preferencesFile()));
        Files.writeString(config.preferencesFile(),"version=99\nvolume=2\nmuted=no\n");assertThrows(java.io.IOException.class,repo::load);assertThrows(IllegalArgumentException.class,()->new AudioPreferences(Double.NaN,false));
    }
    @Test void typedEventsDeduplicatePrioritizeShieldMutePauseAndRetry(){
        var level=new LevelConfig(1,"Hospital","hospital",10,6,1,List.of("battery"),StandardLevels.all().getFirst().facts());
        var game=new GameEngine(List.of(level),new TrashCatalog(),new Random(1),new Random(){public int nextInt(int n){return Math.min(1,n-1);}});
        var fake=new Fake();var events=new SoundEvents(fake);events.observe(game);game.startCampaign();events.observe(game);
        while(game.getActiveItem().orElseThrow().column()<3)game.moveRight();events.observe(game);assertEquals(List.of("lane-move"),fake.cues);
        game.hardDrop();events.observe(game);assertEquals("shield-on",fake.cues.getLast());int count=fake.cues.size();events.observe(game);assertEquals(count,fake.cues.size());
        while(game.getActiveItem().orElseThrow().column()>0)game.moveLeft();game.hardDrop();events.observe(game);assertEquals("shield-block",fake.cues.getLast());assertFalse(fake.cues.contains("sort-mistake"));
        game.pause();events.observe(game);int stopped=fake.stops;events.observe(game);assertEquals(stopped,fake.stops);game.update(100);game.resume();events.observe(game);assertEquals("shield-block",fake.cues.getLast());
        fake.configure(new AudioPreferences(.5,true));game.update(.5);while(game.getActiveItem().orElseThrow().column()>0)game.moveLeft();game.hardDrop();events.observe(game);assertEquals(count+1,fake.cues.size());
    }
}
