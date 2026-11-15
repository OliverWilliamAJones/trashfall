package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.Trash;
import org.binfinite.trashfall.model.items.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/** Each request constructs a fresh item, never a reused falling object. */
public final class TrashCatalog {
    private final Map<String, BiFunction<Integer, Double, Trash>> factories = new LinkedHashMap<>();
    public TrashCatalog() {
        factories.put("banana-peel", BananaPeel::new);
        factories.put("food-scrap", FoodScrap::new);
        factories.put("dry-leaf", DryLeaf::new);
        factories.put("coffee-grounds", CoffeeGrounds::new);
        factories.put("plastic-bottle", PlasticBottle::new);
        factories.put("aluminum-can", AluminumCan::new);
        factories.put("newspaper", Newspaper::new);
        factories.put("cardboard-box", CardboardBox::new);
        factories.put("snack-wrapper", SnackWrapper::new);
        factories.put("ceramic-cup", CeramicCup::new);
        factories.put("battery", Battery::new);
        factories.put("discarded-electronics", DiscardedElectronics::new);
        factories.put("contaminated-dressing", ContaminatedDressing::new);
        factories.put("used-syringe", UsedSyringe::new);
        factories.put("contaminated-glove", ContaminatedGlove::new);
        factories.put("worksheet", Worksheet::new);
        factories.put("broken-crayons", BrokenCrayons::new);
        factories.put("paper-bag", PaperBag::new);
        factories.put("foam-box", FoamBox::new);
        factories.put("fishing-line", FishingLine::new);
        factories.put("broken-flip-flop", BrokenFlipFlop::new);
        factories.put("street-mask", StreetMask::new);
        factories.put("cold-cigarette-butt", ColdCigaretteButt::new);
        factories.put("contaminated-iv-bag", ContaminatedIvBag::new);
        factories.put("expired-medicine", ExpiredMedicine::new);
        factories.put("medicine-carton", MedicineCarton::new);
        factories.put("paper-notebook", PaperNotebook::new);
        factories.put("broken-plastic-ruler", BrokenPlasticRuler::new);
        factories.put("pencil-shavings", PencilShavings::new);
        factories.put("thermal-receipt", ThermalReceipt::new);
        factories.put("shoebox", Shoebox::new);
        factories.put("broken-plastic-hanger", BrokenPlasticHanger::new);
        factories.put("broken-sand-spade", BrokenSandSpade::new);
        factories.put("sunscreen-bottle", SunscreenBottle::new);
        factories.put("coconut-husk", CoconutHusk::new);
        factories.put("paper-flyer", PaperFlyer::new);
        factories.put("broken-umbrella", BrokenUmbrella::new);
        factories.put("discarded-vape", DiscardedVape::new);
    }
    public Set<String> ids() { return Set.copyOf(factories.keySet()); }
    public Trash create(String id, int column, double fallSeconds) {
        var factory = factories.get(id);
        if (factory == null) throw new IllegalArgumentException("Unknown item: " + id);
        return factory.apply(column, fallSeconds);
    }
}
