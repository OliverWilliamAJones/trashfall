package org.binfinite.trashfall.audio;

import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.*;
import java.util.*;

/** Typed snapshot observer. Rendering, labels and item-ID changes are never event IDs. */
public final class SoundEvents {
    private final AudioService audio;
    private int attempt=-1,cleanup,clears,unlocks,best;
    private long token;
    private int column;
    private boolean transformed;
    private SortResult result;
    private long reward;
    private Set<PowerUpType> effects=Set.of();
    private ChallengeSnapshot.Animation animation;
    private final EnumMap<ChallengeType,Integer> remaining=new EnumMap<>(ChallengeType.class);
    private GameState state;
    private String board;
    public SoundEvents(AudioService audio){this.audio=audio;}
    public void observe(GameEngine game){
        var nextState=game.getState();var item=game.getActiveItem().orElse(null);var challenge=game.getChallengeSnapshot().orElse(null);var nextAnimation=challenge==null?null:challenge.animation().orElse(null);
        if(attempt!=game.getAttemptId()){
            audio.stopAll();attempt=game.getAttemptId();result=null;reward=0;effects=Set.of();animation=null;remaining.clear();token=game.getItemToken();column=item==null?-1:item.column();transformed=false;
            cleanup=game.getCleanupStage();clears=game.getInfiniteSnapshot().map(InfiniteSnapshot::backgroundsCleared).orElse(0);unlocks=game.getProfile().completed().size();best=game.getBest(game.getScoreboardId()).orElse(0);board=game.getScoreboardId();
        }
        if(nextState==GameState.PAUSED){if(state!=GameState.PAUSED)audio.stopAll();state=nextState;return;}
        String cue=null;int priority=0;
        if(state!=null && state!=nextState && Set.of(GameState.READY,GameState.LEVEL_SELECTION,GameState.HELP,GameState.HIGH_SCORES,GameState.REVIEW_MISTAKES,GameState.CLEANUP_REVIEW,GameState.CLEANUP_PREVIEW,GameState.CAMPAIGN_COMPLETE).contains(nextState)){
            audio.stopAll();cue=nextState==GameState.READY || nextState==GameState.LEVEL_SELECTION?"ui-back":"ui-confirm";
        }
        if(item!=null && token==game.getItemToken()){
            if(item.column()!=column){cue="lane-move";priority=1;}
            if(item.transformed() && !transformed){cue="mutation-transform";priority=30;}
        }
        boolean newAnimation=nextAnimation!=null && (animation==null || animation.type()!=nextAnimation.type() || animation.restoring()!=nextAnimation.restoring() || nextAnimation.fraction()<animation.fraction());
        if(newAnimation && nextAnimation.type()==ChallengeType.SHUFFLE){cue=nextAnimation.restoring()?"shuffle-end":"shuffle-cast";priority=20;}
        if(nextAnimation!=null && nextAnimation.type()==ChallengeType.MUTATION){
            if(nextAnimation.restoring() && newAnimation){cue="mutation-end";priority=20;}
            else if(!nextAnimation.restoring() && nextAnimation.fraction()>=.47 && (newAnimation || animation.fraction()<.47)){cue="mutation-cast";priority=20;}
        }
        if(animation!=null && animation.type()==ChallengeType.SHUFFLE && !animation.restoring() && (nextAnimation==null || newAnimation)){cue="shuffle-lock";priority=25;}
        if(challenge!=null)for(var type:ChallengeType.values()){
            int left=challenge.remaining().getOrDefault(type,0),old=remaining.getOrDefault(type,0);
            if(left==3 && old>3 && priority<55){cue="challenge-warning";priority=55;}remaining.put(type,left);
        }
        var nextEffects=game.getActiveEffects().stream().map(ActiveEffect::type).collect(java.util.stream.Collectors.toSet());
        for(var type:effects)if(!nextEffects.contains(type) && nextState==GameState.RUNNING && priority<5){cue=type==PowerUpType.SLOW_MOTION?"slow-off":"powerup-off";priority=5;}
        var nextResult=game.getLastResult().orElse(null);
        if(nextResult!=null && nextResult!=result && priority<40){cue=nextResult.correct()?"sort-correct":nextResult.damagePrevented()?"shield-block":"sort-mistake";priority=40;}
        if(priority<45 && nextResult!=null && nextResult!=result && nextResult.correct() && game.getCombo()>0 && game.getCombo()%game.getRewardInterval()==0){cue="combo-milestone";priority=45;}
        var notice=game.getRewardNotice().orElse(null);
        if(notice!=null && notice.sequence()>reward){if(priority<50){cue=switch(notice.type()){case SLOW_MOTION->"slow-on";case SHIELD->"shield-on";case DOUBLE_POINTS->"double-on";};priority=50;}reward=notice.sequence();}
        int nextClears=game.getInfiniteSnapshot().map(InfiniteSnapshot::backgroundsCleared).orElse(0),nextCleanup=game.getCleanupStage();
        if(nextCleanup>cleanup && priority<45){cue="cleanup-step";priority=45;}
        if(nextClears>clears){cue="scene-clear";priority=60;}
        if(nextState==GameState.LEVEL_COMPLETE && state!=nextState){cue="level-clear";priority=70;}
        if(game.getProfile().completed().size()>unlocks){cue="level-unlock";priority=75;}
        int nextBest=game.getBest(game.getScoreboardId()).orElse(0);if(game.getScoreboardId().equals(board) && nextBest>best){cue="new-best";priority=80;}
        if(nextState==GameState.GAME_OVER && state!=nextState){cue="game-over";priority=90;}
        if(nextState==GameState.READY && state!=null && state!=nextState){audio.stopAll();cue="ui-back";}
        if(cue!=null)audio.play(cue);
        token=game.getItemToken();column=item==null?-1:item.column();transformed=item!=null&&item.transformed();result=nextResult;effects=Set.copyOf(nextEffects);animation=nextAnimation;state=nextState;cleanup=nextCleanup;clears=nextClears;unlocks=game.getProfile().completed().size();best=nextBest;board=game.getScoreboardId();
    }
}
