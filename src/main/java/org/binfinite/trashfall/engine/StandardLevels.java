package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.LearningFact;
import org.binfinite.trashfall.model.LevelConfig;
import java.util.List;

/** Playtesting values live here, not in five nearly identical level subclasses. */
public final class StandardLevels {
    private StandardLevels() { }
    /** Shared pre-play guidance for graphical and console entry, also before Infinite can reach Hospital. */
    public static String hospitalSafetyNotice() {
        return "In-game Hazardous means special handling.\nNeedles need puncture-resistant sharps containers—not open bins.\nFound a needle? Leave it and alert trained staff.\nThis glove is clinically contaminated. Ordinary gloves and clean packaging follow different rules.";
    }
    public static List<LevelConfig> all() {
        return List.of(
            new LevelConfig(1, "Hospital", "hospital", 15, 6.0, 5,
                List.of("contaminated-iv-bag", "expired-medicine", "medicine-carton", "used-syringe", "food-scrap", "plastic-bottle", "contaminated-glove", "snack-wrapper", "contaminated-dressing"),
                List.of(
                    new LearningFact("Separate clinical waste", "Blood-contaminated dressings need the hospital's infectious-waste procedure."),
                    new LearningFact("Clean is different", "Clean packaging from nonclinical areas follows different rules from contaminated clinical waste."),
                    new LearningFact("Follow the facility", "Hospitals separate infectious waste, sharps and other hazards. Our Hazardous bin groups these for learning."),
                    new LearningFact("Sharps stay separate", "Needles need puncture-resistant sharps containers. Leave found sharps and alert trained staff."))),
            new LevelConfig(2, "School", "school", 25, 5.0, 6,
                List.of("paper-notebook", "broken-plastic-ruler", "pencil-shavings", "banana-peel", "dry-leaf", "worksheet", "plastic-bottle", "snack-wrapper", "battery", "broken-crayons"),
                List.of(
                    new LearningFact("Lunch scraps", "Separate fruit and vegetable scraps from packaging for suitable composting."),
                    new LearningFact("Paper stays clean", "Keep paper clean and dry. Follow your school's collection rules."),
                    new LearningFact("Battery drop-off", "Rechargeable lithium-ion batteries need dedicated collection, not classroom bins."),
                    new LearningFact("Paper, not wax", "Our recycling accepts clean, dry, unlaminated worksheets. Reuse crayons or check specialist services."))),
            new LevelConfig(3, "Shopping Mall", "mall", 30, 4.0, 8,
                List.of("thermal-receipt", "shoebox", "broken-plastic-hanger", "coffee-grounds", "food-scrap", "aluminum-can", "paper-bag", "snack-wrapper", "foam-box", "discarded-electronics"),
                List.of(
                    new LearningFact("Empty before recycling", "Empty drink cans so leftovers do not contaminate other materials."),
                    new LearningFact("Mixed layers", "Multilayer snack wrappers are excluded from many ordinary recycling collections."),
                    new LearningFact("E-waste drop-off", "Phones containing lithium-ion batteries need dedicated electronics collection."),
                    new LearningFact("Bag or foam?", "Reuse clean, uncoated paper bags. Our recycling excludes EPS foam; specialist collection may exist."))),
            new LevelConfig(4, "Beach", "beach", 40, 3.1, 10,
                List.of("broken-sand-spade", "sunscreen-bottle", "coconut-husk", "banana-peel", "dry-leaf", "fishing-line", "aluminum-can", "broken-flip-flop", "battery"),
                List.of(
                    new LearningFact("Pack it out", "Even biodegradable litter belongs at a suitable collection point, not on the beach."),
                    new LearningFact("Empty and clean", "Sand, food and local rules can change a container's recycling route."),
                    new LearningFact("Line collection", "Fishing line needs dedicated collection where offered. Otherwise secure short lengths in covered residual waste."),
                    new LearningFact("Repair before disposal", "Try repairing damaged footwear or finding specialist collection. It is excluded from our ordinary recycling."))),
            new LevelConfig(5, "City Streets", "city", 50, 2.5, 12,
                List.of("paper-flyer", "broken-umbrella", "discarded-vape", "dry-leaf", "coffee-grounds", "newspaper", "street-mask", "aluminum-can", "cold-cigarette-butt", "ceramic-cup", "battery", "discarded-electronics"),
                List.of(
                    new LearningFact("Leaves have value", "Collected dry leaves can supply carbon for managed composting."),
                    new LearningFact("Ceramic is not glass", "Broken ceramic cups do not belong in ordinary glass recycling."),
                    new LearningFact("Batteries need care", "Battery-containing electronics need dedicated collection, even when materials can be recovered."),
                    new LearningFact("Cold, not compost", "Our street mask is nonclinical. Cigarette butts must be extinguished and cold; their filters contain plastic.")))
        );
    }
}
