package org.binfinite.trashfall.model;

import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Exact authored dialogue translated from the approved pack. Shared by live play and Recap. */
public final class StoryCatalog {
    public record Line(String id,String pose,String text) { }
    public record Scene(String id,String title,String location,List<Line> lines) {
        public Scene { lines=List.copyOf(lines); }
    }
    private static final List<Scene> SCENES=load();
    private StoryCatalog() { }
    public static List<Scene> all(){return SCENES;}
    public static Scene scene(String id){return SCENES.stream().filter(s->s.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown story scene"));}
    public static Set<String> lineIds(){return SCENES.stream().flatMap(s->s.lines().stream()).map(Line::id).collect(java.util.stream.Collectors.toUnmodifiableSet());}
    public static String levelScene(int level){if(level<1 || level>5)throw new IllegalArgumentException("Invalid level");return SCENES.get(level).id();}
    public static Properties resource(String name){
        var p=new Properties();try(var input=StoryCatalog.class.getResourceAsStream("/assets/showman/"+name)){
            if(input==null)throw new IllegalStateException("Missing Showman data: "+name);
            p.load(new InputStreamReader(input,StandardCharsets.UTF_8));return p;
        }catch(IOException e){throw new IllegalStateException(e);}
    }
    private static List<Scene> load(){
        var p=resource("story.properties");var scenes=new ArrayList<Scene>();var ids=new HashSet<String>();
        for(String id:p.getProperty("scenes").split(",")) {
            var lines=new ArrayList<Line>();for(String line:p.getProperty(id+".lines").split(",")){
                if(!ids.add(line))throw new IllegalStateException("Duplicate story line");
                lines.add(new Line(line,Objects.requireNonNull(p.getProperty(line+".pose")),Objects.requireNonNull(p.getProperty(line+".text"))));
            }
            scenes.add(new Scene(id,p.getProperty(id+".title"),p.getProperty(id+".location"),lines));
        }return List.copyOf(scenes);
    }
}
