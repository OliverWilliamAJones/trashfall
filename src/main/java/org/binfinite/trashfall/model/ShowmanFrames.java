package org.binfinite.trashfall.model;
import java.util.*;

/** Pure deterministic frame selection; engine animation fractions remain authoritative. */
public final class ShowmanFrames {
    private static final Properties DATA=StoryCatalog.resource("frames.properties");
    private ShowmanFrames() { }
    public static String path(String id){String p=DATA.getProperty(id);if(p==null)throw new IllegalArgumentException("Unknown pose");return "/assets/showman/"+p;}
    public static String frame(String action,double fraction){
        if(!Double.isFinite(fraction))throw new IllegalArgumentException("Invalid fraction");
        var names=DATA.getProperty(action+".frames").split(",");var weights=DATA.getProperty(action+".weights").split(",");
        double end=0;for(int i=0;i<names.length;i++){end+=Double.parseDouble(weights[i]);if(fraction<end-1e-10)return names[i];}return names[names.length-1];
    }
    public static String challenge(ChallengeType type,boolean restoring,double fraction){
        String action=type==ChallengeType.MUTATION?"mutation":"shuffle";
        return restoring ? action+(fraction<.6?"-settle":"-ready") : frame(action,fraction);
    }
}
