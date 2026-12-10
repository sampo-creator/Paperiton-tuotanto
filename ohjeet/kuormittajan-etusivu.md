# Kuormittajan etusivu (puhelimelle)

Uusi sivu `XPages/Kuormittaja.xsp`. Tuotannon kuormittajan oma etusivu, joka on tehty puhelimelle
(toimii myös tabletilla ja koneella). Vanhoja sivuja ei korvattu.

Osoite: `https://pronet.edux.fi/tuotannon_template.nsf/Kuormittaja.xsp`
(tuotannossa `.../edux/tuotanto.nsf/Kuormittaja.xsp`). Kannattaa lisätä puhelimen kotinäytölle
(Safari/Chrome: Jaa > Lisää kotivalikkoon).

## Sisältö

- **Päätoiminnot (isot laatat)**: Päiväkuormitus (`Paivakuormitus_mobiili.xsp`), Työpisteiden
  kuormitus (`Tyopistejarjestys.xsp`), Sarjoitus (`Sarjasuunnittelu.xsp`) ja Työlaput
  (`pikakuittaus_uusi.xsp`, uudet työpistesivut).
- **Avaa työpisteen kuormitus**: valitse työpiste listasta, niin `Tyopistejarjestys.xsp` avautuu
  suoraan sille. Puhelin muistaa viimeksi valitun työpisteen.
- **Suunnittelu**: Viikkokuormitus (`Kuormitus.xsp`), Kapasiteetit, Tilauskanta, Tuotantotilanne,
  päiväkuormituksen työpöytäversio.
- **Seuranta**: Päivittäisraportointi (`Tyopisteseuranta4.xsp`), Kuittaukset, Tavoitteet,
  Reklamaatiot, Kysy tuotannolta (näkyy vain [JOHTO]-roolille).
- **Työpisteet**: Maalauksen kuittaus (uusi), Maalauslinja, Höylän työlista, Lavakuittaus, vanha
  pikakuittaus.
- **Muut**: Tulosteet, Työntekijät, vanha Tuotanto-etusivu.

Linkit ovat tavallisia linkkejä, joten sivu aukeaa nopeasti. Ainoa palvelinhaku on työpistelista.

Paluulinkki etusivulle lisättiin myös päiväkuormituksen puhelinversioon (‹ Etusivu) ja
työpisteiden järjestyssivulle (‹ Kuormittajan etusivu).

## Linkkien muokkaus

Linkit ovat sivun lähdekoodissa tavallisina `<a href="...">`-riveinä osioittain. Uuden linkin voi
lisätä kopioimalla rivin ja vaihtamalla sivun nimen ja tekstit.

## Kuormittajan navigaatio

`XPages/Kuormittaja_navi.xsp` on kuormittajan oma yläpalkki tavallisen navbarin tilalle:
ylärivillä paluu etusivulle ja uloskirjautuminen, alla vaakasuunnassa vieritettävät välilehdet
(Päiväkuormitus, Työpisteet, Sarjoitus, Työlaput, Viikkokuormitus, Kapasiteetit). Avoinna oleva
sivu näkyy vihreänä. Käytössä sivulla `Tyopistejarjestys.xsp`. Muille sivuille sen saa
korvaamalla `<xc:navbar>`-rivin rivillä:

    <xp:include pageName="/Kuormittaja_navi.xsp" id="ko_navi"></xp:include>
