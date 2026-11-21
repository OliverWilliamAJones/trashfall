package org.binfinite.trashfall.fx;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class CorruptionTest {
 @Test void authoredWholeFootprintsAndRemovalBandsAreValidated(){
  assertEquals(24,SlimeLayout.ids().size());
  for(String theme:List.of("hospital","school","mall","beach","city")){
   var pieces=SlimeLayout.world(theme);assertEquals(10,pieces.size());assertThrows(UnsupportedOperationException.class,pieces::clear);
   for(int band=0;band<4;band++){final int b=band;assertTrue(pieces.stream().anyMatch(p->p.band()==b));assertEquals(1,Corruption.visibility(band,band));assertEquals(.5,Corruption.visibility(band+.5,band));assertEquals(0,Corruption.visibility(band+1,band));}
   for(var p:pieces){var sprite=SlimeLayout.sprite(p.id());assertTrue(p.x()>=0&&p.y()>=0&&p.x()+sprite.width()*p.scale()<=1672&&p.y()+sprite.height()*p.scale()<=940);
    if(p.surface().equals("ground")){double floor=switch(theme){case "beach"->650;case "school"->680;case "hospital"->690;case "mall"->680;default->700;};assertTrue(p.y()+sprite.height()*p.scale()<=860,"World goo stays clear of the bottom perimeter zone");assertTrue(p.y()>=floor,"Whole ground footprint avoids water, benches and walls: "+p);}
   }
  }
 }
 @Test void edgeOwnershipSpacingAndCachesAreStable(){
  for(int[] size:new int[][]{{400,350},{832,609},{988,728},{1818,948}}){
   var edges=SlimeLayout.edges(size[0],size[1]);assertSame(edges,SlimeLayout.edges(size[0],size[1]));
   for(var p:edges){var s=SlimeLayout.sprite(p.id());assertFalse(p.id().startsWith("corner"));assertTrue(p.scale()>=1);
    if(p.surface().equals("side")){assertTrue(p.y()>SlimeLayout.topDepth(size[1])+12);assertTrue(s.width()*p.scale()<=size[0]*.06);assertTrue(p.y()+s.height()*p.scale()<size[1]-30);}
   }
  }
 }
 @Test void fractionalViewportSizesStillRootAtTheRealEdge(){
  var edges=SlimeLayout.edges(832.2,609.2);assertSame(edges,SlimeLayout.edges(832.8,609.8));
  for(var p:edges){var sprite=SlimeLayout.sprite(p.id());if(p.surface().equals("side") && p.mirror()){
   double rootEnd=p.x()+(sprite.width()-1)*p.scale();assertTrue(rootEnd>=832.8 && rootEnd<=833);
  }if(p.surface().equals("bottom")){double end=p.y()+(sprite.height()-1)*p.scale();assertTrue(end>=609.8 && end<=610);}}
 }
 @Test void masksUsePassedProgressOnlyAndNeverReroll(){
  for(int seed=0;seed<4;seed++)for(int y=0;y<20;y++)for(int x=0;x<20;x++){double rank=PixelReveal.rank(x,y,seed);assertTrue(rank>=0&&rank<1);assertEquals(rank,PixelReveal.rank(x,y,seed));}
  for(int stage=0;stage<=4;stage++)assertEquals(.44*(1-stage/4.0),Corruption.strength(stage));
  assertThrows(IllegalArgumentException.class,()->Corruption.strength(5));assertEquals(1,PixelReveal.remaining(0,0));assertEquals(0,PixelReveal.remaining(4,3));
 }
}
