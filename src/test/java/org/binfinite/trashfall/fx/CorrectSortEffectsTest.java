package org.binfinite.trashfall.fx;
import org.binfinite.trashfall.model.*;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class CorrectSortEffectsTest {
    private SortResult result(boolean correct,boolean shield){return new SortResult(correct,WasteType.RECYCLABLE,correct?WasteType.RECYCLABLE:WasteType.RESIDUAL,"Actual lesson",correct?1:0,shield);}
    @Test void identityDeduplicationKeepsFieldIdenticalSuccesses(){
        var clock=new CorrectSortEffects.Clock();var first=result(true,false);clock.observe(1,GameState.RUNNING,first);
        for(int i=0;i<100;i++)clock.observe(1,GameState.RUNNING,first);assertEquals(1,clock.bursts().size());
        var second=result(true,false);assertEquals(first,second);assertNotSame(first,second);clock.observe(1,GameState.RUNNING,second);assertEquals(2,clock.bursts().size());
        assertThrows(UnsupportedOperationException.class,()->clock.bursts().clear());
    }
    @Test void wrongSortsIncludingShieldNeverEmit(){
        var clock=new CorrectSortEffects.Clock();clock.observe(1,GameState.FEEDBACK,result(false,false));clock.observe(1,GameState.FEEDBACK,result(false,true));assertTrue(clock.bursts().isEmpty());
        clock.observe(1,GameState.RUNNING,result(true,false));clock.observe(1,GameState.FEEDBACK,result(false,true));assertEquals(1,clock.bursts().size());
    }
    @Test void rapidSuccessBudgetDropsOldestAndAlwaysAcceptsLatest(){
        var clock=new CorrectSortEffects.Clock();
        for(int i=0;i<13;i++){var type=WasteType.values()[i%4];clock.observe(1,GameState.RUNNING,new SortResult(true,type,type,"Correct lesson",2,false));assertTrue(clock.bursts().size()<=4);}
        assertEquals(List.of(WasteType.RECYCLABLE,WasteType.RESIDUAL,WasteType.HAZARDOUS,WasteType.BIODEGRADABLE),clock.bursts().stream().map(CorrectSortEffects.Burst::category).toList());
    }
    @Test void pauseAndChallengeTailTimingPulseAndExpiry(){
        var clock=new CorrectSortEffects.Clock();clock.observe(1,GameState.RUNNING,result(true,false));clock.advance(.08,true);assertEquals(1,clock.pulse(WasteType.RECYCLABLE),1e-10);
        var frozen=clock.bursts();clock.advance(100,false);assertEquals(frozen,clock.bursts());clock.observe(1,GameState.CHALLENGE,result(false,false));clock.advance(.08,true);assertEquals(0,clock.pulse(WasteType.RECYCLABLE));clock.advance(.32,true);assertTrue(clock.bursts().isEmpty());
        assertThrows(IllegalArgumentException.class,()->clock.advance(Double.NaN,true));
    }
    @Test void terminalTailNewAttemptAndNavigationNeverResurrectOldResult(){
        var clock=new CorrectSortEffects.Clock();var last=result(true,false);clock.observe(1,GameState.LEVEL_COMPLETE,last);assertEquals(1,clock.bursts().size());
        clock.observe(1,GameState.CLEANUP_REVIEW,last);assertTrue(clock.bursts().isEmpty());clock.observe(1,GameState.LEVEL_COMPLETE,last);assertTrue(clock.bursts().isEmpty());
        clock.observe(2,GameState.RUNNING,null);clock.observe(2,GameState.RUNNING,result(true,false));assertEquals(1,clock.bursts().size());clock.observe(2,GameState.READY,null);assertTrue(clock.bursts().isEmpty());
    }
    @Test void approvedSpritesHaveExactHashesDimensionsBinaryAlphaAndLogicalPixels() throws Exception {
        String manifest=Files.readString(Path.of("docs/audits/confetti-assets.json"));
        for(String id:CorrectSortEffects.IDS){
            byte[] bytes;try(var in=getClass().getResourceAsStream("/assets/effects/correct-sort/"+id+".png")){assertNotNull(in,id);bytes=in.readAllBytes();}
            var entry=Pattern.compile("\\\"id\\\": \\\""+id+"\\\".*?\\\"sha256\\\": \\\"([a-f0-9]+)\\\"",Pattern.DOTALL).matcher(manifest);assertTrue(entry.find(),id);
            assertEquals(entry.group(1),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
            var im=ImageIO.read(new java.io.ByteArrayInputStream(bytes));assertEquals(32,im.getWidth());assertEquals(32,im.getHeight());
            for(int y=0;y<32;y+=2)for(int x=0;x<32;x+=2){int argb=im.getRGB(x,y),alpha=argb>>>24;assertTrue(alpha==0||alpha==255);for(int dy=0;dy<2;dy++)for(int dx=0;dx<2;dx++)assertEquals(argb,im.getRGB(x+dx,y+dy));}
        }
    }
}

