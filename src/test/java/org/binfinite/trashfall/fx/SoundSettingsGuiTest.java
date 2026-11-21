package org.binfinite.trashfall.fx;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.binfinite.trashfall.audio.*;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="trashfall.soundSettingsGuiTests",matches="true")
class SoundSettingsGuiTest {
    @TempDir Path temp;
    private GameScreen screen;private GameEngine game;private Stage stage;private AudioPreferencesRepository repo;
    @Test void volumeMuteTestSoundAndResetCancellationUseOnlyInjectedPreferences()throws Exception {
        Platform.startup(()->{});
        try{
            fx(()->{
                var config=new LaunchConfig(true,temp.resolve("progress.properties"));repo=new AudioPreferencesRepository(config.preferencesFile());
                game=new GameEngine(config);screen=new GameScreen(game,new AssetManager(),AudioService.silent(),repo,AudioPreferences.defaults());
                var scene=new Scene(screen,900,700);scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());stage=new Stage();stage.setScene(scene);stage.show();screen.render();
                ((Button)screen.lookup("#settings-gear")).fire();screen.applyCss();screen.layout();
                ((Slider)screen.lookup("#audio-volume")).setValue(27);((CheckBox)screen.lookup("#audio-mute")).fire();((Button)screen.lookup("#audio-test")).fire();
            });
            var saved=new CountDownLatch(1);fx(()->{var wait=new PauseTransition(Duration.millis(450));wait.setOnFinished(e->saved.countDown());wait.play();});assertTrue(saved.await(5,TimeUnit.SECONDS));assertEquals(new AudioPreferences(.27,true),repo.load());
            fx(()->{
                click("Reset Progress");assertTrue(labelsContain("story history"));click("Cancel");assertFalse(game.getProfile().story().introOffered());
                click("Clear High Scores");click("Cancel");click("Close");((Button)screen.lookup("#settings-gear")).fire();screen.applyCss();screen.layout();
                assertEquals(27,((Slider)screen.lookup("#audio-volume")).getValue());assertTrue(((CheckBox)screen.lookup("#audio-mute")).isSelected());
                assertTrue(game.getProfile().completed().isEmpty());assertTrue(game.getProfile().story().encountered().isEmpty());
                var image=screen.snapshot(null,null);var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));try{Files.createDirectories(Path.of("target/story-captures"));javax.imageio.ImageIO.write(out,"png",Path.of("target/story-captures/audio-settings.png").toFile());}catch(Exception e){throw new AssertionError(e);}
            });
            assertFalse(Files.exists(temp.resolve("audio-preferences.properties")));assertEquals(new AudioPreferences(.27,true),repo.load());
        }finally{fx(()->stage.close());Platform.exit();}
    }
    private boolean labelsContain(String value){return screen.lookupAll(".label").stream().anyMatch(n->((Label)n).getText().contains(value));}
    private void click(String text){screen.lookupAll(".button").stream().filter(n->n instanceof Button b&&b.getText().equals(text)).map(n->(Button)n).findFirst().orElseThrow().fire();screen.render();screen.applyCss();screen.layout();}
    private void fx(Runnable r)throws Exception{var task=new FutureTask<Void>(r,null);Platform.runLater(task);task.get(15,TimeUnit.SECONDS);}
}
