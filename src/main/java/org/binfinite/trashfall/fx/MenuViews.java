package org.binfinite.trashfall.fx;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.ImageView;
import org.binfinite.trashfall.engine.GameEngine;
import org.binfinite.trashfall.model.*;
import java.util.function.Consumer;

/** Local menu state only. Every gameplay action still goes through the controller and engine. */
final class MenuViews {
    private final GameEngine game;
    private final AssetManager assets;
    private final Consumer<Runnable> actions;
    private final java.util.function.IntConsumer startLevel;
    private final Runnable startInfinite;
    MenuViews(GameEngine game,AssetManager assets,Consumer<Runnable> actions,java.util.function.IntConsumer startLevel,Runnable startInfinite){this.game=game;this.assets=assets;this.actions=actions;this.startLevel=startLevel;this.startInfinite=startInfinite;}
    private Button button(String text,Runnable action){Button b=new Button(text);b.getStyleClass().add("secondary");b.setOnAction(e->actions.accept(action));return b;}
    static Label text(String value,String style){Label l=new Label(value);l.setWrapText(true);l.getStyleClass().add(style);return l;}
    private static ScrollPane reading(Node body){ScrollPane s=new ScrollPane(body);s.setFitToWidth(true);s.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);return s;}
    private BorderPane page(String title,Node body,Node footer){
        BorderPane p=new BorderPane(body);p.getStyleClass().add("menu-page");p.setMaxWidth(1320);
        VBox heading=new VBox(4,text("TrashFall","brand-label"),text(title,"page-title"));
        p.setTop(heading);p.setBottom(footer);BorderPane.setMargin(body,new javafx.geometry.Insets(14,0,14,0));return p;
    }
    private static FlowPane bar(Node... nodes){FlowPane row=new FlowPane(10,8,nodes);row.setAlignment(Pos.CENTER_LEFT);row.getStyleClass().add("action-bar");return row;}
    private Node picture(String theme,double height){
        Pane pane=new Pane();pane.setMinWidth(0);pane.setPrefHeight(height);pane.setMinHeight(height);pane.setMaxHeight(height);
        Canvas c=new Canvas();pane.getChildren().add(c);
        Runnable paint=()->{double w=pane.getWidth();if(w<=0)return;c.setWidth(w);c.setHeight(height);var g=c.getGraphicsContext2D();g.setImageSmoothing(false);
            if(theme.equals("infinite")){String[] ids={"school","mall","beach","city"};for(int i=0;i<4;i++){g.save();g.beginPath();g.rect(i*w/4,0,w/4,height);g.clip();assets.image("/assets/backgrounds/"+ids[i]+".png").ifPresent(im->g.drawImage(im,0,(height-w*im.getHeight()/im.getWidth())/2,w,w*im.getHeight()/im.getWidth()));g.restore();}}
            else assets.image("/assets/backgrounds/"+theme+".png").ifPresent(im->{double scale=Math.max(w/im.getWidth(),height/im.getHeight());double iw=im.getWidth()*scale,ih=im.getHeight()*scale;g.clearRect(0,0,w,height);g.drawImage(im,(w-iw)/2,(height-ih)/2,iw,ih);});};
        pane.widthProperty().addListener(o->paint.run());return pane;
    }
    Node selection(){
        GridPane grid=new GridPane();grid.setHgap(14);grid.setVgap(14);
        java.util.List<Button> cards=new java.util.ArrayList<>();
        for(var level:game.getLevels()) {
            int n=level.number();boolean available=game.canSelectLevel(n);String state=game.getProfile().isCompleted(n)?"Completed":available?"Available":"Locked";
            String reason=available?"":"Complete Level "+(n-1)+" to unlock";
            cards.add(levelCard("Level "+n+" · "+level.setting(),state,best("level-"+n),reason,level.themeId(),available,()->startLevel.accept(n)));
        }
        boolean infinite=game.canStartInfinite();cards.add(levelCard("Infinite Mode",infinite?"Available":"Locked",best("infinite"),infinite?"":"Clear all five levels to unlock","infinite",infinite,startInfinite));
        Runnable reflow=()->{int columns=grid.getWidth()>=900?3:2;grid.getColumnConstraints().clear();for(int c=0;c<columns;c++){var constraint=new ColumnConstraints();constraint.setPercentWidth(100.0/columns);grid.getColumnConstraints().add(constraint);}for(int i=0;i<cards.size();i++){GridPane.setColumnIndex(cards.get(i),i%columns);GridPane.setRowIndex(cards.get(i),i/columns);}};
        for(Button card:cards)grid.getChildren().add(card);grid.widthProperty().addListener(o->reflow.run());reflow.run();
        VBox body=new VBox(12,text(game.getProfile().completed().size()+" / 5 cleared","eyebrow"),grid);
        if(game.isDeveloperMode()){
            ComboBox<Integer> level=new ComboBox<>();level.getItems().addAll(1,2,3,4,5);level.setValue(1);level.setAccessibleText("Cleanup preview level");
            VBox dev=new VBox(6,text("Developer Mode","eyebrow"),bar(level,button("Preview cleanup (no records)",()->game.previewCleanup(level.getValue()))));dev.getStyleClass().add("developer-section");body.getChildren().add(dev);
        }
        return page("Select Level",reading(body),bar(button("Back",game::returnToMenu)));
    }
    private Button levelCard(String title,String status,String best,String reason,String theme,boolean enabled,Runnable action){
        String accessible=title+"\n"+status+"\nBest: "+best+(reason.isEmpty()?"":"\n"+reason);
        Button card=button(accessible,action);card.getStyleClass().add("environment-card");card.getStyleClass().add(status.toLowerCase());card.setDisable(!enabled);card.setAccessibleText(accessible);card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);card.setMaxWidth(Double.MAX_VALUE);card.setMinWidth(0);card.setMinHeight(244);card.setPrefHeight(244);card.setMaxHeight(244);
        VBox info=new VBox(5,picture(theme,100),text(title.replace("Level ",""),"card-heading"),text(status+"   ·   Best: "+best,"card-status"),text(reason,"lock-reason"));info.setMouseTransparent(true);info.setMinWidth(0);info.setMaxHeight(Region.USE_PREF_SIZE);info.prefWidthProperty().bind(card.widthProperty().subtract(32));card.setGraphic(info);return card;
    }
    private String best(String board){return game.getBest(board).isPresent()?Integer.toString(game.getBest(board).getAsInt()):"—";}
    Node help(){
        TabPane tabs=new TabPane();tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);tabs.setId("help-tabs");
        VBox controls=new VBox(14,text("Keyboard controls","section-title"),bar(key("← / A"),key("→ / D")),text("Move one lane per fresh press.","paragraph"),bar(key("SPACE"),key("↓ / S")),text("Instant drop. Release keys between actions.","paragraph"),bar(key("ESC"),text("Pause / Resume","paragraph")),text("You can also use the on-screen controls. Switching windows pauses play. If a key was held while switching, release it before playing again.","paragraph"));
        Node controlsLayout=pair(controls,controlDemo());
        VBox sorting=new VBox(18,categoryCards(),
            text("Points, HP and retry","section-title"),
            text("Correct: +1 point (+2 with Double Points) and +1 toward the level target. Incorrect: -1 HP unless Shield absorbs it; combo resets either way. Every level starts with 3 HP. Retry restores the score from the start of that level.","paragraph"),
            text("Check real collection rules","section-title"),
            text("This game uses simplified categories. Actual disposal depends on material, condition, contamination and local or facility rules. Our recycling program accepts the named clean containers; your local program may differ.","paragraph"),
            text("Hazardous means special collection in this game. Batteries, electronics and infectious clinical waste need different real collection systems. Do not mix them in a real bin. Ordinary hospital packaging here comes from non-clinical areas.","paragraph"),
            text("Read the learning cards after each level, then choose Continue. Advancement is explicit.","paragraph"),
            text("Hospital safety","section-title"),text(org.binfinite.trashfall.engine.StandardLevels.hospitalSafetyNotice(),"paragraph"),
            text("Game collection policy","section-title"),text("Clean dry worksheets and uncoated paper bags fit our paper collection. Crayons, EPS foam and damaged footwear are excluded from ordinary game recycling; reuse or specialist services may exist. School/local acceptance still needs confirmation. Fishing line has no hook: use dedicated collection where available, otherwise secure short lengths in covered residual waste. Street masks are nonclinical; cigarette butts are fully extinguished and cold, never hot ash.","paragraph"));
        VBox powers=new VBox(14,text("Automatic combo rewards","section-title"),
            text("Build a streak by sorting correctly without a mistake. At each streak milestone, a random inactive power-up can activate automatically. No button is needed.","paragraph"));
        for(PowerUpType type:PowerUpType.values()) {
            VBox copy=new VBox(4,text(type==PowerUpType.SHIELD?"Shield":type.getLabel(),"card-heading"),text(switch(type){
                case SLOW_MOTION -> "Trash falls at half speed for 8 seconds of active play. Instant drop still works normally.";
                case SHIELD -> "Blocks the next 1-HP penalty. The mistake still resets your streak and appears in Review Mistakes.";
                case DOUBLE_POINTS -> "Earn 2 points per correct sort for 10 seconds of active play. Each correct sort still adds only 1 toward cleanup.";
            },"paragraph"));
            copy.setMinWidth(0);HBox.setHgrow(copy,Priority.ALWAYS);
            HBox row=new HBox(12,assets.icon(RewardToast.icon(type),""),copy);row.setAlignment(Pos.TOP_LEFT);row.getStyleClass().add("help-card");powers.getChildren().add(row);
        }
        powers.getChildren().add(text("Correct sorts needed for each reward","section-title"));
        GridPane milestones=new GridPane();milestones.setHgap(20);milestones.setVgap(8);milestones.setId("reward-milestones");
        int row=0;for(var level:game.getLevels()) milestones.addRow(row++,text("Level "+level.number(),"paragraph"),text(level.setting(),"paragraph"),text("Every "+level.powerUpComboInterval(),"paragraph"));
        milestones.addRow(row,text("Infinite","paragraph"),text("","paragraph"),text("Every "+InfiniteConfig.standard().rewardInterval(),"paragraph"));
        powers.getChildren().addAll(milestones,
            text("In School, rewards can trigger at streaks of 6, 12 and 18. A mistake resets your streak.","paragraph"),
            text("Overlap and skipped rewards","section-title"),
            text("Different effects can overlap. Already-active effects are not duplicated or refreshed. If all effects are active, no new reward is added. A level-clearing item does not create an extra reward.","paragraph"),
            text("Timers and fresh attempts","section-title"),
            text("Effects and reward timing freeze during pause, focus loss and mistake transitions. Effects reset when the attempt ends. Retry restores the score from the start of the level. Release each drop key between items.","paragraph"));
        VBox infinite=new VBox(14,text("An uninterrupted run","section-title"),text("Infinite unlocks after all five standard clears. It has no finish target: speed rises every 10 correct sorts, starting at 3.5 seconds per fall and capped at 1.6 seconds. Scenery cleans in cycles while play continues. Scene cleanup targets are 15, 25, 30, 40, then 50 for every later scene. Transition items still score but do not clean the next scene.","paragraph"),text("Game Over or an in-game exit records positive run scores; closing the window does not finalize a run. Play Again starts fresh. Standard-level Retry restores the level-start score. Standard levels retain learning cards and explicit Continue.","paragraph"));
        String[] names={"Controls","Sorting","Power-ups","Infinite"};VBox[] bodies={controls,sorting,powers,infinite};
        for(int i=0;i<names.length;i++){bodies[i].getStyleClass().add("reading-panel");tabs.getTabs().add(new Tab(names[i],reading(i==0?readingBody(controlsLayout):bodies[i])));}
        return page("How to Play",tabs,bar(button("Back to menu",game::returnToMenu)));
    }
    private static Node pair(Node left,Node right){
        GridPane grid=new GridPane();grid.setHgap(24);grid.setVgap(16);grid.getChildren().addAll(left,right);
        // The four full bin names need more width than the keyboard diagrams.
        Runnable layout=()->{boolean wide=grid.getWidth()>=850;grid.getColumnConstraints().clear();for(int i=0;i<(wide?2:1);i++){var col=new ColumnConstraints();col.setPercentWidth(wide?(i==0?40:60):100);grid.getColumnConstraints().add(col);}GridPane.setConstraints(left,0,0);GridPane.setConstraints(right,wide?1:0,wide?0:1);GridPane.setValignment(left,javafx.geometry.VPos.TOP);GridPane.setValignment(right,javafx.geometry.VPos.TOP);};
        grid.widthProperty().addListener(o->layout.run());layout.run();return grid;
    }
    private Label key(String key){return text(key,"key-cap");}
    private static VBox readingBody(Node content) {
        VBox body=new VBox(content);body.getStyleClass().add("reading-panel");return body;
    }
    private Node sprite(String path,double size) {
        StackPane slot=new StackPane();slot.setMinSize(0,size);slot.setPrefHeight(size);slot.setMaxHeight(size);
        assets.sprite(path,size,size).ifPresent(slot.getChildren()::add);return slot;
    }
    private Node categoryCards() {
        GridPane grid=new GridPane();grid.setId("sorting-cards");grid.setHgap(12);grid.setVgap(12);
        String[] ids={"banana-peel","plastic-bottle","snack-wrapper","battery"};
        String[] colors={"green","blue","gray","amber"};
        var catalog=new org.binfinite.trashfall.engine.TrashCatalog();
        for(int i=0;i<4;i++) {
            var item=catalog.create(ids[i],0,6);
            VBox card=new VBox(8,sprite("/assets/bins/"+colors[i]+".png",90),text(WasteType.values()[i].getLabel(),"card-heading"),
                text(item.getSortingExplanation(),"paragraph"),sprite("/assets/trash/"+ids[i]+".png",64),text(item.getName(),"example-caption"));
            card.setMinWidth(0);card.setMaxHeight(Region.USE_PREF_SIZE);card.setAlignment(Pos.TOP_CENTER);GridPane.setValignment(card,javafx.geometry.VPos.TOP);card.getStyleClass().add("help-card");grid.getChildren().add(card);
        }
        Runnable reflow=()->{int columns=grid.getWidth()>=1050?4:2;grid.getColumnConstraints().clear();for(int i=0;i<columns;i++){var col=new ColumnConstraints();col.setPercentWidth(100.0/columns);col.setFillWidth(true);grid.getColumnConstraints().add(col);}for(int i=0;i<4;i++)GridPane.setConstraints(grid.getChildren().get(i),i%columns,i/columns);};
        grid.widthProperty().addListener(o->reflow.run());reflow.run();return grid;
    }
    private Node controlDemo() {
        GridPane lanes=new GridPane();lanes.setId("controls-demo");lanes.getStyleClass().add("help-card");lanes.setHgap(4);lanes.setVgap(10);
        for(int i=0;i<4;i++){var col=new ColumnConstraints();col.setPercentWidth(25);lanes.getColumnConstraints().add(col);}
        Node bottle=sprite("/assets/trash/plastic-bottle.png",80);bottle.setAccessibleText("Clean empty PET drink bottle above Recyclable");lanes.add(bottle,1,0);
        String[] colors={"green","blue","gray","amber"};
        for(int i=0;i<4;i++) {
            VBox bin=new VBox(4,sprite("/assets/bins/"+colors[i]+".png",72),text(WasteType.values()[i].getLabel(),"bin-example-name"));
            bin.setAlignment(Pos.TOP_CENTER);bin.setMinWidth(0);lanes.add(bin,i,1);
        }
        VBox demo=new VBox(12,text("Choose the matching bin","section-title"),lanes,text("Clean empty bottle → Recyclable. Read each item's condition before choosing.","paragraph"));
        demo.setMinWidth(0);demo.setMaxHeight(Region.USE_PREF_SIZE);return demo;
    }
    Node scores(){
        ComboBox<String> mode=new ComboBox<>();mode.getItems().addAll("Levels","Campaign","Infinite");mode.setValue("Levels");mode.setAccessibleText("Scoreboard type");mode.setId("score-mode");
        ComboBox<String> level=new ComboBox<>();game.getLevels().forEach(l->level.getItems().add("Level "+l.number()+" · "+l.setting()));level.getSelectionModel().selectFirst();level.setAccessibleText("Scoreboard level");level.setId("score-level");
        VBox table=new VBox(10);table.setId("score-table");
        Runnable refresh=()->{
            boolean levels=mode.getValue().equals("Levels");level.setVisible(levels);level.setManaged(levels);
            String id=levels?"level-"+(level.getSelectionModel().getSelectedIndex()+1):mode.getValue().equals("Campaign")?"campaign":"infinite";
            table.getChildren().setAll(text(levels?level.getValue():mode.getValue(),"section-title"),text("Best: "+best(id),"score-best"));
            table.getChildren().add(text(id.equals("campaign")?"Continuous campaign totals from Level 1":id.equals("infinite")?"Runs ended by Game Over or in-game exit":"Successful level-attempt scores","muted"));
            var entries=game.getHighScores().stream().filter(e->e.board().equals(id)).toList();
            GridPane rows=new GridPane();rows.getStyleClass().add("score-rows");rows.setHgap(16);rows.setVgap(12);for(double percent:new double[]{20,30,50}){var column=new ColumnConstraints();column.setPercentWidth(percent);rows.getColumnConstraints().add(column);}rows.setMaxWidth(Double.MAX_VALUE);
            rows.addRow(0,text("RANK","eyebrow"),text("SCORE","eyebrow"),text("DATE","eyebrow"));
            int rank=1;for(var entry:entries){
                String full=java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(entry.recordedAt().atZone(java.time.ZoneId.systemDefault()))+" ["+java.time.ZoneId.systemDefault().getId()+"]";
                Label date=text(java.time.format.DateTimeFormatter.ofPattern("dd MMM uuuu").withZone(java.time.ZoneId.systemDefault()).format(entry.recordedAt()),"score-date");date.setTooltip(new Tooltip(full));date.setAccessibleText(full);
                rows.addRow(rank,text(Integer.toString(rank),"score-number"),text(Integer.toString(entry.score()),"score-number"),date);rank++;
            }
            table.getChildren().add(entries.isEmpty()?text("No completed scores yet.","paragraph"):rows);
        };
        mode.setOnAction(e->refresh.run());level.setOnAction(e->refresh.run());refresh.run();
        VBox body=new VBox(18,bar(mode,level),table,text(game.isDeveloperMode()?"Developer scores only · Saved locally · Earlier timestamps win ties":"Saved on this computer · Earlier timestamps win ties","muted"));body.getStyleClass().add("reading-panel");
        return page("High Scores",reading(body),bar(button("Back",game::returnToMenu)));
    }
    Node learning(){
        var level=game.getLevel();VBox facts=new VBox(12);int n=1;for(var fact:level.facts()){
            VBox card=new VBox(6,text((n++)+" · "+fact.topic(),"card-heading"),text(fact.message(),"paragraph"));card.getStyleClass().add("learning-card");facts.getChildren().add(card);
        }
        VBox preview=new VBox(10,picture(level.themeId(),210),text("Cleanup complete","eyebrow"));preview.setMinWidth(0);
        GridPane body=new GridPane();body.setHgap(18);body.setVgap(16);body.getChildren().addAll(facts,preview);facts.setMinWidth(0);
        Runnable reflow=()->{boolean wide=body.getWidth()>=950;body.getColumnConstraints().clear();ColumnConstraints a=new ColumnConstraints();a.setPercentWidth(wide?62:100);body.getColumnConstraints().add(a);if(wide){ColumnConstraints b=new ColumnConstraints();b.setPercentWidth(38);body.getColumnConstraints().add(b);}GridPane.setConstraints(facts,0,0);GridPane.setConstraints(preview,wide?1:0,wide?0:1);};body.widthProperty().addListener(o->reflow.run());reflow.run();
        FlowPane buttons=bar(button("Return to menu",game::returnToMenu));if(!game.getMistakes().isEmpty())buttons.getChildren().add(button("Review Mistakes",game::reviewMistakes));buttons.getChildren().add(button("View Cleanup",game::viewCleanup));Button next=button(level.number()==5?"Continue to final results":"Continue to next level",game::continueLevel);next.getStyleClass().add("continue-action");buttons.getChildren().add(next);
        VBox center=new VBox(12,text("LEVEL "+level.number()+" / 5 · Score "+game.getScore()+" · Correct "+game.getProgress()+" / "+level.target(),"eyebrow"),body);
        return page(level.setting()+" cleared!",reading(center),buttons);
    }
}
