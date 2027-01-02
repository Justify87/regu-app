package io.github.justify87.regu.core.domain

/** Alle Motive, zu denen es in `:core:designsystem` Zeichnungen gibt. */
object Motifs {
    val all: List<Motif> = buildList {
        var theme = IconTheme.entries.first()
        for (line in Catalogue.lines()) {
            if (line.startsWith("#")) {
                theme = IconTheme.valueOf(line.drop(1))
            } else {
                val (name, english, keywords, styles) = line.split("|")
                add(Motif(name, english, keywords, theme, styles.map(StyleLetters::getValue).toSet()))
            }
        }
    }

    val byId: Map<String, Motif> = all.associateBy(Motif::id)

    /** Passen fast immer. Zum Anbieten, wenn die Suche nichts findet. */
    val common: List<Motif> = listOf("Haken", "Stern", "Glocke", "Liste", "Wiederholen").map(byId::getValue)
}

private val StyleLetters =
    mapOf('k' to IconStyle.STRONG, 'b' to IconStyle.COLORFUL, 'z' to IconStyle.DUOTONE, 'r' to IconStyle.CLEAR)

/**
 * Zeile: Motiv|englischer Name|Stichwörter für die Suche, wichtige zuerst|Stile.
 * Woher welche Zeichnung stammt, steht in `docs/icons/herkunft.txt`.
 */
