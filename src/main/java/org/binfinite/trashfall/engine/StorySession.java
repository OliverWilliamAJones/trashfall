package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.StoryCatalog;
import java.util.*;
import java.util.function.Consumer;

/** Focus-aware presentation time, not engine physics. No sleeps, callbacks or toolkit dependencies. */
public final class StorySession {
    public record Snapshot(String scene,String pose,String text,String fullText,int line,int count,boolean defeat,double defeatFraction,boolean complete, StoryFinale.Snapshot finale) { }
    private final StoryCatalog.Scene scene;
    private final List<StoryCatalog.Line> lines;
    private final Consumer<String> encounter;
    private final Runnable done;
    private int line,visible;
    private double clock,credit,pause,lastPress=-1,defeatTime;
    private boolean defeat,complete;
    StorySession(StoryCatalog.Scene scene,List<StoryCatalog.Line> lines,Consumer<String> encounter,Runnable done){
        this.scene=scene;this.lines=List.copyOf(lines);this.encounter=encounter;this.done=done;encounter.accept(lines.getFirst().id());
    }
    public void update(double seconds){
        if(!Double.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("Invalid story time");
        if(complete)return;clock+=seconds;
        if(defeat){defeatTime+=seconds;if(defeatTime>=StoryFinale.DURATION-1e-10)finish();return;}
        var text=lines.get(line).text();credit+=seconds;
        while(visible<text.length()) {
            double wait=1.0/35+pause;if(credit<wait)break;credit-=wait;char c=text.charAt(visible++);
            pause=".!?".indexOf(c)>=0?.16:",:".indexOf(c)>=0?.07:0;
        }
        if(visible==text.length())credit=0;
    }
    public void next(){
        if(complete || defeat || clock-lastPress<.18)return;lastPress=clock;
        if(visible<lines.get(line).text().length()){visible=lines.get(line).text().length();credit=0;return;}
        if(line+1==lines.size()){endScene();return;}
        line++;visible=0;credit=0;pause=0;encounter.accept(lines.get(line).id());
    }
    public void previous(){
        if(complete || defeat || line==0 || clock-lastPress<.18)return;
        lastPress=clock;line--;visible=lines.get(line).text().length();credit=0;pause=0;
    }
    public void skip(){if(!complete && !defeat)endScene();}
    private void endScene(){if(scene.id().equals("ending")){defeat=true;defeatTime=0;}else finish();}
    private void finish(){if(complete)return;complete=true;done.run();}
    public Snapshot snapshot(){
        var current=lines.get(line);String pose=current.pose();
        // Only the welcoming face has a compatible blink. Four active seconds between blinks.
        if(pose.equals("story-welcome") && clock%4>=3.88)pose="story-blink";
        return new Snapshot(scene.id(),pose,current.text().substring(0,visible),current.text(),line+1,lines.size(),defeat,Math.min(1,defeatTime/StoryFinale.DURATION),complete,StoryFinale.at(defeatTime));
    }
}
