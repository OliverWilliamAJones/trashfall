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
    private final org.binfinite.trashfall.audio.AudioService audio;
    private final AssetManager assets;
    private final Consumer<Runnable> actions;
    private final java.util.function.IntConsumer startLevel;
    private final Runnable startInfinite;
    private final Runnable continueLevel;
    private final Consumer<ChallengeType> explainChallenge;
    MenuViews(GameEngine game,AssetManager assets,Consumer<Runnable> actions,java.util.function.IntConsumer startLevel,Runnable startInfinite,Consumer<ChallengeType> explainChallenge,Runnable continueLevel,org.binfinite.trashfall.audio.AudioService audio){this.audio=audio;this.continueLevel=continueLevel;this.explainChallenge=explainChallenge;this.game=game;this.assets=assets;this.actions=actions;this.startLevel=startLevel;this.startInfinite=startInfinite;}
    private Button button(String text,Runnable action){Button b=new Button(text);b.getStyleClass().add("secondary");b.setOnAction(e->actions.accept(action));if(text.startsWith("Back"))BackNavigation.mark(b);return b;}
    static Label text(String value,String style){Label l=new Label(value);l.setWrapText(true);l.getStyleClass().add(style);return l;}
    /** The shared notice remains console-readable; bullet layout belongs only to the view. */
    static VBox hospitalSafetyGuide(){
        VBox points=new VBox(10);
        org.binfinite.trashfall.engine.StandardLevels.hospitalSafetyNotice().lines().forEach(line->{
            Label body=text(line,"paragraph");body.setMinWidth(0);HBox.setHgrow(body,Priority.ALWAYS);
            HBox row=new HBox(10,text("•","paragraph"),body);row.setAlignment(Pos.TOP_LEFT);points.getChildren().add(row);
        });
        return points;
    }
    private static VBox rules(String... lines){
        return TeachingViews.bullets(lines);
    }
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
        java.util.List<Node> cards=new java.util.ArrayList<>();
        for(var level:game.getLevels()) {
            int n=level.number();boolean available=game.canSelectLevel(n);String state=game.getProfile().isCompleted(n)?"Completed":available?"Available":"Locked";
            String reason=available?"":"Complete Level "+(n-1)+" to unlock";
            Button main=levelCard("Level "+n+" · "+level.setting(),state,best("level-"+n),reason,level.themeId(),available,()->startLevel.accept(n));
            if(available && (n==3 || n==4)) {
                var type=n==3?ChallengeType.MUTATION:ChallengeType.SHUFFLE;
                Button info=button("",()->explainChallenge.accept(type));info.setGraphic(assets.icon("mechanic-alert",type.label()));info.setAccessibleText("About "+type.label());info.setTooltip(new Tooltip("About "+type.label()));info.setId(n==3?"about-mutation":"about-shuffle");
                info.setStyle("-fx-padding: 4;");StackPane card=new StackPane(main,info);StackPane.setAlignment(info,Pos.BOTTOM_RIGHT);StackPane.setMargin(info,new javafx.geometry.Insets(8));cards.add(card);
            } else cards.add(main);
        }
        boolean infinite=game.canStartInfinite();cards.add(levelCard("Infinite Mode",infinite?"Available":"Locked",best("infinite"),infinite?"":"Clear all five levels to unlock","infinite",infinite,startInfinite));
        Runnable reflow=()->{int columns=grid.getWidth()>=900?3:2;grid.getColumnConstraints().clear();for(int c=0;c<columns;c++){var constraint=new ColumnConstraints();constraint.setPercentWidth(100.0/columns);grid.getColumnConstraints().add(constraint);}for(int i=0;i<cards.size();i++){GridPane.setColumnIndex(cards.get(i),i%columns);GridPane.setRowIndex(cards.get(i),i/columns);}};
        for(Node card:cards)grid.getChildren().add(card);grid.widthProperty().addListener(o->reflow.run());reflow.run();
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
            text("Points & hearts","section-title"),
            rules("Correct sort: +1 score and +1 progress.",
                "Double Points: +2 score, still +1 progress.",
                "A mistake costs 1 heart unless Shield blocks it. Every mistake resets your combo.",
                "Start each level with 3 hearts. Retry restores the level-start score.",
                "After a clear, read the learning cards and choose Continue."),
            text("Real-world sorting","section-title"),text(ItemLessons.COLLECTION_NOTE,"paragraph"),
            text("Find each object's material and condition in Item Guide. Special-handling waste needs separate collection routes.","paragraph"),
            text("Hospital safety","section-title"),hospitalSafetyGuide());
        VBox powers=new VBox(14,text("Power-ups","section-title"));
        for(PowerUpType type:PowerUpType.values()) {
            String summary=switch(type){
                case SLOW_MOTION -> "Falling slows to half speed for 8 seconds of play. Instant drop still works.";
                case SHIELD -> "Blocks one lost heart. It stays until used. A mistake still resets your combo and appears in Review Mistakes.";
                case DOUBLE_POINTS -> "Correct sorts earn 2 points for 10 seconds of play. Each still adds just 1 progress.";
            };
            VBox copy=new VBox(6,text(type.getLabel(),"card-heading"),text(summary,"paragraph"));
            copy.setMinWidth(0);HBox.setHgrow(copy,Priority.ALWAYS);
            HBox row=new HBox(12,assets.icon(RewardToast.icon(type),""),copy);row.setAlignment(Pos.TOP_LEFT);row.getStyleClass().add("help-card");powers.getChildren().add(row);
        }
        powers.getChildren().addAll(text("Earn one by keeping a correct streak","section-title"),
            text("Each milestone picks a random effect that isn't already active.","paragraph"));
        GridPane milestones=new GridPane();milestones.setHgap(20);milestones.setVgap(8);milestones.setId("reward-milestones");
        var nameColumn=new ColumnConstraints();nameColumn.setPercentWidth(65);var countColumn=new ColumnConstraints();countColumn.setPercentWidth(35);milestones.getColumnConstraints().addAll(nameColumn,countColumn);
        int row=0;for(var level:game.getLevels()) milestones.addRow(row++,text(level.setting(),"paragraph"),text("Every "+level.powerUpComboInterval()+" correct","paragraph"));
        milestones.addRow(row,text("Infinite","paragraph"),text("Every "+InfiniteConfig.standard().rewardInterval()+" correct","paragraph"));
        powers.getChildren().addAll(milestones,rules(
            "Different effects can overlap. A reward never duplicates an active effect or refreshes its duration.",
            "All effects active? That reward is skipped. A level-clearing item gives no extra reward.",
            "Effect timers freeze during pause, window focus loss, mistakes and challenge setup.",
            "A new attempt starts without effects."));
        var balance=InfiniteConfig.standard();
        VBox infinite=new VBox(14,text("Unlock","section-title"),text("Clear all five standard levels to unlock Infinite.","paragraph"),
            text("Keep playing","section-title"),rules("There is no finish target. Keep sorting until you lose your hearts or choose to end the run.",
                "Clean each background while playing. Targets are 15, 25, 30, 40, then 50 for every later scene.",
                "Items arriving during the clean hold or scenery change still score, but never clean the next scene."),
            text("Speed","section-title"),text("Starts at "+balance.startingFallSeconds()+" seconds per fall. Each cleaned background shortens falls by "+balance.secondsPerStep()+" seconds, down to "+balance.minimumFallSeconds()+". The next item uses the new speed.","paragraph"),
            text("The background's theme does not change speed. Score bonuses don't speed up cleanup.","paragraph"),
            text("Challenges","section-title"),rules("Both challenges can appear and overlap. Watch their counters and the bins' labels.",
                "Mutation can change your item into any of the 38 items, even one from another setting."),
            text("Saving your score","section-title"),rules("Game Over or an in-game exit saves a positive run score. Closing the window does not finish a score.",
                "Play Again starts a fresh run. Infinite scores have their own board."));
        VBox challenges=new VBox(14,text("Watch, then choose your bin","section-title"),text("The Scrap Showman casts fictional arcade challenges. Real waste does not change material by magic.","muted"));
        for(var type:ChallengeType.values()) {
            var card=new VBox(10,text(TeachingViews.challengeTitle(type),"card-heading"),TeachingViews.challenge(type,assets));
            card.getStyleClass().add("help-card");challenges.getChildren().add(card);
        }
        challenges.getChildren().addAll(text("Watch the counter","section-title"),rules(
            "Mall: Mutation lasts 5 correct sorts. Beach: Shuffle lasts 6. City: each lasts 7.",
            "Infinite: each lasts 7 to 10 correct sorts as you clean more backgrounds.",
            "The last 3 counts give a gentle warning. Mistakes don't reduce the counter.",
            "City and Infinite can have both challenges at once. Sort the changed item using the bins' current labels.",
            "Pause and switching windows freeze setup and restoration."));
        String[] names={"Controls","Sorting","Power-ups","Item Guide","Challenges","Infinite"};VBox[] bodies={controls,sorting,powers,new ItemGuideView(assets),challenges,infinite};
        for(int i=0;i<names.length;i++){bodies[i].getStyleClass().add("reading-panel");var pane=reading(i==0?readingBody(controlsLayout):bodies[i]);
            var tab=new Tab(names[i],pane);tab.selectedProperty().addListener((o,old,selected)->{if(selected){pane.setVvalue(0);if(tabs.getScene()!=null)audio.play("ui-tab");}});tabs.getTabs().add(tab);}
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
                text(new String[]{
                    "Plant and food scraps that can break down in a suitable compost system.",
                    "Materials our collection can recover, such as clean paper and empty accepted bottles or cans.",
                    "Items our ordinary recycling and compost collections do not accept.",
                    "Items that need separate handling, such as sharps, medicines or battery-powered waste."
                }[i],"paragraph"),sprite("/assets/trash/"+ids[i]+".png",64),text(item.getName(),"example-caption"));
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
        FlowPane buttons=bar(button("Return to menu",game::returnToMenu));if(!game.getMistakes().isEmpty())buttons.getChildren().add(button("Review Mistakes",game::reviewMistakes));buttons.getChildren().add(button("View Cleanup",game::viewCleanup));Button next=button(level.number()==5?"Continue to final results":"Continue to next level",continueLevel);next.getStyleClass().add("continue-action");buttons.getChildren().add(next);
        VBox center=new VBox(12,text("LEVEL "+level.number()+" / 5 · Score "+game.getScore()+" · Correct "+game.getProgress()+" / "+level.target(),"eyebrow"),body);
        return page(level.setting()+" cleared!",reading(center),buttons);
    }
}
