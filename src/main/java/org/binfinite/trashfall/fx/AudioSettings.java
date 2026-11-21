package org.binfinite.trashfall.fx;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.binfinite.trashfall.audio.*;
import java.util.function.Consumer;

/** Immediate sound response, but only one debounced atomic preference write. */
final class AudioSettings extends VBox {
    AudioSettings(AudioService audio,AudioPreferencesRepository repo,AudioPreferences initial,Consumer<AudioPreferences> changed){
        super(10);getStyleClass().add("settings-section");getChildren().add(MenuViews.text("Sound","card-heading"));
        var mute=new CheckBox("Mute sound effects");mute.setSelected(initial.muted());mute.setId("audio-mute");
        var volume=new Slider(0,100,initial.volume()*100);volume.setId("audio-volume");volume.setAccessibleText("Sound effects volume");volume.setBlockIncrement(5);volume.setShowTickLabels(false);volume.setShowTickMarks(false);
        var percent=MenuViews.text(Math.round(initial.volume()*100)+"%","paragraph");percent.setId("audio-percentage");
        var gap=new Region();HBox.setHgrow(gap,Priority.ALWAYS);var row=new HBox(MenuViews.text("Volume","paragraph"),gap,percent);row.setAlignment(Pos.CENTER_LEFT);
        var status=MenuViews.text(audio.status(),"muted");var debounce=new PauseTransition(Duration.millis(300));
        Runnable apply=()->{var prefs=new AudioPreferences(volume.getValue()/100,mute.isSelected());audio.configure(prefs);changed.accept(prefs);percent.setText(Math.round(volume.getValue())+"%");status.setText(mute.isSelected()?"Muted":"Volume "+Math.round(volume.getValue())+"%");debounce.playFromStart();};
        debounce.setOnFinished(e->{if(repo!=null)try{repo.save(new AudioPreferences(volume.getValue()/100,mute.isSelected()));}catch(java.io.IOException|SecurityException failure){status.setText("Sound works this session, but settings could not be saved.");}});
        volume.valueProperty().addListener(o->apply.run());mute.setOnAction(e->apply.run());
        var test=new Button("Test Sound");test.getStyleClass().add("secondary");test.setId("audio-test");test.setOnAction(e->{audio.play("ui-confirm");var feedback=new PauseTransition(Duration.millis(400));feedback.setOnFinished(event->status.setText(audio.status()));feedback.play();});
        getChildren().addAll(mute,row,volume,test,status);
    }
}
