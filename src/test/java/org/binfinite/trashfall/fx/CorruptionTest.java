package org.binfinite.trashfall.fx;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CorruptionTest {
    @Test void eightWholeGroundFootprintsUseTwoPatchesPerExistingRemovalBand(){
        for(String theme:List.of("hospital","school","mall","beach","city")){
            var patches=Corruption.patches(theme);assertEquals(8,patches.size());
            for(int band=0;band<4;band++){final int b=band;assertEquals(2,patches.stream().filter(p->p.band()==b).count());assertEquals(1,Corruption.visibility(band,band));assertEquals(.5,Corruption.visibility(band+.5,band));assertEquals(0,Corruption.visibility(band+1,band));assertEquals(0,Corruption.visibility(4,band));}
            for(var patch:patches)for(double x:List.of(patch.x()-48.0/1672,patch.x()+48.0/1672))for(double y:List.of(patch.y()-24.0/940,patch.y()+24.0/940)){
                // Conservative source-image floor regions verified against the approved scenes.
                double ground=switch(theme){case "school"->.70;case "mall"->.70;case "beach"->.79;case "city"->.77;default->x>.37&&x<.50?.65:.73;};
                assertTrue(y>=ground && x>0 && x<1 && y<1,"Whole patch is on floor: "+theme+" "+patch);
                if(theme.equals("beach"))assertTrue(x<.94,"Clear of palm/vegetation edge");
            }
            assertThrows(UnsupportedOperationException.class,()->patches.clear());
        }
    }
}
