# Kysy tuotannolta, vaihe 2: hakufunktiot ja kysymyssivu

Varsinainen sivu `Kysy_tuotannolta.xsp` tuotanto-kannassa (tuotannon_template).
Johto kysyy luonnollisella kielellä, ja Claude hakee vastauksen tuotannon datasta
kuuden vain lukevan hakufunktion kautta. Sivu on vain [JOHTO]-roolille.

## 1. Hae tiedostot Designeriin

Jos synkronointi ei tuo uusia tiedostoja (kuten vaiheessa 1), luo ne käsin:
**Code > Java > New Java Class** (Package `fi.edux`) tai **XPages > New XPage**,
avaa tiedosto GitHubissa, paina **Raw**, kopioi kaikki ja liitä tilalle.

| Tiedosto | Mitä | Uusi / muuttunut |
|---|---|---|
| `tuotanto/Code/Java/fi/edux/KysyData.java` | Lukee sarjat, aktiiviset tilaukset, ovet ja lavoitukset | uusi |
| `tuotanto/Code/Java/fi/edux/KysyHaut.java` | Kuusi hakufunktiota | uusi |
| `tuotanto/Code/Java/fi/edux/KysyTuotannolta.java` | Kysymys Claudelle ja hakukierrokset | uusi |
| `tuotanto/Code/Java/fi/edux/Muotoilu.java` | Vastauksen taulukot ja listat HTML:ksi | uusi |
| `tuotanto/Code/Java/fi/edux/Claude.java` | Yksi rivi: `tarkista_kuukausiraja` on nyt `public` | muuttunut |
| `tuotanto/XPages/Kysy_tuotannolta.xsp` | Kysymyssivu | uusi |

Claude.java-muutoksen voi tehdä myös käsin: etsi rivi
`private static void tarkista_kuukausiraja()` ja vaihda `private` -> `public`.

## 2. Testaa

Avaa `.../tuotannon_template.nsf/Kysy_tuotannolta.xsp` ja kokeile esimerkkikysymyksiä.

- Ensimmäinen kysymys kestää pidempään (10-30 s), koska tuotannon tilanne luetaan
  kannoista. Seuraavat 5 minuuttia vastaukset tulevat nopeammin.
- Data luetaan tuotantokannoista (`edux/tuotanto.nsf`, `edux/ovihallinta.nsf`,
  `tuotannon_ohjaus.nsf`) samoin kuin Päivien tasapainotus -sivulla. Mitään ei tallenneta
  niihin.
- Vastauksen alla näkyy taso, hinta ja haut, joihin vastaus perustuu.
- **Kysy tarkemmin** kysyy saman kysymyksen seuraavalla tasolla.

## Hakufunktiot

| Funktio | Mitä palauttaa |
|---|---|
| `viikon_sarjat` | Tuotantoviikon sarjat päivittäin, ovimäärät rakenteittain, valmiina (lavoitettu), tilaukset, luvattu päivä, sakko |
| `myohassa` | Keskeneräiset sarjat, joiden luvattu päivä tai toimitusviikko on ohitettu tai tuotantopäivä on niiden jälkeen |
| `sarjan_tilanne` | Yhden sarjan työvaiheet: kpl, aloitettu, valmis (Tyo-dokumenttien kuittauksista) |
| `tilauksen_tilanne` | Tilauksen asiakas, merkki, tila, toimitusviikko, lupaus, ovet sarjoittain |
| `kuormitus` | Viikon päivät rakenteittain vs. päiväkapasiteetti (HDF 60, HDF- Norja 25, POA 20, Paneeli 2) |
| `reklamaatiot` | Reklamaatiot aikavälillä syyn, työvaiheen ja tilan mukaan |

Tuotantoviikko on sarjan lukittu viikko. Jos viikkoa ei ole lukittu, se päätellään
tilausten luvatusta viikosta tai toimitusviikosta kuten Kuormitus-sivulla.
"Myöhässä" perustuu tilauksen luvattuun päivään (LuvattuPvm). Jos sitä ei ole,
verrataan toimitusviikkoon.

Hinnat, yhteyshenkilöt, osoitteet ja tuntikirjaukset eivät lähde Claudelle.

## Jos tulee virhe

Virheteksti näkyy sivulla punaisena. Palvelimen konsoliin tulostuu rivi
`KysyData: N sarjaa, M tilausta, X ms`, josta näkee, kauanko datan luku kesti.
