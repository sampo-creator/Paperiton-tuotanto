# Työpisteiden linjat kuormituksessa (maalaus ja CNC)

Työpisteiden kuormitussivulla (`XPages/Tyopistejarjestys.xsp`) maalaus ja CNC näytetään nyt
linjoittain omina työpisteinään:

- **Maalaus**: Maalauslinja statiikka, Maalauslinja robotti
- **CNC**: SCM, Albert 1, Albert 2

Sama jako näkyy kuormittajan etusivun työpistevalinnassa (`Kuormittaja.xsp`), koska se käyttää
samaa työpistelistaa.

## Miten sarja päätyy linjalle

Työlistoissa maalaus ja CNC ovat edelleen yksi työpiste, eikä tilauksissa ole tietoa koneesta.
Siksi linja valitaan kuormitussivulla:

- Jokainen sarja kuuluu aluksi **oletuslinjalle**: maalauksessa statiikka, CNC:llä SCM.
- Rivin lopussa on napit muille linjoille (esim. **→ Robotti**, **→ Albert 1**; puhelimella
  lyhyesti →R, →A1). Napin painallus siirtää sarjan sille linjalle valittuna päivänä.
- Siirto on päiväkohtainen. Jos sarja siirtyy toiselle päivälle, se on siellä taas oletuslinjalla.
- Rivien yläpuolella näkyy linjan kuorma: sarjojen ja kappaleiden määrä valitulle päivälle.

## Järjestys

Linjan järjestystä muutetaan kuten ennenkin (raahaus tai nuolet). Järjestys tallentuu työpisteen
yhteiseen järjestykseen niin, että muiden linjojen sarjat pysyvät paikoillaan. Maalauksen ja
CNC:n työpistesivut näyttävät siis saman järjestyksen kuin kuormitussivu, mutta yhtenä listana
(työpistesivuja ei muutettu).

"Palauta yleinen järjestys" poistaa koko työpisteen oman järjestyksen (kaikki linjat), mutta
linjajako säilyy.

## Tallennus

Ei uusia näkymiä tai lomakkeita. Linjajako tallennetaan samaan näkymään `tyopistejarjestykset`
(lomake `tyopistejarjestys`) dokumentteihin, joiden avain on `pvm@TYOPISTEID-jako-linja`,
esim. `18.12.2026@C1904AEA353AC2BCC22584D5002F11EA-jako-robotti`. Kenttä `jarjestys` sisältää
linjalle siirretyt sarjat. Oletuslinjalle ei tallenneta mitään.

Linjat ja oletuslinja määritellään luokassa `fi.edux.Tyopistejarjestys` (taulukko `LINJAT`).
Oletuslinja on listan ensimmäinen; uuden linjan tai jaetun työpisteen voi lisätä samaan tauluun.

## Käyttöönotto

1. Synkkaa Designerissa (Team Development > Sync with On-Disk Project) template-kantaan.
2. Testaa template-kannassa: Kuormittaja > Työpisteiden kuormitus > Maalauslinja robotti / Albert 1.
3. Päivitä tuotantokantoihin.
