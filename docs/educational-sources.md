# Educational sources

Reviewed 29 October 2026. The game teaches a simplified collection system, not a universal disposal code. The sources below are public environmental and health authorities. US examples establish material properties and example collection routes; they do **not** verify the rules of a particular Philippine barangay, school or hospital.

The game's recycling service accepts the specified clean bottles, cans, newspapers and cardboard. Its organics service accepts the listed plant scraps. “Hazardous” groups items requiring special handling; it is not a real instruction to mix batteries with infectious waste. Bin colors are game design choices, not a hospital color-code standard.

## Sources and supported guidance

- **S1:** [US EPA: Composting at Home](https://www.epa.gov/recycle/composting-home). Fruit/vegetable scraps, coffee grounds and dry leaves are suitable compost ingredients. Composting needs managed conditions; “biodegradable” does not mean litter can be abandoned.
- **S2:** [US EPA: Common Recyclables](https://www.epa.gov/recycle/how-do-i-recycle-common-recyclables). Newspaper, cardboard, drink bottles and aluminum cans have recycling routes. Containers should be empty; acceptance varies locally.
- **S3:** [Nevada Division of Environmental Protection: What Can I Recycle?](https://ndep.nv.gov/nevada-recycles/recycle/what-can-i-recycle). Ordinary collection excludes snack wrappers and broken cups/dishes. This is an example program, not a worldwide rule.
- **S4:** [US EPA: Used Household Batteries](https://www.epa.gov/recycle/used-household-batteries). Lithium-ion batteries need dedicated collection and can cause fires in ordinary waste or recycling.
- **S5:** [US EPA: Electronics Donation and Recycling](https://www.epa.gov/recycle/electronics-donation-and-recycling). Battery-containing devices need electronics collection; lithium-ion batteries and devices should not go in household garbage or recycling bins.
- **S6:** [WHO: Health-care Waste](https://www.who.int/news-room/fact-sheets/detail/health-care-waste). Distinguishes general waste from infectious, sharps, chemical and other hazardous healthcare waste. Blood-contaminated clinical materials require appropriate facility handling.
- **S7:** [WHO: Classification of Health-care Waste](https://www.who.int/docs/default-source/wash-documents/wash-in-hcf/training-modules-in-health-care-waste-management/module-9---classification-of-health-care-waste.pdf). Ordinary nonhazardous packaging is distinct from materials exposed to infectious agents or other hazards.
- **S8:** [National Park Service: Sustainable Food Choices on the Trail](https://www.nps.gov/articles/000/sustainable-food-choices.htm). Carry compostable waste out and sort it for appropriate disposal on return.
- **S9:** [Washington Department of Ecology: Recycle Right](https://ecology.wa.gov/waste-toxics/reducing-recycling-waste/how-to-recycle/recycle-right). Empty containers and keep paper/cardboard dry; follow the local program.

## Item decisions

| Concrete class / ID | Exact condition | Game category | Basis |
|---|---|---|---|
| BananaPeel / banana-peel | Unpackaged banana peel | Biodegradable | S1 |
| FoodScrap / food-scrap | Raw vegetable scraps | Biodegradable | S1 |
| DryLeaf / dry-leaf | Dry fallen leaves | Biodegradable | S1 |
| CoffeeGrounds / coffee-grounds | Used grounds, no pod | Biodegradable | S1 |
| PlasticBottle / plastic-bottle | Clean empty PET drink bottle | Recyclable | S2, S9; assumed accepted program |
| AluminumCan / aluminum-can | Empty rinsed aluminum drink can | Recyclable | S2, S9 |
| Newspaper / newspaper | Clean dry newspaper | Recyclable | S2, S9 |
| CardboardBox / cardboard-box | Clean dry cardboard box | Recyclable | S2, S9 |
| SnackWrapper / snack-wrapper | Multilayer plastic snack wrapper | Residual | S3; special take-back programs may differ |
| CeramicCup / ceramic-cup | Broken ceramic cup, no contamination | Residual | S3; not ordinary glass recycling |
| Battery / battery | Spent rechargeable lithium-ion battery | Hazardous | S4; special collection proxy |
| DiscardedElectronics / discarded-electronics | Broken phone containing lithium-ion battery | Hazardous | S4, S5; special collection proxy |
| ContaminatedDressing / contaminated-dressing | Blood-contaminated clinical dressing | Hazardous | S6, S7; facility infectious-waste procedure |

Hospital food and ordinary packaging represent non-clinical areas. Do not interpret these examples as permission to recycle contaminated clinical packaging. The added glove is explicitly clinically contaminated; the added street mask is explicitly nonclinical. Medicine bottles remain excluded because residues, medicine type and facility policy can change their route.

## Learning-card traceability

| Level | Card topics | Sources |
|---|---|---|
| Hospital | Separate clinical waste; Clean is different; Follow the facility; Sharps stay separate | S6/S7; S6/S7; S6; S6/S10 |
| School | Lunch scraps; Paper stays clean; Battery drop-off; Paper, not wax | S1; S2/S9; S4; S2/S9/S15 and game policy |
| Shopping Mall | Empty before recycling; Mixed layers; E-waste drop-off; Bag or foam? | S2/S9; S3; S5; S2/S9 |
| Beach | Pack it out; Empty and clean; Line collection; Repair before disposal | S8; S2/S9; S11; S16 and game policy |
| City Streets | Leaves have value; Ceramic is not glass; Batteries need care; Cold, not compost | S1; S3; S4/S5; S12/S13/S14 |

All text is paraphrased. There are no invented decomposition times or claimed scientific difficulty settings. Remaining local question: ask the school and local collection provider which streams they accept before presenting the game as local disposal guidance. That uncertainty is disclosed in Help and does not prevent playing the declared simplified rules.

## Area-item additions — reviewed 31 October 2026

These ten additions bring the catalog to 23. Residual means excluded from the **game's declared collection service**, not impossible to recycle anywhere. The school's actual paper, crayon, foam and footwear acceptance has **not** been confirmed by the team or a local provider. The supplied research informed selection; the primary sources below were checked separately.

| Concrete class / ID | Condition and game category | Evidence and policy limits |
|---|---|---|
| UsedSyringe / used-syringe | Used syringe with attached needle; Hazardous | S6, S10. A dedicated puncture-resistant sharps container is required, never an open game-style bin. Do not pick up found sharps; alert trained staff. |
| ContaminatedGlove / contaminated-glove | Blood/body-fluid-contaminated clinical glove; Hazardous | S6, S10. Exposure and facility procedures matter; this does not classify every glove as hazardous. |
| Worksheet / worksheet | Clean, dry, unlaminated paper worksheet; Recyclable | S2, S9. Game paper-service assumption; confirm local acceptance. |
| BrokenCrayons / broken-crayons | Ordinary broken wax crayons; Residual | Excluded from the game's paper/container service. S15 describes reuse and remelting through a dedicated program; local collection remains unconfirmed. |
| PaperBag / paper-bag | Clean, dry, uncoated paper bag, paper handles, no lining/window; Recyclable | S2, S9. Conditional game paper-service assumption; reuse first and check local rules. |
| FoamBox / foam-box | Expanded-polystyrene takeaway box; Residual | S2. EPS is different from paper/compostable packaging; specialist drop-off may exist. |
| FishingLine / fishing-line | Monofilament line without a hook; Residual | S11. Prefer dedicated collection. Otherwise secure short lengths in covered residual waste to prevent entanglement; ordinary recycling excludes it. Wildlife harm alone does not determine Hazardous. |
| BrokenFlipFlop / broken-flip-flop | Damaged rubber/plastic footwear; Residual | Excluded from game container recycling. S16 shows separate shoe reuse/recycling routes may exist; suitability and local service must be checked. |
| StreetMask / street-mask | Nonclinical mask, no known blood/body-fluid contamination; Residual | S12 for ordinary discarded PPE; S6 for the separate clinical case. |
| ColdCigaretteButt / cold-cigarette-butt | Completely extinguished, cold cigarette butt with no ember; Residual | S13, S14. Filter contains plastic, not compost. Never put hot ash/embers in an ordinary bin. |

- **S10:** [WHO: Waste disposal for clinical procedures](https://www.who.int/docs/default-source/integrated-health-services-(ihs)/csy/surgical-care/imeesc-toolkit/best-practice-safety-protocols/waste-disposal-for-clinical-procedures.pdf). Secure, puncture-resistant sharps containment and separate handling of contaminated clinical materials; general packaging is a separate stream.
- **S11:** [Florida Fish and Wildlife: Monofilament Recovery FAQ](https://mrrp.myfwc.com/frequently-asked-questions/). Dedicated line recycling, no ordinary household recycling, and covered disposal of short lengths when no dedicated route exists.
- **S12:** [US EPA: Don't let masks and gloves become pollution](https://www.epa.gov/trash-free-waters/dont-let-your-masks-and-gloves-become-pollution). Ordinary discarded masks/gloves belong in waste collection, not litter or waterways.
- **S13:** [Belgian Public Health: Reducing microplastics](https://www.health.belgium.be/en/day-day-we-reduce-microplastics). Cigarette filters contain plastic; their slow breakdown is a pollution issue.
- **S14:** [Northwest Territories: Safely smoking cigarettes and other products](https://www.gov.nt.ca/ecc/en/services/wildfire-prevention-and-safety/safely-smoking-cigarettes-and-other-products). Fully extinguish and cool smoking materials before garbage disposal.
- **S15:** [SCARCE: Super Crayons](https://www.scarce.org/super-crayons/). The organization's indexed page describes sorting reusable crayons and remelting broken pieces. Full-page retrieval was blocked (403); this supports the existence of a dedicated reuse program, **not** any local acceptance claim.
- **S16:** [Seattle Public Utilities: Donate, share, resell and buy used](https://web5.seattle.gov/utilities/protecting-our-environment/sustainability-tips/waste-prevention/at-home/donate-share-resell-and-buy-used). Indexed city guidance distinguishes separate shoe collection from ordinary recycling. Full-page retrieval was unavailable; damaged flip-flop acceptance locally is unresolved.

All four cards per setting are retained in the concise-copy revision; the traceability table above lists their current titles. Beach copy now emphasizes line collection and damaged-footwear routes instead of the former bottle/wrapper comparison. Help discloses these conditional collection rules. A mandatory first-entry Hospital safety panel appears before Hospital or Infinite gameplay begins; Infinite receives it at entry so scenery changes stay uninterrupted. Console entry prints the same notice before starting.


## V3 litter/copy editorial revision — 31 October 2026

Approved shorter explanations, safety bullets and twenty cards paraphrase the existing supported claims; categories, full condition names and declared service assumptions are unchanged. No new local acceptance or disposal claim was introduced. Detailed conditions and source limitations above remain authoritative. Decorative syringe litter never authorizes handling found sharps: the existing pre-entry warning remains mandatory.


## Location-item expansion — 15 November 2026

The approved expansion adds the following conditioned examples under the game collection policy. Foreign sources are examples, not Philippine legal acceptance. Real infectious, pharmaceutical and battery/nicotine collections remain separate. Original source notes/design files are not runtime assets.

| ID | Condition / game lesson | Primary source |
|---|---|---|
| contaminated-iv-bag | Blood-contaminated IV plastic needs the facility's infectious-waste stream. No needle is attached; sharps stay separate. | [Source](https://www.who.int/news-room/fact-sheets/detail/health-care-waste/) |
| expired-medicine | Unused or expired medicines need the facility's pharmaceutical-waste collection, not drains or ordinary bins. | [Source](https://www.who.int/publications/i/item/9789240106710) |
| medicine-carton | Only clean, empty, uncontaminated paperboard outer packaging. No medicines or clinical waste inside. | [Source](https://www.nlwa.gov.uk/whatcanwerecycle/medicine-packs) |
| paper-notebook | Clean, dry paper cover/pages without plastic lamination. Reuse blank pages first; follow local binding rules. | [Source](https://www.epa.gov/recycle/how-do-i-recycle-common-recyclables) |
| broken-plastic-ruler | Broken non-electronic plastic stationery is excluded from this game's ordinary container recycling. | [Source](https://www.northyorks.gov.uk/bins-recycling-and-waste/plastic-recycling) |
| pencil-shavings | Only clean shavings from untreated, unpainted wooden pencils. Suitable managed composting; not colored coatings or eraser debris. | [Source](https://s3.us-west-1.amazonaws.com/wakegov.com.if-us-west-1/documents/2020-11/Guide_Backyard%20Composting%20in%20Wake%20County.pdf) |
| thermal-receipt | Thermal-coated receipt: excluded from this game's paper recycling. Ordinary uncoated receipts may differ. | [Source](https://www.nea.gov.sg/docs/default-source/our-services/waste-management/recycling-guide_v6.pdf) |
| shoebox | Clean, dry plain paperboard box, no plastic window or laminated coating. Flatten it; reuse first. | [Source](https://www.epa.gov/recycle/how-do-i-recycle-common-recyclables) |
| broken-plastic-hanger | Broken all-plastic hanger: excluded from this game's ordinary container recycling. Reuse or retailer take-back first if available. | [Source](https://www.nlwa.gov.uk/whatcanwerecycle/coat-hangers) |
| broken-sand-spade | Broken non-electronic rigid-plastic toy: excluded from this game's ordinary bottle/container collection. Repair/reuse or specialist collection first. | [Source](https://www.worcestershire.gov.uk/lets-waste-less/a-to-z-recycling/hard-plastic-toys-furniture) |
| sunscreen-bottle | Empty non-aerosol rigid HDPE bottle, no remaining lotion; accepted by the game's bottle recycling program. Local acceptance varies. | [Source](https://www.shoalhaven.nsw.gov.au/Home-and-property/Recycling-and-waste/A-Z-recycling-and-disposal-guide/Sunscreen) |
| coconut-husk | Discarded vendor food husk, not naturally occurring habitat material. Biodegradable but slow: suitable managed processing, never leave on the sand. | [Source](https://www.pib.gov.in/PressReleasePage.aspx?PRID=2210020&lang=1&reg=1) |
| paper-flyer | Clean, dry, uncoated paper with no tape or lamination. Collect and recycle; not a laminated sign. | [Source](https://www.nea.gov.sg/docs/default-source/our-services/waste-management/recycling-guide_v6.pdf) |
| broken-umbrella | Broken fabric-and-metal umbrella: repair first, otherwise residual under the game policy; specialist recovery may exist. | [Source](https://www.nlwa.gov.uk/whatcanwerecycle/umbrella) |
| discarded-vape | Battery and possible nicotine residue require dedicated collection. Never put a vape into ordinary trash or mixed recycling; do not dismantle it. | [Source](https://www.epa.gov/hw/how-safely-dispose-e-cigarettes-information-schools-and-small-businesses) |

WHO health-care waste, the WHO pharmaceutical guidance overview, EPA common recyclables/vape guidance, NLWA medicine-card/hanger/umbrella pages, North Yorkshire plastics, Worcestershire hard-plastic examples, Shoalhaven sunscreen guidance, Wake County compost guidance and the Indian government coconut-processing examples were retrieved. The supplied NEA PDF timed out; thermal-receipt exclusion remains explicitly a game policy, with the supplied primary citation awaiting retrieval. No local collection approval has been established. The pharmaceutical publication overview was retrieved, not its full 94-page manual.