private val Catalogue = """
#CLEANING
Besen|Broom|kehren abstauben staub keller dachboden garage spinnweben fegen putzen saubermachen aufräumen hausputz haushalt boden treppe flur wischen broom sweep clean household|kbzr
Staubsauger|Vacuum cleaner|staubsaugen saugen teppich boden sofa vacuum hoover|kbr
Saugroboter|Robot vacuum|roboter wischroboter staubsaugen robot|k
Eimer|Bucket|wischen putzeimer boden nass aufwischen küche wischen bucket mop|kbz
Sprühflasche|Spray bottle|putzmittel reiniger fenster putzen entkalken desinfizieren glas spiegel spray cleaner|kbz
Müll|Trash|mülleimer abfall tonne restmüll papierkorb rausbringen biomüll gelber sack trash garbage waste|kbzr
Recycling|Recycling|altpapier altglas papier pappe plastik wertstoff flaschen pfand kompost recycle|kbzr
Waschmaschine|Washing machine|wäsche waschen kleidung handtücher trommel laundry washing|kbzr
Bügeleisen|Iron|bügeln hemden wäsche iron|kbr
Kleidung|Clothes|t-shirt hemd anziehen kleiderschrank ausmisten wäsche falten kleider clothes shirt|kbzr
Kleiderbügel|Hanger|kleiderschrank schrank aufhängen reinigung garderobe hanger wardrobe|kzr
Fenster|Window|fenster putzen scheiben rollladen lüften window|kr
Spülmaschine|Dishwasher|spülen geschirrspüler geschirr abwasch einräumen ausräumen dishwasher|kr
Seife|Soap|hände waschen seifenspender nachfüllen soap handwash|kzr
Glanz|Sparkle|silvester party feiern sauber polieren frisch glänzen sparkle shine|kbzr
#KITCHEN
Kühlschrank|Fridge|gefrierschrank abtauen gefrierfach eisfach fridge freezer|kbr
Ofen|Oven|backofen herd kochfeld backen reinigen oven stove|kbzr
Mikrowelle|Microwave|microwave|kbr
Topf|Pot|kochen suppe vorkochen mittagessen abendessen meal prep cook pot|kbz
Besteck|Cutlery|essen geschirr gabel messer restaurant tisch decken speiseplan food fork|kbzr
Kaffee|Coffee|wasserkocher tasse kaffeemaschine entkalken tee teekanne coffee tea cup|kbzr
Kaffeemaschine|Coffee maker|entkalken vollautomat espresso coffee maker descale|kr
Obst|Fruit|apfel gemüse gesund fruit apple|kbr
Karotte|Carrot|möhre gemüse vegetable carrot|kbz
Brot|Bread|backen sauerteig bäcker brötchen bread|kbzr
Ei|Egg|eier eggs frühstück|kbzr
Wasserflasche|Water bottle|trinken wasser flasche sodastream sprudel bottle drink|kbzr
Wasserglas|Glass of water|wasser trinken glas drink water|kbzr
Wein|Wine|weinglas glas wine|kbzr
#HOME
Haus|House|zuhause dachrinne dach wohnung haushalt daheim wohnen home house|kbzr
Bett|Bed|schlafen kopfkissen decke bettwäsche beziehen laken schlafzimmer matratze wenden bed sheets|kbzr
Sofa|Sofa|couch wohnzimmer polster sessel living room|kbzr
Lampe|Lamp|licht glühbirne beleuchtung lamp light|kbzr
Glühbirne|Light bulb|birne licht idee strom lampe bulb idea|kbzr
Tür|Door|haustür klingel scharnier ölen door|kbzr
Schlüssel|Key|schloss abschließen key|kbzr
Dusche|Shower|bad badezimmer putzen duschen fugen duschkopf entkalken shower bathroom|kbzr
Badewanne|Bathtub|bad badezimmer baden putzen wanne bath tub|kbzr
Toilette|Toilet|klo wc bad badezimmer putzen toilet restroom|kbzr
Klopapier|Toilet paper|toilettenpapier küchenrolle nachkaufen toilet paper|kz
Wasserhahn|Tap|hahn perlator entkalken filter wasser faucet tap|kr
Heizung|Radiator|heizkörper sauna entlüften warm heizen thermostat radiator heating|kbr
Thermometer|Thermometer|temperatur fieber thermostat|kbzr
Lüfter|Fan|ventilator lüftung dunstabzug lüften fan|kbzr
Luftfilter|Air filter|filter wechseln klimaanlage lüftungsanlage air filter purifier|kr
Rauchmelder|Smoke detector|feuermelder batterie testen alarm smoke detector|kbzr
Batterie|Battery|akku ladegerät laden aufladen strom battery charge|kbzr
Strom|Electricity|blitz energie stromzähler ablesen zähler power electricity|kbzr
Stecker|Plug|steckdose kabel strom gerät plug|kbzr
Werkzeug|Tools|schraubenschlüssel reparieren wartung instandhaltung wrench repair tool|kbzr
Hammer|Hammer|reparieren bauen handwerk heimwerken nagel|kbzr
Pinsel|Brush|streichen malen farbe wand renovieren paint brush|kbzr
Schloss|Lock|sicherheit passwort ändern abschließen lock password|kbzr
Kalender|Calendar|termin datum monat calendar date|kbzr
#GARDEN
Gießkanne|Watering can|blumen gießen pflanzen giessen wasser bewässern düngen watering can water plants|k
Topfpflanze|Potted plant|pflanzen gießen zimmerpflanze blumentopf umtopfen düngen plant|bzr
Wassertropfen|Water drop|wasser gießen pflanzen bewässern drop water|kbzr
Blume|Flower|blüte beet garten blumen strauß flower|kbzr
Tulpe|Tulip|blume blumen frühling beet tulip|kz
Blatt|Leaf|natur laub garten pflanze bio leaf|kbzr
Keimling|Seedling|säen aussaat samen pflanzen anzucht sprout seed|kbzr
Baum|Tree|bäume schneiden obstbaum hecke tree|kbzr
Tanne|Fir tree|weihnachtsbaum weihnachten wald christmas tree|kbzr
Rasenmäher|Lawn mower|rasen mähen gras lawn mower|k
Gras|Grass|rasen mähen düngen wiese grass lawn|kr
Schaufel|Shovel|spaten graben beet umgraben schnee garten shovel|kbz
Grill|Grill|grillen reinigen bbq|kr
Sonne|Sun|sommer sonnencreme wetter sun summer|kbzr
Schnee|Snow|winter frost schneeflocke räumen streuen snow|kbzr
Pool|Pool|schwimmbad teich chlor wasser|kbzr
#ANIMALS
Hund|Dog|gassi gehen hunde entwurmen welpe dog|kbz
Katze|Cat|kater füttern katzenklo entwurmen cat|kbz
Pfote|Paw|haustier tier tierarzt füttern paw pet|kbzr
Knochen|Bone|leckerli hundefutter füttern bone|kbz
Fisch|Fish|aquarium füttern wasserwechsel fish|kbzr
Vogel|Bird|vögel futter vogelhaus wellensittich käfig bird|kbzr
Hase|Rabbit|kaninchen kaninchenstall hamster meerschweinchen käfig stall ausmisten rabbit|kbzr
Pferd|Horse|reiten stall ausmisten horse|kz
#BODY
Zahn|Tooth|zähne putzen zahnarzt zahnseide gebiss kontrolle tooth teeth dentist|kbzr
Zahnbürste|Toothbrush|zähne putzen bürstenkopf tauschen wechseln toothbrush|k
Schere|Scissors|haare schneiden friseur nägel bart basteln scissors haircut|kbzr
Föhn|Hair dryer|haare trocknen friseur färben hair dryer|kz
Rasierer|Razor|rasieren bart klinge wechseln razor shave|k
Creme|Cream|haut pflege eincremen gesicht lotion sonnencreme kosmetik skin|kr
Hand|Hand|nägel schneiden maniküre fingernägel hand nails|kbzr
Auge|Eye|augen kontaktlinsen wechseln augenarzt sehtest eye lenses|kbzr
Brille|Glasses|lesen brille putzen optiker kontaktlinsen glasses|kbzr
Ohr|Ear|ohren hörgerät hören ear hearing|kbzr
Gesicht|Face|haut maske pflege lächeln laune stimmung face smile|kbzr
#HEALTH
Tablette|Pill|pille tabletten medikament medizin vitamine einnehmen nehmen pill medicine|kbzr
Spritze|Syringe|impfung impfen insulin auffrischen syringe vaccine|kbzr
Arzt|Doctor|arzttermin vorsorge untersuchung hausarzt stethoskop doctor checkup|kbzr
Pflaster|Plaster|verband wunde erste hilfe bandage|kbzr
Verbandskasten|First aid kit|erste hilfe apotheke hausapotheke prüfen first aid kit|kzr
Herz|Heart|liebe blutdruck messen partner gesundheit heart love health|kbzr
Puls|Pulse|blutdruck messen herz fitness pulse blood pressure|kbzr
Waage|Scale|wiegen gewicht abnehmen scale weight|kbzr
Schlaf|Sleep|schlafen mond nacht früh ins bett sleep moon|kbzr
#SPORT
Hantel|Dumbbell|krafttraining fitness gym training fitnessstudio trainieren sport workout dumbbell|kbzr
Laufen|Running|joggen rennen sport ausdauer running jogging|kbzr
Spaziergang|Walk|spazieren gehen schritte laufen walk|kbzr
Yoga|Yoga|dehnen meditation meditieren entspannen stretching|kr
Schwimmen|Swimming|schwimmbad hallenbad sport swim|kbzr
Wandern|Hiking|berg berge ausflug natur hiking mountain|kbzr
Fußball|Football|ball sport verein training soccer|kbzr
Turnschuh|Sneaker|schuhe putzen imprägnieren sneaker shoes|kzr
#TRAVEL
Auto|Car|wagen pkw tüv ölstand kfz car|kbzr
Autowäsche|Car wash|auto waschen waschanlage wagen putzen car wash|kr
Tanken|Refuelling|tankstelle benzin diesel sprit auto fuel gas|kbzr
Ölkanne|Oil can|ölstand prüfen motoröl ölwechsel schmieren kette ölen oil|k
Reifen|Tyre|reifendruck luftdruck prüfen winterreifen sommerreifen wechseln tire|kzr
Fahrrad|Bicycle|rad kette ölen aufpumpen bike bicycle|kbzr
Bus|Bus|bahn fahrkarte öffentliche monatskarte|kbzr
Zug|Train|bahn bahncard fahrkarte train|kbzr
Flugzeug|Plane|reise urlaub fliegen plane travel|kbzr
Koffer|Suitcase|reise urlaub packen suitcase luggage travel|kbzr
Karte|Map|ort weg ziel landkarte map|kbzr
#MONEY
Geldbeutel|Wallet|geld portemonnaie ausgaben finanzen haushaltsbuch wallet money|kbzr
Münzen|Coins|geld taschengeld sparen bargeld coins|kbzr
Sparschwein|Piggy bank|sparen geld sparplan savings piggy bank|kbzr
Bank|Bank|überweisen konto kontoauszug miete dauerauftrag bank account|kbzr
Rechnung|Bill|bezahlen quittung beleg kassenbon miete bill receipt pay|kbzr
Taschenrechner|Calculator|rechnen steuer steuererklärung budget abrechnung calculator tax|kbzr
Dokument|Document|papierkram ablage unterlagen vertrag steuer formular document file|kbzr
Ordner|Folder|ablage sortieren unterlagen abheften folder|kbzr
Brief|Letter|post briefkasten brief schreiben mail letter|kbzr
Briefkasten|Letterbox|post leeren mailbox|kzr
Paket|Parcel|päckchen zurückschicken retoure karton lieferung package parcel|kbzr
Einkaufswagen|Shopping cart|einkaufen einkauf supermarkt wocheneinkauf lebensmittel shopping cart groceries|kbzr
Einkaufstasche|Shopping bag|einkaufen shoppen tasche bag|kbzr
#TECH
Computer|Computer|laptop rechner pc aufräumen updates notebook|kbzr
Handy|Phone|telefon smartphone aufräumen phone mobile|kbzr
Anruf|Call|anrufen telefonieren telefon eltern oma mama melden call|kbzr
Sicherung|Cloud backup|datensicherung backup sichern cloud|kbzr
Festplatte|Hard drive|datensicherung backup speicher sichern disk|kbzr
Drucker|Printer|patrone tinte toner printer ink|kbzr
WLAN|Wi-Fi|internet router neustarten wifi|kbzr
Kamera|Camera|fotos bilder sortieren photo camera|kbzr
Fernseher|TV|tv serie film television|kbzr
Internet|Internet|webseite website blog welt web|kbzr
#FAMILY
Familie|Family|eltern kinder besuch verwandte oma family|kbzr
Freunde|Friends|treffen verabreden leute gruppe verein friends people|kbzr
Baby|Baby|kind windeln wickeln fläschchen|kbzr
Kinderwagen|Pram|baby spaziergang stroller|kzr
Geschenk|Gift|geburtstag besorgen schenken gift present|kbzr
Kuchen|Cake|geburtstag torte feiern backen cake birthday|kbzr
Buch|Book|lesen lernen tagebuch bücherei zurückgeben book read|kbzr
Stift|Pencil|schreiben tagebuch notiz hausaufgaben write pencil|kbzr
Schule|School|lernen schulranzen hausaufgaben vokabeln studium prüfung sprache school learn|kbzr
Arbeit|Work|büro beruf job aktentasche stundenzettel work|kbzr
Musik|Music|üben instrument singen note music|kbzr
Gitarre|Guitar|üben instrument saiten wechseln musik guitar|kbz
Klavier|Piano|üben instrument stimmen musik piano|kbzr
Kunst|Art|malen zeichnen basteln farben palette art hobby|kbzr
Nähen|Sewing|nadel faden flicken stricken handarbeit sewing|z
Spiel|Game|zocken spielen controller konsole game|kbzr
Puzzle|Puzzle|spielen hobby|kbzr
Kirche|Church|gottesdienst beten friedhof church|kbzr
Kerze|Candle|advent gemütlich candle|kr
#GENERAL
Haken|Check mark|erledigt fertig aufgabe check done|kbzr
Stern|Star|wichtig favorit star important|kbzr
Glocke|Bell|erinnerung wecker bell reminder|kbzr
Uhr|Clock|zeit wecker umstellen zeitumstellung clock time|kbzr
Wiederholen|Repeat|regelmäßig tauschen wechseln repeat|kbzr
Fahne|Flag|ziel vorsatz flag goal|kbzr
Liste|List|planen wochenplan plan aufgaben liste list|kbzr
Feuer|Fire|kamin schornsteinfeger ofen holz flamme fire|kbzr
Regenschirm|Umbrella|regen wetter versicherung umbrella|kbzr
Schutz|Shield|versicherung sicherheit prüfen schild insurance shield|kbzr
""".trim()
