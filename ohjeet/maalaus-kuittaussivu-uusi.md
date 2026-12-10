# Maalauksen kuittaussivu (listasta, myös tabletille)

Uusi erillinen sivu `XPages/Maalaus_kuittaus_uusi.xsp`, jolla maalauksessa kuitataan ovia ja
karmeja suoraan listasta ilman viivakoodinlukijaa. **Maalaus_uusi.xsp ei muuttunut**, eikä uutta
sivua ole vielä linkitetty pikakuittaukseen.

Osoite: `https://pronet.edux.fi/tuotannon_template.nsf/Maalaus_kuittaus_uusi.xsp`
(tuotannossa `.../edux/tuotanto.nsf/Maalaus_kuittaus_uusi.xsp`).

## Miten sivu toimii

- **Yläpalkki**: Ovet / Karmit, Robotti / Statiikka, työlistan päivä, sarjahaku (tilausnumero,
  sarjan nimi tai viivakoodi), Päivitä ja Piilota/Näytä valmiit. Alla näkyy viimeisin kuittaus
  (punaisena, jos siinä oli virhe).
- **Sarjakortit**: maalauksen työlistan sarjat samassa järjestyksessä kuin Maalaus_uusi-sivulla
  (myös työpisteen oma raahausjärjestys). Kortissa näkyy sarjan sisältö: ovinumerot "nappeina"
  (vihreä = valmis, keltainen = osittain), valmiina-määrä ja edistymispalkki.
- **Kuittaa sarja valmiiksi** -nappi kuittaa kerralla kaikki sarjan ovet (tai karmit, jos
  Karmit on valittuna). Kysyy varmistuksen.
- **Kortin napautus** avaa sarjan: jokainen ovi omalla rivillään, jossa **✓ Valmis** kuittaa
  rivin valmiiksi (ei varmistusta, jotta kuittaus on nopeaa), **+1** kuittaa yhden kappaleen
  riveillä, joilla on useampi kappale, ja **Peru** peruu yhden kuittauksen (kysyy varmistuksen).
- Oikealla (tabletilla alla) on viimeisimmät kuittaukset, sama lista kuin muilla sivuilla.

Samat säännöt kuin Maalaus_uusi-sivulla: karmit kuitataan aina statiikalla ja koko sarjan
kuittaus on käytössä vain statiikalla. Robotilla kuitataan ovi kerrallaan. Sivu avautuu
oletuksena statiikalle; `?kone=0` avaa robotille ja `?kone=1` statiikalle. Valinnat muistetaan
istunnon ajan.

Listalla näkyvät vain työt, joiden tuotantopolulla on maalaus (kuten sarjan_sisalto-sivulla).
Kynnyksiä ei näytetä.

## Tekninen toteutus

- Kuittaukset tehdään samoilla metodeilla kuin viivakoodikuittauksessa
  (`Toc.kuittaa_koko_sarja_viivakoodilla`, `Toc.kuittaa_yksi_ovi_viivakoodilla`,
  `Toc.peru_yksi_ovi_viivakoodilla`). Viivakoodi haetaan ovihallinnasta, joten loki, sarjan
  valmiusaste ym. päivittyvät kuten ennenkin. Java-koodiin ei tehty muutoksia.
- Sivun logiikka on `Code/ScriptLibraries/tp_uusi.jss`-kirjaston lopussa (funktiot `mk*`).
- Sarjojen sisältö luetaan sivun avautuessa näkymistä `tyotbytilaussarjaid` (tuotanto) sekä
  `(ovetbyOviID)` ja `(tilauksetbyTilausID)` (ovihallinta). Kuittauksen jälkeen luetaan
  uudelleen vain kyseinen sarja, ja sivu päivittyy osittain (ei koko sivun latausta).

## Käyttöönotto

1. Hyväksy PR GitHubissa (**Merge pull request**).
2. GitHub Desktop: **Fetch origin**, sitten **Pull origin**.
3. Domino Designer: valitse tuotannon_templaten ODP-projekti, paina **F5** (Refresh), sitten
   **Team Development > Sync with On-Disk Project** ja **Project > Build**.
4. Testaa templatessa osoitteella yllä: avaa sarja, kuittaa yksi ovi, peru se, kokeile karmeja
   ja koko sarjan kuittausta jollain testisarjalla.
5. Kun toimii, vie tuotantokantaan samaan tapaan kuin muutkin muutokset.

Jos sivu avautuu hitaasti päivinä, joilla työlistassa on paljon sarjoja, kerro, niin sisällön
voi muuttaa latautumaan vasta sarjaa avattaessa.
