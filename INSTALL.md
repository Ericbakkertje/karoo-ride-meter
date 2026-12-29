# Ride Meter 1.5.5

Een grafisch dataveld voor de Hammerhead Karoo 3 (werkt volgens een tester ook op de Karoo 2; niet op de Karoo 1): snelheid op een wijzerplaat met cijfers,
versnelling en accu van de elektronische schakeling (SRAM AXS, of Shimano Di2 via Ki2),
afstand of gemiddelde snelheid, en drie ronde velden naar keuze.

Bestand: `KarooRideMeter-1.5.5.apk`
SHA-256: `7897ea1a2057ed7f8f0f61b51bc31280678fa1544eb7132bbf4c77a1c70b62a2`

## Nieuw in 1.5.5

- **Versnellingsnummer:** naast de tanden (52 / 17) kun je nu ook het nummer van de versnelling kiezen: **2 - 8**
  (voor - achter), voor de plekken boven de wijzerplaat en voor de ronde velden. In Ride Meter Settings heet het
  "Gear number". De nummers komen rechtstreeks van de Karoo. De tanden blijven de standaard.

## Nieuw in 1.5.4

- **Nieuwe naam:** de app heet op de Karoo nu gewoon **Ride Meter** (was Karoo Ride Meter). Je velden,
  pagina's en instellingen blijven gewoon staan.

## Nieuw in 1.5.3

- **Fietsen met en zonder elektronische schakeling:** onder linksboven en rechtsboven kies je nu wat er moet staan
  als de fiets geen versnelling of accu doorgeeft (bijvoorbeeld hoogte, temperatuur of niets). Zo werkt één
  instelling op al je fietsen; op de fiets met AXS blijft de versnelling staan.
- **Oudere SRAM eTap:** de accu heet nu **eTap** in plaats van AXS.

## Nieuw in 1.5.2

- **Afstand met twee decimalen** onder de 100 (4.93 km), en één vanaf 100 (123.4 km), zodat het blijft passen.
  Geldt ook voor afstand tot de finish en voor mijl.

## Nieuw in 1.5.1

Met dank aan rijders op het forum en Facebook:

- **Beter leesbaar in de zon:** bij snelheid en cadans kleurt de ring nu dik rood tot aan de wijzer. De wijzer op de grote wijzerplaat is ook dikker.
- **Meer keuze boven de wijzerplaat:** linksboven en rechtsboven kan nu ook **hartslag**, **vermogen**, **vermogen 3s**
  of **cadans** staan, op een blokje in de kleur van je zone.

## Nieuw in 1.5.0

Met dank aan een tester op het forum:

- **Grotere waarden bovenaan:** het label staat nu naast de waarde (links: waarde dan label, rechts: label dan waarde),
  zodat de waarde veel groter kan. In de instellingen bij **Labels of the top spots** kies je ook *onder de waarde*
  (zoals eerst) of *geen label* (grootst).
- **Stijging bovenaan in kleur:** staat Grade bovenaan, dan staat de waarde op een blokje in de kleur van de helling.
- **Hartslag in % van je max:** nieuwe keuze *Heart rate, % of max* voor de ronde velden en de plekken bovenaan.
  Gebruikt de max hartslag uit je Karoo-profiel.
- **Zonering bij hartslag:** bij Ride Meter Heart Rate kleurt de ring nu ook mee in je hartslagzones.
- **Kleurstijl "Karoo zones":** grijs, blauw, groen, geel, oranje, rood (en paars voor Z7), het gebruikelijke zoneschema.
- **Grotere cijfers** in de ronde velden. Nieuw en optioneel: **Round fields in a triangle**: het middelste veld
  zakt naar de onderrand, alle drie worden groter; de grote wijzerplaat wordt daarvoor wat kleiner.

## Nieuw in 1.4.1

- **Knop "Done"** in Ride Meter Settings (bovenaan en onderaan), zodat je het scherm makkelijk sluit. Alles wordt nog steeds meteen opgeslagen.
- Uitleg toegevoegd: waar je de instellingen vindt, en een tip voor installeren met Android.

## Nieuw in 1.4.0

- **Grotere afstand:** de afstand (of het gemiddelde) onder de waarde is groter en beter leesbaar.
- **Zonering bij vermogen:** bij Ride Meter Power en Power 3s kleurt de ring tot aan de wijzer mee in je
  vermogenszones. Die komen uit je FTP en zones in de Karoo-instellingen onder **Training metrics**.
- **Afstand bovenin:** linksboven of rechtsboven kan nu ook **Distance** (gereden afstand) staan.
- **Kleine wijzerplaten:** in de instellingen kun je de drie ronde velden als kleine wijzerplaat met naald tonen
  (bij snelheid, vermogen, hartslag, cadans en helling). Kies bij **Round fields** voor *Small dial with needle*.
