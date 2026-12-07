# API-avaimet Asetus-dokumentteihin

Maxtech-, Unifaun- ja Dropbox-avaimet eivät enää ole koodissa. Koodi lukee ne
Asetus-dokumenteista samalla tavalla kuin MySQL-tunnukset (`mysql_...`).
Dokumentit on suojattu Lukijat-kentällä, joten tavallinen käyttäjä ei näe niitä.

Tee vaiheet ensin **template-kannoissa**, testaa, ja päivitä sitten tuotantokantojen design.
Asetus-dokumentit (vaihe 3) luodaan **jokaiseen kantaan erikseen**, myös tuotantokantoihin,
koska design-päivitys ei kopioi dokumentteja.

## 1. Hae muutokset koneelle

1. Hyväksy (merge) PR GitHubissa: avaa PR, paina **Merge pull request** ja **Confirm merge**.
2. GitHub Desktopissa: valitse `main`-haara ja paina **Fetch origin**, sitten **Pull origin**.
3. Domino Designerissa kummassakin kannassa (tuotannon_template ja Liitehallinta_template):
   klikkaa kantaa hiiren oikealla, **Team Development > Sync with On-Disk Project**.

Jos synkronointi ei onnistu, voit tehdä muutokset käsin: kopioi tiedostojen sisältö
GitHubista Designeriin (Code > Java > uusi Java-luokka samalla nimellä).

Muuttuneet ja uudet tiedostot:

| Kanta | Tiedosto | Mitä |
|---|---|---|
| tuotanto | `Code/Java/fi/edux/Asetukset.java` | Uusi: lukee asetukset |
| tuotanto | `Code/Java/fi/edux/Maxtech.java` | Lukee avaimen asetuksesta |
| tuotanto | `XPages/asetukset_testi.xsp` | Uusi testisivu |
| liitehallinta | `Code/Java/fi/edux/Asetukset.java` | Uusi: lukee asetukset |
| liitehallinta | `Code/Java/fi/edux/Unifaun.java` | Lukee avaimen asetuksesta |
| liitehallinta | `Code/Java/fi/edux/DropboxTallennus.java` | Uusi: tallentaa kuvan Dropboxiin palvelimelta |
| liitehallinta | `XPages/draw_on_image.xsp` | Tallennus palvelimen kautta, ei avainta selaimessa |
| liitehallinta | `Code/ScriptLibraries/draw_on_image.js` | Tyhjennetty (ei käytössä) |
| liitehallinta | `XPages/asetukset_testi.xsp` | Uusi testisivu |

## 2. Laajenna Lukijat-kentän kaava (Asetus-lomake, molemmat kannat)

Designerissa: **Forms > Asetus > kenttä Lukijat**. Korvaa nykyinen kaava tällä:

```
@If(@Begins(@LowerCase(Avain); "mysql_" : "maxtech_" : "unifaun_" : "dropbox_");
    "[Admin]" : "LocalDomainServers" : "Sentatel/Edux";
    "")
```

Tallenna lomake. Kenttä on jo tyyppiä Readers ja Computed, niitä ei tarvitse muuttaa.

## 3. Luo Asetus-dokumentit

Avaa Asetus-lomake ja luo yksi dokumentti per rivi. Kirjoita **Avain** täsmälleen näin
ja **Arvo**-kenttään oikea avain (se, joka on nyt vain NSF:n vanhassa koodissa tai
palveluntarjoajan hallintasivulla).

**tuotanto-kanta:**

| Avain | Arvo |
|---|---|
| `maxtech_api_key` | Maxtechin public API key |

**liitehallinta-kanta:**

| Avain | Arvo |
|---|---|
| `unifaun_api_key` | Unifaunin avain (vanhassa koodissa kaksoispistettä **ennen** oleva osa) |
| `unifaun_api_secret` | Unifaunin salaisuus (kaksoispisteen **jälkeen** oleva osa) |
| `dropbox_token` | Dropboxin access token |
| `dropbox_kansio` | (valinnainen) kansio Dropboxissa, esim. `/tyolaput`. Ilman tätä kuvat menevät juureen. |

Dropboxissa on uudempi tapa, jossa avain ei vanhene. Jos haluat käyttää sitä,
luo `dropbox_token`-dokumentin sijaan nämä kolme (Dropboxin App Console):
`dropbox_app_key`, `dropbox_app_secret`, `dropbox_refresh_token`.

Tallennuksen jälkeen tarkista dokumentin ominaisuuksista (Document Properties,
avainkuvake-välilehti), että Lukijat-kenttään tuli `[Admin]`, `LocalDomainServers`
ja `Sentatel/Edux`. Jos dokumentti katoaa näkyvistä, kaikki on kunnossa: et itse ole lukijana.
Jos haluat itse nähdä dokumentit, varmista, että sinulla on ACL:ssä rooli `[Admin]`.

## 4. Testaa

1. Avaa selaimessa `.../tuotannon_template.nsf/asetukset_testi.xsp` ja paina **Tarkista avaimet**.
   Rivillä pitää lukea `maxtech_api_key: OK (.. merkkiä)`.
2. Avaa `.../Liitehallinta_template.nsf/asetukset_testi.xsp`. Unifaunin ja käyttämäsi
   Dropbox-avainten pitää olla OK. Käyttämättömät (esim. `dropbox_refresh_token`) saavat olla PUUTTUU.
3. Testaa varsinaiset toiminnot: Maxtech-sivu (esim. `maxtech_testi.xsp`), Unifaun-rahtikirja ja
   `draw_on_image.xsp` (piirrä, paina Tallenna, kuvan pitää ilmestyä Dropboxiin).
4. Testaa myös tavallisena käyttäjänä (ei Admin), että sivut toimivat.

Jos avainta vaihdetaan myöhemmin, uusi arvo tulee käyttöön viimeistään 10 minuutin päästä
(tai heti, kun avaat testisivun ja painat Tarkista avaimet).

## 5. Päivitä tuotantoon

1. Luo samat Asetus-dokumentit tuotantokantoihin (vaihe 3).
2. Päivitä tuotantokantojen design templatesta (Application > Refresh Design).
3. Testaa kuten vaiheessa 4.

## 6. Vaihda vanhat avaimet

Vanhat avaimet ovat olleet koodissa, ja Dropbox-avain on näkynyt jokaiselle, joka on
avannut draw_on_image-sivun selaimessa. Kun uusi versio toimii, luo palveluissa uudet
avaimet (Dropbox, Unifaun, Maxtech), päivitä ne Asetus-dokumentteihin ja poista vanhat.
