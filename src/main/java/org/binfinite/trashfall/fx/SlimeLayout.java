package org.binfinite.trashfall.fx;
import java.util.*;
import java.io.*;

/** Authored source-space accents and separately owned viewport edges; no visibility or clock state. */
final class SlimeLayout {
    record Sprite(String id,int width,int height,int inkX,int inkY,int inkWidth,int inkHeight) { }
    record Piece(String id,double x,double y,double scale,int band,boolean mirror,String surface) { }
    private static final Map<String,Sprite> SPRITES=readSprites();
    private static final Map<String,List<Piece>> WORLD=readWorld();
    private record Size(int width,int height) { }
    private static final Map<Size,List<Piece>> EDGES=new LinkedHashMap<>(4,.75f,true);
    private static boolean warned;
    private SlimeLayout() { }
    static Properties properties(String file){
        var p=new Properties();try(var in=SlimeLayout.class.getResourceAsStream("/assets/slime/"+file)){
            if(in==null){warn();return p;}p.load(in);return p;
        }catch(IOException e){warn();return p;}
    }
    private static void warn(){if(!warned){warned=true;System.err.println("TrashFall slime configuration unavailable; decoration omitted.");}}
    private static Map<String,Sprite> readSprites(){
        var result=new HashMap<String,Sprite>();var p=properties("sprites.properties");
        for(String id:p.stringPropertyNames()){var v=Arrays.stream(p.getProperty(id).split(",")).mapToInt(Integer::parseInt).toArray();if(v.length!=6)throw new IllegalStateException("Invalid slime sprite metadata");result.put(id,new Sprite(id,v[0],v[1],v[2],v[3],v[4],v[5]));}return Map.copyOf(result);
    }
    private static Map<String,List<Piece>> readWorld(){
        if(SPRITES.isEmpty())return Map.of();
        var result=new HashMap<String,List<Piece>>();var data=properties("placements.properties");
        for(String theme:data.stringPropertyNames()){
            var pieces=new ArrayList<Piece>();for(String value:data.getProperty(theme).split(";")){
                var v=value.split(":");var piece=new Piece(v[0],Integer.parseInt(v[1]),Integer.parseInt(v[2]),Integer.parseInt(v[3]),Integer.parseInt(v[4]),Boolean.parseBoolean(v[5]),v[6]);
                var sprite=sprite(piece.id());if(piece.band()<0 || piece.band()>3 || piece.x()<0 || piece.y()<0 || piece.x()+sprite.width()*piece.scale()>1672 || piece.y()+sprite.height()*piece.scale()>940)throw new IllegalStateException("Unsafe slime placement "+piece);
                pieces.add(piece);
            }result.put(theme,List.copyOf(pieces));
        }return Map.copyOf(result);
    }
    static Sprite sprite(String id){var s=SPRITES.get(id);if(s==null)throw new IllegalArgumentException("Unknown slime sprite: "+id);return s;}
    static Set<String> ids(){return SPRITES.keySet();}
    static List<Piece> world(String theme){return WORLD.getOrDefault(theme,List.of());}
    static List<Piece> edges(double width,double height){
        if(SPRITES.isEmpty())return List.of();
        var key=new Size((int)Math.ceil(width),(int)Math.ceil(height));var cached=EDGES.get(key);if(cached!=null)return cached;
        width=key.width();height=key.height();
        var result=new ArrayList<Piece>();int scale=Math.max(1,Math.min(4,(int)(width/320)));
        int index=0;for(int x=-scale;x<width;){String id=new String[]{"rim-top-short","rim-top-long","rim-top-lumpy"}[index%3];result.add(new Piece(id,x,-scale,scale,index%4,false,"top"));x+=(sprite(id).width()-3)*scale;index++;}
        double depth=topDepth(height),gap=Math.max(14,scale*4);
        int sideScale=Math.max(1,Math.min((int)(height*.18/43),(int)(width*.05/16)));
        double sideHeight=43*sideScale,first=depth+gap,last=height-sideHeight-40;
        for(int side=0;side<2;side++)for(int j=0;j<3;j++){
            double y=Math.floor(first+j*Math.max(sideHeight+12,(last-first)/2));if(y+sideHeight>height-36)continue;
            result.add(new Piece("rim-left-thin",side==0?-sideScale:width-16*sideScale+sideScale,y,sideScale,(j+side)%4,side==1,"side"));
        }
        for(int j=0;j<3;j++)result.add(new Piece("rim-bottom-shallow",Math.floor((j+.5)*width/3-47*scale/2.0),height-10*scale+scale,scale,(j+2)%4,j%2==1,"bottom"));
        var value=List.copyOf(result);if(EDGES.size()>=2)EDGES.remove(EDGES.keySet().iterator().next());EDGES.put(key,value);return value;
    }
    static boolean worldFits(Piece p,double w,double h,double iw,double ih,double ox,double oy){
        var sprite=sprite(p.id());double x=ox+p.x()*iw/1672,y=oy+p.y()*ih/940;
        double pw=sprite.width()*p.scale()*iw/1672,ph=sprite.height()*p.scale()*ih/940;
        double side=w*.06+4,bottom=10*Math.max(1,Math.min(4,(int)(w/320)))+8;
        // Omit an entire cropped attachment, including its root, rather than leave a floating fragment
        // or stack authored world goo over the independent perimeter frame.
        return x>=side && x+pw<=w-side && y>=topDepth(h)+16 && y+ph<=h-bottom;
    }
    static double topDepth(double height){return Math.floor(height*.095);}
}
