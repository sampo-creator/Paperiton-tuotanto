# Uusi pikakuittaus ja uudet työpistesivut

Pikakuittauksesta on tehty uusi versio, joka täyttää koko näytön, ja jokaiselle työpisteelle
on tehty oma uusi sivu samaan tapaan kuin `Maalaus_uusi.xsp`. **Vanhoja sivuja ei ole muutettu**:
`pikakuittaus.xsp` ja `Tyopiste_cacheton*.xsp` toimivat kuten ennenkin, joten siirtymän voi
tehdä työpiste kerrallaan.

## Mitä tuli

| Tiedosto | Mitä |
|---|---|
| `XPages/pikakuittaus_uusi.xsp` | Uusi pikakuittaus. Sama sarakejako ja värit kuin vanhassa, napit täyttävät näytön. |
| `XPages/Tyopiste_uusi_runko.xsp` | Uusien työpistesivujen yhteinen runko (liitetään sivuille xp:includella), ulkoasu sama kuin Maalaus_uusi-sivulla. Ei avata suoraan. |
| `Code/ScriptLibraries/tp_uusi.jss` | Yhteiset funktiot: sivujen alustus ja pikakuittauksen nappien osoitteet. |
| `XPages/Tyopiste_uusi_*.xsp` | Oma sivu jokaiselle työpisteelle (lista alla). |
| `XPages/Tyopiste_uusi.xsp` | Yleinen sivu työpisteille, joilla ei vielä ole omaa sivua. |

### Työpistesivut

| Sivu | Työpiste | Erityistä (sama kuin vanhalla sivulla) |
|---|---|---|
| `Tyopiste_uusi_cnc.xsp` | CNC | Kenttä koneille Albert 1, Albert 2, SCM |
| `Tyopiste_uusi_heloitus.xsp` | Heloitus | Kentät ovi/karmi/kynnys, koko sarjan kuittaus, palautusvaiheiden tarkistus |
| `Tyopiste_uusi_katkonta.xsp` | Katkonta | Kuten heloitus |
| `Tyopiste_uusi_kokoonpano.xsp?kone=0..3` | Kokoonpano | Linja valitaan kone-parametrilla, POA-ovilla kaksilehtisten määrä |
| `Tyopiste_uusi_vastaanotto_lasit.xsp` | Materiaalin vastaanotto (lasit) | Koko sarjan kuittaus |
| `Tyopiste_uusi_vastaanotto_lasikehat.xsp` | Materiaalin vastaanotto (lasikehät) | Koko sarjan kuittaus |
| `Tyopiste_uusi_vastaanotto_alumiinit.xsp` | Materiaalin vastaanotto (alumiinit) | Koko sarjan kuittaus |
| `Tyopiste_uusi_vastaanotto_karmit.xsp` | Materiaalin vastaanotto (karmit) | Karmikuittaus, koko sarjan kuittaus |
| `Tyopiste_uusi_levysahaus.xsp` | Levy- ja eristesahaus | Koko sarjan kuittaus |
| `Tyopiste_uusi_prassi.xsp` | Prässi | Koko sarjan kuittaus |
| `Tyopiste_uusi_kasiruisku.xsp` | Maalaus käsiruisku | Koko sarjan kuittaus |
| `Tyopiste_uusi_ruiskuautomaatti.xsp` | Maalaus ruiskuautomaatti | Koko sarjan kuittaus |

Maalauslinjalle käytetään jo olemassa olevaa `Maalaus_uusi.xsp`-sivua. Höylä
(`hoylantyolista.xsp`) ja pakkaus (`lavakuittaus.xsp`) ovat omanlaisiaan sivuja, joten uusi
pikakuittaus vie niille kuten ennenkin.

Jokaisella uudella työpistesivulla on samat osat kuin Maalaus_uusi-sivulla: työlista (oma
järjestys raahaamalla), tänään tehdyt ja edellisen työpisteen työt, kuittaus (kuittaus /
koko sarja / peruutus / palautus), viimeisimmät kuittaukset, tilanne-mittarit ja avoimet
palautukset kommentteineen.

## Käyttöönotto

1. Hyväksy PR GitHubissa (**Merge pull request**).
2. GitHub Desktop: **Fetch origin**, sitten **Pull origin**.
3. Domino Designer: valitse tuotannon_templaten ODP-projekti, paina **F5** (Refresh),
   sitten **Team Development > Sync with On-Disk Project**. Rakenna projekti (**Project > Build**).
4. Testaa templatessa: `https://pronet.edux.fi/tuotannon_template.nsf/pikakuittaus_uusi.xsp`
   ja sieltä muutama työpiste (esim. CNC, heloitus, kokoonpanon linja, prässi).
5. Kun toimii, vie muutokset tuotantokantaan samaan tapaan kuin muutkin muutokset.
6. Vaihda työpisteiden koneiden kirjanmerkit / aloitussivut uusiin sivuihin sitä mukaa kuin
   haluat ottaa ne käyttöön. Vanhat sivut voi poistaa myöhemmin, kun uusia on käytetty.

## Uuden työpisteen oman sivun lisääminen

Työpisteet, joilla ei ole omaa sivua (esim. karmityöpisteet), aukeavat yleiselle sivulle
`Tyopiste_uusi.xsp?tyopisteid=...`. Oman sivun saa näin:

1. Kopioi esim. `Tyopiste_uusi_prassi.xsp` uudelle nimelle ja vaihda siihen työpisteen ID
   (ja tarvittaessa asetukset, ks. `tpAlusta` kirjastossa `tp_uusi.jss`).
2. Lisää ID ja sivun nimi `tp_uusi.jss`:n `TP_SIVUT`-listaan, niin uusi pikakuittaus vie sille.

## Huomioita

- Viimeksi käytetty kuittauskenttä saa kursorin automaattisesti (kuten vanhoilla sivuilla).
- Maalaus_uusi-sivun "Edellisellä työpisteellä tehdyt" -linkissä oli virhe (sarjan sisältöön
  välitettiin työpisteeksi sarjan ID). Uusilla sivuilla se on korjattu; Maalaus_uusi-sivuun
  ei koskettu.
- Yhteinen runko oli ensin custom control `cc_tp_uusi`, mutta Designer ei tunnistanut
  GitHubin kautta tullutta custom controlia ("unknown tag xc:cc_tp_uusi"). Runko on nyt
  tavallinen XPage `Tyopiste_uusi_runko.xsp`, joka liitetään `xp:include`-komponentilla.
  Jos `cc_tp_uusi` jää vielä Designerin Custom Controls -listaan synkkauksen jälkeen, sen voi poistaa.
