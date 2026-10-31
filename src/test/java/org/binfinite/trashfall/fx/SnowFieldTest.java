package org.binfinite.trashfall.fx;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SnowFieldTest {
    @Test void boundedStratifiedFieldImmediatelyPopulatesEveryBand() {
        var field=new SnowField();
        for(double width:new double[]{542,660,850}) {
            field.position(width,300,0);int columns=field.count()/4;
            assertTrue(field.count()>=20 && field.count()<=24);
            for(int i=0;i<field.count();i++) {
                assertEquals(i/columns,field.y(i)/75,"Every initial quarter is populated");
                assertEquals(i%columns,(int)(field.x(i)/(width/columns)),"Jitter stays inside its horizontal stratum");
            }
        }
    }
    @Test void speedsAndSizesMatchTheApprovedTargetsWithoutSynchronizedRows() {
        var field=new SnowField();field.position(660,400,0);int dots=0;
        var speeds=new java.util.HashSet<Double>();var firstYs=new java.util.HashSet<Integer>();
        for(int i=0;i<field.count();i++) {
            assertTrue(field.speed(i)>=40 && field.speed(i)<=55);speeds.add(field.speed(i));firstYs.add(field.y(i));
            if(field.size(i)==3)dots++;else assertTrue(field.size(i)>=6 && field.size(i)<=9);
        }
        assertTrue(dots>=18);assertTrue(speeds.size()>5);assertTrue(firstYs.size()>18);
        int before=field.y(0);field.position(660,400,.1);
        assertEquals(field.speed(0)*.1,field.y(0)-before,1,"Visual time is running seconds");
    }
    @Test void recycledParticlesRemainBoundedAndDeterministicWithoutConsumingGameRandomness() {
        var field=new SnowField();var same=new SnowField();
        for(double seconds:new double[]{0,4,10,100,10000}) {
            field.position(542,180,seconds);same.position(542,180,seconds);
            for(int i=0;i<field.count();i++) {
                assertEquals(same.x(i),field.x(i));assertEquals(same.y(i),field.y(i));
                assertTrue(field.x(i)>=0 && field.x(i)+field.size(i)<=542);
                assertTrue(field.y(i)>=-field.size(i) && field.y(i)<180);
            }
        }
    }
    @Test void identicalTimeFreezesAndResizeDoesNotRestartTheField() {
        var field=new SnowField();field.position(660,300,2);int x=field.x(4),y=field.y(4);
        field.position(660,300,2);assertEquals(x,field.x(4));assertEquals(y,field.y(4));
        field.position(850,500,2);int resized=field.y(4);
        field.position(850,500,0);assertNotEquals(resized,field.y(4),"Resize retains the supplied active-time phase");
    }
}
