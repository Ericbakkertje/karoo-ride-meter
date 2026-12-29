# Ride Meter: FAQ

[English](#english) · [Nederlands](#nederlands)

## English

### Which Karoo does it work on?
The Karoo 3, and the Karoo 2. Not on the Karoo 1.

### Where do I download it?
On the GitHub releases page: https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest
Download `KarooRideMeter-1.5.5.apk` (under **Assets**). It's free.

### The link doesn't work / I can't click it
Links in images or in some Facebook posts can't be clicked. Copy the address above into your browser,
or search for "karoo-ride-meter" on GitHub.

### How do I install it on a Karoo 3?
With your phone and the Hammerhead app:
1. Open the releases page on your phone.
2. Long-press `KarooRideMeter-1.5.5.apk` and choose **Share → Hammerhead**.
3. Keep the Karoo on, awake and connected; confirm the installation on the Karoo.

**Android:** if you get "transfer failed", Android shared the page instead of the file. Send yourself the direct link
(for example by email), tap it there and choose **Share → Hammerhead**:
`https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest/download/KarooRideMeter-1.5.5.apk`

### How do I install it on a Karoo 2?
The Karoo 2 can't install apps through the Hammerhead app; that only works on the Karoo 3.
On the Karoo 2 you install it with a computer and **adb** (Android Debug Bridge, part of Google's free Platform Tools):
1. On the Karoo 2, turn on **Developer options** and **USB debugging**.
2. Connect the Karoo to your computer with a USB cable and allow the connection on the Karoo.
3. Check that the computer sees it: `adb devices`
4. Install: `adb install -r KarooRideMeter-1.5.5.apk`
5. Restart the Karoo.

Search for "sideload apps Karoo 2" for step-by-step guides with pictures.

### Is it in the Hammerhead Extension Library?
Not yet. It has been submitted to Hammerhead; approval takes a while. Until then, install the APK as described above.

### How do I add it to a profile or page?
On the Karoo: **Profiles** → choose your profile → choose a page → **edit** the page → tap a field (or add one) →
choose **Ride Meter** in the list, then **Ride Meter** (speed), **Ride Meter Power**, **Power 3s**, **Heart Rate**
or **Cadence**. Make the field big: a full page or half page works best.

### Where are the settings?
In a separate app on the Karoo: open **Ride Meter Settings** from the Karoo's list of apps (not in the page editor).
Every choice is saved straight away; tap **Done** to leave.

### How do I update?
Install the new APK the same way, over the old version. Your settings and pages are kept.
You don't need to remove the old version first.

### How do I update on a Karoo 2?
1. Download the new APK from the releases page to your computer.
2. Connect the Karoo 2 by USB (check that Developer options and USB debugging are still on).
3. Check that the computer sees it: `adb devices`
4. Install over the old version: `adb install -r KarooRideMeter-<version>.apk`
   (the `-r` keeps your settings and pages; use the file name of the new version).
5. Restart the Karoo.

If `adb devices` shows nothing or "unauthorized", unplug and reconnect the cable and allow the connection on the Karoo.

### Does it drain the battery?
We have not measured it. It checks for new values twice a second and only redraws when something has changed.
It doesn't use GPS or sensors of its own; it uses the data the Karoo already has.

### Does it need any permissions?
No. The app asks for no Android permissions and sends no data anywhere.

### Which shifting works?
- **SRAM AXS**, the older **SRAM eTap** and **Campagnolo**: battery and gear come from the Karoo itself, once the groupset is paired as a sensor.
- **Shimano Di2**: install the **Ki2** extension, pair the Di2 in it, then add it in the Karoo as a sensor
  (**Sensors → + → Extensions → Ki2**) and set the number of teeth.
- **Mechanical**: choose something else (or nothing) for the two spots above the dial in Ride Meter Settings.
- **Some bikes with, some without electronic shifting:** keep battery and gear above the dial, and under each spot pick
  what to show instead when the bike has no shifting data (for example altitude, or nothing).

### Can I see the gear number instead of the teeth?
Yes, since 1.5.5. In Ride Meter Settings choose **Gear number (2 - 8)** for a spot above the dial, or **Gear number (front / rear)**
for a round field. The numbers come straight from the Karoo.

### My power or heart rate zones look wrong
They come from your Karoo profile: FTP, max heart rate and zones under **Training metrics** in the Karoo settings.

### Is this made by Hammerhead?
No. It's an independent, free extension made in spare time. If you like it, you can buy me a coffee:
https://ko-fi.com/karooridemeter (completely optional).

### I have an idea or found a bug
Great! Post it in the comments, or open an issue on GitHub:
https://github.com/Ericbakkertje/karoo-ride-meter/issues
A screenshot and the field size (full page, half page) help a lot.

## Nederlands

### Op welke Karoo werkt hij?
Op de Karoo 3 en de Karoo 2. Niet op de Karoo 1.

### Waar download ik hem?
Op de releasepagina van GitHub: https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest
Download `KarooRideMeter-1.5.5.apk` (onder **Assets**). Hij is gratis.

### De link werkt niet / ik kan er niet op klikken
Links in afbeeldingen of in sommige Facebookberichten zijn niet aanklikbaar. Kopieer het adres hierboven naar je
browser, of zoek op GitHub naar "karoo-ride-meter".

### Hoe installeer ik hem op een Karoo 3?
Met je telefoon en de Hammerhead-app:
1. Open de releasepagina op je telefoon.
2. Houd je vinger op `KarooRideMeter-1.5.5.apk` en kies **Delen → Hammerhead**.
3. Houd de Karoo aan, wakker en verbonden; bevestig de installatie op de Karoo.

**Android:** krijg je "transfer failed", dan deelde Android de pagina in plaats van het bestand. Stuur jezelf de
directe link (bijvoorbeeld per e-mail), tik hem daar aan en kies **Delen → Hammerhead**:
`https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest/download/KarooRideMeter-1.5.5.apk`

### Hoe installeer ik hem op een Karoo 2?
De Karoo 2 kan geen apps installeren via de Hammerhead-app; dat werkt alleen op de Karoo 3.
Op de Karoo 2 installeer je hem met een computer en **adb** (Android Debug Bridge, onderdeel van de gratis
Platform Tools van Google):
1. Zet op de Karoo 2 de **ontwikkelaarsopties** en **USB-debugging** aan.
2. Sluit de Karoo met een USB-kabel aan op je computer en sta de verbinding toe op de Karoo.
3. Controleer of de computer hem ziet: `adb devices`
4. Installeer: `adb install -r KarooRideMeter-1.5.5.apk`
5. Herstart de Karoo.

Zoek op "sideload apps Karoo 2" voor stap-voor-stap-uitleg met plaatjes.

### Staat hij in de Extension Library van Hammerhead?
Nog niet. Hij is aangemeld bij Hammerhead; goedkeuring duurt even. Installeer tot die tijd de APK zoals hierboven.

### Hoe zet ik hem in een profiel of op een pagina?
Op de Karoo: **Profiles** → kies je profiel → kies een pagina → **bewerk** de pagina → tik op een veld (of voeg er
een toe) → kies **Ride Meter** in de lijst, en dan **Ride Meter** (snelheid), **Ride Meter Power**, **Power 3s**,
**Heart Rate** of **Cadence**. Maak het veld groot: een volle of halve pagina werkt het best.

### Waar zitten de instellingen?
In een aparte app op de Karoo: open **Ride Meter Settings** in de app-lijst van de Karoo (niet in de pagina-editor).
Elke keuze wordt meteen opgeslagen; tik op **Done** om te sluiten.

### Hoe update ik?
Installeer de nieuwe APK op dezelfde manier, over de oude versie heen. Je instellingen en pagina's blijven bewaard.
Je hoeft de oude versie niet eerst te verwijderen.

### Hoe update ik op een Karoo 2?
1. Download de nieuwe APK van de releasepagina naar je computer.
2. Sluit de Karoo 2 met USB aan (controleer of ontwikkelaarsopties en USB-debugging nog aan staan).
3. Controleer of de computer hem ziet: `adb devices`
4. Installeer over de oude versie heen: `adb install -r KarooRideMeter-<versie>.apk`
   (de `-r` bewaart je instellingen en pagina's; gebruik de bestandsnaam van de nieuwe versie).
5. Herstart de Karoo.

Toont `adb devices` niets of "unauthorized", haal de kabel eruit, sluit hem opnieuw aan en sta de verbinding toe op de Karoo.

### Kost hij veel accu?
Dat is niet gemeten. Hij kijkt twee keer per seconde of er nieuwe waarden zijn en tekent alleen opnieuw als er iets
veranderd is. Hij gebruikt geen eigen GPS of sensoren, alleen de gegevens die de Karoo al heeft.

### Heeft hij rechten nodig?
Nee. De app vraagt geen Android-rechten en stuurt nergens gegevens heen.

### Welke schakeling werkt?
- **SRAM AXS**, de oudere **SRAM eTap** en **Campagnolo**: accu en versnelling komen van de Karoo zelf, als de groep als sensor gekoppeld is.
- **Shimano Di2**: installeer de extensie **Ki2**, koppel de Di2 daarin, voeg hem daarna in de Karoo toe als sensor
  (**Sensors → + → Extensions → Ki2**) en stel de tandjes in.
- **Mechanisch**: kies in Ride Meter Settings iets anders (of niets) voor de twee plekken boven de wijzerplaat.
- **Sommige fietsen wel, andere niet elektronisch:** laat accu en versnelling boven de wijzerplaat staan en kies onder
  elke plek wat er moet komen als de fiets geen schakelgegevens heeft (bijvoorbeeld hoogte, of niets).

### Kan ik het nummer van de versnelling zien in plaats van de tanden?
Ja, vanaf 1.5.5. Kies in Ride Meter Settings **Gear number (2 - 8)** voor een plek boven de wijzerplaat, of **Gear number (front / rear)**
voor een rond veld. De nummers komen rechtstreeks van de Karoo.

### Mijn vermogens- of hartslagzones kloppen niet
Die komen uit je Karoo-profiel: FTP, max hartslag en zones onder **Training metrics** in de Karoo-instellingen.

### Is dit gemaakt door Hammerhead?
Nee. Het is een onafhankelijke, gratis extensie, gemaakt in vrije tijd. Vind je hem leuk, dan kun je een koffie
trakteren: https://ko-fi.com/karooridemeter (helemaal vrijblijvend).

### Ik heb een idee of vond een fout
Graag! Zet het in de reacties, of maak een issue aan op GitHub:
https://github.com/Ericbakkertje/karoo-ride-meter/issues
Een schermafbeelding en de veldgrootte (volle pagina, halve pagina) helpen veel.
