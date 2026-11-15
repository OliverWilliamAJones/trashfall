package org.binfinite.trashfall.fx;

import javafx.scene.layout.*;
import org.binfinite.trashfall.engine.*;
import org.binfinite.trashfall.model.*;
import java.util.*;

/** Educational display grouping; membership chips always come from actual level data. */
final class ItemGuideView extends VBox {
    static final Set<String> GENERAL=Set.of("banana-peel","food-scrap","dry-leaf","coffee-grounds","plastic-bottle","aluminum-can","newspaper","cardboard-box","snack-wrapper","ceramic-cup","battery","discarded-electronics");
    ItemGuideView(AssetManager assets) {
        super(14);getChildren().add(MenuViews.text(ItemLessons.COLLECTION_NOTE,"muted"));getChildren().add(MenuViews.text("Infinite Mutation can introduce any catalog item, regardless of the current background.","paragraph"));var catalog=new TrashCatalog();var levels=StandardLevels.all();
        for(String section:List.of("General","Hospital","School","Shopping Mall","Beach","City Streets")) {
            getChildren().add(MenuViews.text(section,"section-title"));
            GridPane cards=new GridPane();cards.setHgap(12);cards.setVgap(12);var entries=new ArrayList<VBox>();
            for(var category:WasteType.values())for(String id:catalog.ids().stream().sorted().toList()) {
                var item=catalog.create(id,0,6);var locations=levels.stream().filter(l->l.itemIds().contains(id)).toList();
                String group=GENERAL.contains(id)?"General":locations.getFirst().setting();
                if(!group.equals(section) || item.getCorrectBinType()!=category)continue;
                var art=new StackPane();art.setMinHeight(80);assets.sprite("/assets/trash/"+id+".png",80,80).ifPresent(art.getChildren()::add);
                String appears=locations.isEmpty()?"Generic Infinite transition pool":"Appears in: "+String.join(", ",locations.stream().map(LevelConfig::setting).toList());
                var card=new VBox(8,art,MenuViews.text(AssetManager.displayName(id,item.getName()),"card-heading"),MenuViews.text(category.getLabel(),"eyebrow"),MenuViews.text(ItemLessons.forId(id).why(),"paragraph"),MenuViews.text(appears,"muted"));
                ItemLessons.forId(id).hazardSafetyTip().ifPresent(tip->{var safety=new VBox(4,MenuViews.text("Handle safely","eyebrow"),MenuViews.text(tip,"paragraph"));safety.getStyleClass().add("safety-strip");card.getChildren().add(safety);});
                card.setId("guide-"+id);card.setMinWidth(0);card.getStyleClass().add("help-card");entries.add(card);cards.getChildren().add(card);
            }
            Runnable layout=()->{int columns=cards.getWidth()>=1120?3:cards.getWidth()>=720?2:1;cards.getColumnConstraints().clear();for(int c=0;c<columns;c++){var col=new ColumnConstraints();col.setPercentWidth(100.0/columns);cards.getColumnConstraints().add(col);}for(int n=0;n<entries.size();n++)GridPane.setConstraints(entries.get(n),n%columns,n/columns);};
            cards.widthProperty().addListener(o->layout.run());layout.run();getChildren().add(cards);
        }
    }
}
