package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.LearningFact;
import org.binfinite.trashfall.model.LevelConfig;
import java.util.List;

/** Playtesting values live here, not in five nearly identical level subclasses. */
public final class StandardLevels {
    private StandardLevels() { }
    /** Shared pre-play guidance for graphical and console entry, also before Infinite can reach Hospital. */
    public static String hospitalSafetyNotice() {
        return "Hazardous is a teaching shortcut. A syringe with an attached needle needs a dedicated puncture-resistant sharps container, never an open bin. Do not pick up found sharps; alert trained staff. The glove here is clinically contaminated. Ordinary gloves and clean non-clinical packaging can follow different routes.";
    }
    public static List<LevelConfig> all() {
        return List.of(
            new LevelConfig(1, "Hospital", "hospital", 15, 6.0, 5,
                List.of("used-syringe", "food-scrap", "plastic-bottle", "contaminated-glove", "snack-wrapper", "contaminated-dressing"),
                List.of(
                    new LearningFact("Separate at the source", "Blood-contaminated clinical dressings need the hospital's infectious-waste procedure."),
                    new LearningFact("Packaging is different", "Clean ordinary packaging from a non-clinical area is different from contaminated clinical waste."),
                    new LearningFact("Follow the facility", "Real hospitals separate infectious waste, sharps and other hazards. Our single Hazardous bin is only a teaching shortcut."),
                    new LearningFact("Sharps safety", "A syringe with a needle needs a dedicated puncture-resistant sharps container, never an open bin. Do not pick up found sharps; alert trained staff."))),
            new LevelConfig(2, "School", "school", 25, 5.0, 6,
                List.of("banana-peel", "dry-leaf", "worksheet", "plastic-bottle", "snack-wrapper", "battery", "broken-crayons"),
                List.of(
                    new LearningFact("Lunch leftovers", "Fruit and vegetable scraps can feed a suitable compost system when separated from packaging."),
                    new LearningFact("Paper collection", "Clean newspapers and cardboard are recyclable; check your school's collection rules."),
                    new LearningFact("Battery collection", "Rechargeable lithium-ion batteries need dedicated collection, not the classroom waste or recycling bin."),
                    new LearningFact("School collection", "The game accepts clean, dry, unlaminated worksheets but excludes wax crayons from paper/container recycling. Reuse or specialist collection may exist; confirm the school's actual rules."))),
            new LevelConfig(3, "Shopping Mall", "mall", 30, 4.0, 8,
                List.of("coffee-grounds", "food-scrap", "aluminum-can", "paper-bag", "snack-wrapper", "foam-box", "discarded-electronics"),
                List.of(
                    new LearningFact("Food court", "Empty drink cans before recycling so food and liquids do not contaminate other materials."),
                    new LearningFact("Mixed packaging", "Multilayer snack wrappers are not accepted in many ordinary recycling collections."),
                    new LearningFact("Electronics", "A broken phone with a lithium-ion battery belongs in a dedicated electronics collection service."),
                    new LearningFact("Packaging conditions", "Reuse clean, dry, uncoated paper bags. EPS foam is excluded from ordinary game recycling; specialist foam collection may be available."))),
            new LevelConfig(4, "Beach", "beach", 40, 3.3, 10,
                List.of("banana-peel", "dry-leaf", "fishing-line", "aluminum-can", "broken-flip-flop", "battery"),
                List.of(
                    new LearningFact("Pack it out", "Being biodegradable is not a reason to leave food scraps behind. Take them to an appropriate collection point."),
                    new LearningFact("Empty containers", "This game's drink containers are clean and empty. Sand, food and local collection rules can change the real disposal route."),
                    new LearningFact("Check the material", "A plastic drink bottle and a multilayer snack wrapper do not necessarily share a recycling route."),
                    new LearningFact("Prevent entanglement", "Use dedicated fishing-line collection where offered. Otherwise secure short lengths in covered residual waste. Damaged footwear may have repair or specialist routes; wildlife harm alone does not define Hazardous."))),
            new LevelConfig(5, "City Streets", "city", 50, 2.7, 12,
                List.of("dry-leaf", "coffee-grounds", "newspaper", "street-mask", "aluminum-can", "cold-cigarette-butt", "ceramic-cup", "battery", "discarded-electronics"),
                List.of(
                    new LearningFact("Street trees", "Collected dry leaves can provide carbon for managed composting."),
                    new LearningFact("Ceramics", "A broken ceramic cup is different from glass packaging and should not enter ordinary glass recycling."),
                    new LearningFact("Special collection", "Battery-containing electronics need dedicated handling even when some of their materials can be recovered."),
                    new LearningFact("Street litter", "The street mask is nonclinical. A cigarette butt must be fully extinguished and cold before ordinary disposal. Its plastic-containing filter is not compostable.")))
        );
    }
}
