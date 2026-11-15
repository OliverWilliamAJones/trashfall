package org.binfinite.trashfall.engine;

import org.binfinite.trashfall.model.LearningFact;
import org.binfinite.trashfall.model.LevelConfig;
import java.util.List;

/** Playtesting values live here, not in five nearly identical level subclasses. */
public final class StandardLevels {
    private StandardLevels() { }
    /** Shared pre-play guidance for graphical and console entry, also before Infinite can reach Hospital. */
    public static String hospitalSafetyNotice() {
        return "Found a needle? Leave it alone and tell hospital staff.\nBlood-contaminated items need the hospital's clinical-waste collection.\nMedicines and sharps use their own collection routes.\nOur yellow bin groups special-handling items for this game. Real hospitals keep these waste streams separate.\nClean outer packaging follows the appropriate ordinary collection rules.";
    }
    public static List<LevelConfig> all() {
        return List.of(
            new LevelConfig(1, "Hospital", "hospital", 15, 6.0, 5,
                List.of("contaminated-iv-bag", "expired-medicine", "medicine-carton", "used-syringe", "food-scrap", "plastic-bottle", "contaminated-glove", "snack-wrapper", "contaminated-dressing"),
                List.of(
                    new LearningFact("Separate clinical waste", "Blood on a dressing can carry germs. It needs the hospital's infectious-waste collection."),
                    new LearningFact("Clean is different", "Clean outer packaging is different from contaminated clinical waste. Sort it by its material and condition."),
                    new LearningFact("Follow the facility", "Hospitals keep infectious waste, needles and other hazards in separate streams. Our yellow bin groups them only for this game."),
                    new LearningFact("Sharps stay separate", "Needles need puncture-resistant sharps containers. Leave a found needle alone and tell hospital staff."))),
            new LevelConfig(2, "School", "school", 25, 5.0, 6,
                List.of("paper-notebook", "broken-plastic-ruler", "pencil-shavings", "banana-peel", "dry-leaf", "worksheet", "plastic-bottle", "snack-wrapper", "battery", "broken-crayons"),
                List.of(
                    new LearningFact("Lunch scraps", "Fruit and vegetable scraps can feed compost microbes. Remove the packaging before collecting them."),
                    new LearningFact("Paper stays clean", "Keep paper clean and dry so its fibres can be recovered."),
                    new LearningFact("Battery drop-off", "A rechargeable lithium-ion battery can cause a fire in ordinary waste. Use a separate battery collection point."),
                    new LearningFact("Paper, not wax", "Clean, dry worksheets contain reusable paper fibres. Crayons are wax: use the remaining pieces or look for a crayon reuse project."))),
            new LevelConfig(3, "Shopping Mall", "mall", 30, 4.0, 8,
                List.of("thermal-receipt", "shoebox", "broken-plastic-hanger", "coffee-grounds", "food-scrap", "aluminum-can", "paper-bag", "snack-wrapper", "foam-box", "discarded-electronics"),
                List.of(
                    new LearningFact("Empty before recycling", "Empty your drink can before recycling it. Leftover drinks can dirty the other materials."),
                    new LearningFact("Mixed layers", "A snack wrapper can combine several thin layers. Our ordinary recycling cannot easily separate them."),
                    new LearningFact("E-waste drop-off", "A broken phone still holds a battery and useful electronic parts. Take it to an electronics collection service."),
                    new LearningFact("Bag or foam?", "A clean paper bag contains recoverable fibres. Foam takeaway boxes use a different material and stay out of our ordinary recycling."))),
            new LevelConfig(4, "Beach", "beach", 40, 3.3, 10,
                List.of("broken-sand-spade", "sunscreen-bottle", "coconut-husk", "banana-peel", "dry-leaf", "fishing-line", "aluminum-can", "broken-flip-flop", "battery"),
                List.of(
                    new LearningFact("Pack it out", "A banana peel can break down, but it is still litter on the beach. Carry it out for suitable collection."),
                    new LearningFact("Empty and clean", "Sand and leftover food can make a container harder to recycle. Empty it and check what the collection accepts."),
                    new LearningFact("Line collection", "Fishing line can tangle wildlife. Use a line collection point if available, or secure short lengths in covered residual waste."),
                    new LearningFact("Repair before disposal", "Try repairing a damaged flip-flop before throwing it away. Its mixed materials stay out of our ordinary bottle and can collection."))),
            new LevelConfig(5, "City Streets", "city", 50, 2.7, 12,
                List.of("paper-flyer", "broken-umbrella", "discarded-vape", "dry-leaf", "coffee-grounds", "newspaper", "street-mask", "aluminum-can", "cold-cigarette-butt", "ceramic-cup", "battery", "discarded-electronics"),
                List.of(
                    new LearningFact("Leaves have value", "Dry leaves add carbon to compost. Mix them with suitable wetter scraps rather than leaving them as street litter."),
                    new LearningFact("Ceramic is not glass", "A ceramic cup is not bottle glass. Its material behaves differently during recycling, so keep it out of glass collection."),
                    new LearningFact("Batteries need care", "Useful materials can be recovered from electronics. Their batteries still need a separate, safe collection route."),
                    new LearningFact("Cold, not compost", "A street mask is ordinary nonclinical waste here. A cigarette filter contains plastic: only a fully extinguished, cold butt goes in residual.")))
        );
    }
}
