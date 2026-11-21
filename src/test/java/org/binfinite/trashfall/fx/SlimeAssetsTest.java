package org.binfinite.trashfall.fx;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class SlimeAssetsTest {
 @Test void approvedExportsHaveExactInkBoundsBinaryAlphaAndFiveColorPalette()throws Exception{
  Set<Integer> palette=Set.of(0x124c3a,0x268a3d,0x62c92b,0xaaed32,0xd5f56a);
  for(String id:SlimeLayout.ids()){
   var url=getClass().getResource("/assets/slime/sprites/"+id+".png");assertNotNull(url,id);var im=ImageIO.read(url);var meta=SlimeLayout.sprite(id);assertEquals(meta.width(),im.getWidth());assertEquals(meta.height(),im.getHeight());
   int left=im.getWidth(),top=im.getHeight(),right=-1,bottom=-1;
   for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++){int color=im.getRGB(x,y),a=color>>>24;assertTrue(a==0||a==255);if(a==255){assertTrue(palette.contains(color&0xffffff));left=Math.min(left,x);top=Math.min(top,y);right=Math.max(right,x);bottom=Math.max(bottom,y);}}
   assertEquals(meta.inkX(),left);assertEquals(meta.inkY(),top);assertEquals(meta.inkWidth(),right-left+1);assertEquals(meta.inkHeight(),bottom-top+1);
  }
 }
 @Test void edgeArtworkAndMatchingRailsHaveNoDetachedSettledFragments()throws Exception{
  for(String id:List.of("rim-top-short","rim-top-long","rim-top-lumpy","rim-left-thin","rim-bottom-shallow")){
   var im=ImageIO.read(getClass().getResource("/assets/slime/sprites/"+id+".png"));int w=im.getWidth(),h=im.getHeight();boolean[][] ink=new boolean[h][w],seen=new boolean[h][w];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)ink[y][x]=(im.getRGB(x,y)>>>24)!=0;
   if(id.startsWith("rim-top"))for(int y=1;y<3;y++)for(int x=1;x<w-1;x++)ink[y][x]=true;
   else if(id.startsWith("rim-left"))for(int y=1;y<h-1;y++)for(int x=1;x<3;x++)ink[y][x]=true;
   else for(int y=h-3;y<h-1;y++)for(int x=1;x<w-1;x++)ink[y][x]=true;
   var queue=new ArrayDeque<int[]>();int sy=id.startsWith("rim-bottom")?h-2:1;queue.add(new int[]{1,sy});seen[sy][1]=true;
   while(!queue.isEmpty()){var cell=queue.removeFirst();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int x=cell[0]+dx,y=cell[1]+dy;if(x>=0&&y>=0&&x<w&&y<h&&ink[y][x]&&!seen[y][x]){seen[y][x]=true;queue.add(new int[]{x,y});}}}
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(ink[y][x])assertTrue(seen[y][x],"Detached edge fragment in "+id);
  }
 }

}
