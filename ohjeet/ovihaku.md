# Ovihaku (tuotannon_template)

Sivu `Ovihaku.xsp` näyttää kaiken, mitä yhdestä ovesta, tilauksesta tai sarjasta on tallessa. Sivu vain lukee tietoja, se ei muuta mitään.

## Haku

Kirjoita hakukenttään ja paina Enter tai Hae:

| Haku | Tulos |
|---|---|
| `12345` | tilaus ja sen kaikki ovet |
| `12345/3` | tilauksen 12345 rivin 3 ovi |
| oven viivakoodi | ovi (viivakoodinlukija toimii suoraan) |
| sarjan nimi tai sen alku | sarja ja sen ovet |

Linkin voi jakaa: `Ovihaku.xsp?haku=12345/3`.

## Mitä oven sivulla näkyy

- **Tila ja valmistumisarvio**: valmis, kun tilaus on Valmis/Toimitettu, kaikki ovet ovat lavalla tai kaikki vaiheet on kuitattu. Muuten arvio on myöhäisin avoimen vaiheen suunniteltu päivä (Tyo-dokumentin Vahvistukset, jotka siirtyvät sarjan mukana). Jos töitä ei vielä ole, arvio tulee sarjan lukitusta tuotantoviikosta tai tilauksen luvatusta viikosta / toimitusviikosta. Punainen = joku avoin vaihe on jo suunnitellusta päivästä myöhässä.
- **Aikataulu**: tilauksen tila, toimitus- ja luvattu viikko, sakkokohde, sarja ja tuotantoviikko.
- **Tuotannon vaiheet**: oven, karmin ja kynnyksen jokainen vaihe: suunniteltu päivä, aloitus, kuittaus, kuittaaja ja kone.
- **Materiaalit**: Työlaput viikko -sivun tilattu-merkit (kuka tilasi ja milloin) sekä tuotantopolun vastaanottovaiheet.
- **Tabletin kuittaukset**: karmilistan ja tabletin työlapun kuittaukset sekä linkki oven työlappuun.
- **Pakkaus ja lähetys**: lavat, joilla ovi on.
- **Reklamaatiot ja palautukset**, **kommentit**, **varusteet** sekä avattavina **kaikki oven ja tilauksen kentät** (valintatunnukset näytetään niminä).

## Asetus

Tilattu-merkit ja tabletin kuittaukset ovat liitehallinnassa. Sivu avaa oletuksena `Edux_liitehallinta.nsf`:n. Testikannassa lisää Asetus-dokumentti:

- Avain: `liitehallinta_polku`
- Arvo: liitehallinnan testikannan tiedostopolku, esim. `Liitehallinta_template.nsf`

Arvo ei ole salainen, joten Lukijat-kenttää ei tarvita. Muutos näkyy viimeistään 10 minuutin päästä.