- **Klassieke kleuren:** naast normaal (neon) en fel nu ook **Classic**: blauw, groen, geel, oranje en echt rood.
- **Automatische updates:** vanaf deze versie kan de Karoo zelf melden dat er een nieuwe versie is.

## Nieuw in 1.3.0

- **Andere waarde op de wijzerplaat:** naast de gewone Ride Meter (snelheid) zijn er nu vier extra velden:
  **Ride Meter Power**, **Ride Meter Power 3s**, **Ride Meter Heart Rate** en **Ride Meter Cadence**.
  Kies per pagina welke je wilt. De schaal past zich aan: vermogen volgt je FTP, hartslag loopt van 60 tot 200,
  cadans van 0 tot 140. Onder de waarde staat het gemiddelde, en de snelheid staat in het eerste ronde veld.
- **Imperial:** staat de Karoo op imperial, dan toont de meter mph, mi, ft en °F.
- **Merk van de schakeling:** linksboven staat nu het juiste merk bij de accu: **AXS** (SRAM), **Campa** (Campagnolo),
  of **Batt** als het merk onbekend is. Di2 via Ki2 blijft **Di2**.

## Nieuw in 1.2.0

- **Licht/donker:** de meter kleurt mee met de lichte of donkere modus van de Karoo. In de lichte modus met fellere kleuren.
- **Kleuren in de donkere modus:** kies in de instellingen tussen normaal (neon) en fel.
- **Boven de wijzerplaat zelf kiezen:** links en rechts staan standaard de accu en de versnelling. Rijd je mechanisch,
  kies dan temperatuur, helling, hoogte, hoogtemeters, afstand tot finish, of niets (dan schuift de wijzerplaat omhoog).
- **AXS FULL** in plaats van AXS NEW bij een volle accu.
- **Grotere letters** bij accu en versnelling.

## Installeren

**Karoo 3, zonder computer (via je telefoon, getest met iPhone):**
1. Open de releasepagina op je telefoon.
2. Houd je vinger op `KarooRideMeter-1.5.5.apk` en kies **Delen** → de **Hammerhead**-app.
3. Zorg dat de Karoo aan staat en met je telefoon verbonden is; bevestig de installatie op de Karoo.

**Android-tip:** krijg je "transfer failed", dan deelde Android waarschijnlijk de releasepagina in plaats van de APK.
Stuur jezelf de directe link (bijvoorbeeld per e-mail):
`https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest/download/KarooRideMeter-1.5.5.apk`,
tik hem daar aan en kies **Delen** → **Hammerhead**.

Installeren via de Hammerhead-app werkt alleen op de **Karoo 3**.

**Karoo 2 (met een computer, adb):**
1. Zet op de Karoo ontwikkelaarsopties en USB-debugging aan, sluit hem met USB aan en sta de verbinding toe.
2. `adb devices` (controleer of de Karoo in de lijst staat)
3. `adb install -r KarooRideMeter-1.5.5.apk`
4. Herstart de Karoo.

Meer vragen: zie de [FAQ](FAQ.md).

Een update over een eerdere versie heen houdt je instellingen en velden.

## Gebruiken

1. Bewerk een pagina in een ritprofiel en voeg een veld toe: **Ride Meter → Ride Meter**
   (of Ride Meter Power, Power 3s, Heart Rate of Cadence).
   Het werkt het best als groot veld (volle pagina of halve pagina).
2. Open de app **Ride Meter Settings** in de app-lijst van de Karoo (niet in de pagina-editor) om in te stellen:
   - de schaal van de snelheid (0–30, 0–45, 0–60 of 0–90 km/h; bij imperial 0–20, 30, 40 of 60 mph),
   - wat er onder de snelheid staat (afstand of gemiddelde snelheid),
   - wat er linksboven en rechtsboven staat,
   - de kleuren (normaal, fel of classic),
   - wat de drie ronde velden tonen (helling, cadans, hartslag, vermogen, enz.), en of ze als getal of als
     kleine wijzerplaat getoond worden.

   Elke keuze wordt meteen opgeslagen. Tik op **Done** (of de terugknop) om het scherm te sluiten.

## Schakeling (beide getest)

- **SRAM AXS** (en de oudere **SRAM eTap**): werkt via de Karoo zelf, als de groep als sensor gekoppeld is.
- **Shimano Di2:** installeer de extensie **Ki2** en koppel de Di2 daarin. Voeg de Di2 daarna in de
  Karoo toe als sensor (**Sensors → + → Extensions → Ki2**) en stel de tandjes in, anders blijft de
  versnelling leeg.

## Feedback

Laat graag weten wat je ziet: de veldgrootte, wat er niet klopt, en zo mogelijk een schermafbeelding.
