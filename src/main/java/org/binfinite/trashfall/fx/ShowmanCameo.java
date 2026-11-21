package org.binfinite.trashfall.fx;
import javafx.geometry.Rectangle2D;
import org.binfinite.trashfall.model.ChallengeType;

/** Full-cell coordinates use a common mutation union (flipped x=36..149/160), never per-frame trimming. */
final class ShowmanCameo {
    private ShowmanCameo() { }
    static Rectangle2D placement(Rectangle2D board,double width,double height,ChallengeType type,double lineY){
        double size,x,y;
        if(type==ChallengeType.MUTATION){
            size=Math.floor(Math.min(352,Math.min(height*.8,(board.getMinX()-8)*160/113))/8)*8;
            size=Math.max(8,size);x=Math.floor(board.getMinX()-8-size*149/160);
            y=Math.max(Math.ceil(2-size*11/160),Math.min(height-size,Math.floor(board.getMinY()+lineY-size*.42)));
        }else{
            size=Math.floor(Math.min(384,Math.min(board.getWidth()*.8,board.getHeight()*.76))/8)*8;
            x=Math.floor(board.getMinX()+(board.getWidth()-size)/2);
            y=Math.floor(board.getMinY()+Math.max(0,Math.min(board.getHeight()-size,board.getHeight()*.43-size/2)));
        }
        return new Rectangle2D(x,y,size,size);
    }
}
