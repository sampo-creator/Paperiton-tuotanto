# Kysy tuotannolta, vaihe 1: Claude-yhteys

Tässä vaiheessa testataan, että tuotantokannan palvelin saa yhteyden Clauden rajapintaan
ja että avain, tasot, kuukausiraja ja loki toimivat. Hakufunktiot ja varsinainen
kysymyssivu tulevat vaiheessa 2.

Sivu tehdään **tuotanto-kantaan** (tuotannon_template), koska siellä on jo [JOHTO]-rooli
ja suurin osa kysyttävästä datasta. Liitehallinnassa [JOHTO]-roolia ei ole.

## 1. Anthropic Console ja API-avain

1. Kirjaudu osoitteessa https://platform.claude.com (Anthropic Console) tai luo tili yrityksen nimiin.
2. Lisää maksutapa: **Settings > Billing**.
3. Luo oma työtila, esim. "Domino": **Settings > Workspaces > Create workspace**.
   Aseta työtilalle kuukausikatto (Spend limit), esim. 10 $.
4. Luo API-avain sille työtilalle: **Settings > API keys > Create key**. Kopioi avain talteen,
   se näytetään vain kerran.

## 2. Hae muutokset koneelle

1. Hyväksy PR GitHubissa (**Merge pull request**).
2. GitHub Desktop: **Fetch origin**, sitten **Pull origin**.
3. Domino Designer: valitse tuotannon_templaten ODP-projekti, paina **F5** (Refresh),
   sitten **Team Development > Sync with On-Disk Project**.

Uudet tiedostot:

| Tiedosto | Mitä |
|---|---|
| `tuotanto/Code/Java/fi/edux/Claude.java` | Yhteys Claudeen, tasot, kuukausiraja, loki |
| `tuotanto/XPages/claude_testi.xsp` | Testisivu, vain [JOHTO]-roolille |

## 3. Lisää `claude_` Asetus-lomakkeen Lukijat-kaavaan

Designerissa: **Forms > Asetus > kenttä Lukijat**. Lisää kaavaan `"claude_"`, esim.:

```
@If(@Begins(@LowerCase(Avain); "mysql_" : "maxtech_" : "unifaun_" : "dropbox_" : "claude_");
    "[Admin]" : "LocalDomainServers" : "Sentatel/Edux";
    "")
```

## 4. Luo Asetus-dokumentit tuotannon_templateen

| Avain | Arvo | Pakollinen |
|---|---|---|
| `claude_api_key` | Consolesta kopioitu avain | kyllä |
| `claude_kuukausiraja` | esim. `10` (dollareina) | ei, oletus 10 |

Lisäksi voi halutessaan vaihtaa tason mallin ilman koodimuutosta:
`claude_malli_nopea`, `claude_malli_tarkka`, `claude_malli_paras`
(oletukset `claude-haiku-5-5`, `claude-sonnet-5-5`, `claude-opus-5-5`).

## 5. Testaa

1. Avaa `.../tuotannon_template.nsf/claude_testi.xsp` käyttäjällä, jolla on [JOHTO]-rooli.
2. Sivun yläosassa pitää lukea `claude_api_key: OK (... merkkiä)` ja kuukauden käyttö.
3. Valitse taso **Nopea** ja paina **Kysy**. Vastaus tulee muutamassa sekunnissa,
   ja sen alla näkyy malli, tokenit ja hinta (Haikulla alle 0,001 $).
4. Kokeile myös **Tarkka** ja **Paras**.
5. Avaa kanta Notesissa: jokaisesta kysymyksestä syntyi `KysyLoki`-dokumentti
   (Form = KysyLoki). Näkymää niille ei vielä ole; se tulee vaiheessa 2.

## Jos tulee virhe

| Virhe | Syy |
|---|---|
| `Asetus puuttuu ... claude_api_key` | Dokumenttia ei ole, Arvo on tyhjä tai XPagesin allekirjoittaja ei ole Lukijat-kentässä |
| `UnknownHostException` tai `connect timed out` | Palvelin ei pääse osoitteeseen api.anthropic.com:443. Palomuuri tai välityspalvelin pitää avata |
| `SSLHandshakeException` | Palvelimen Java ei luota Anthropicin varmenteeseen. Kerro virheteksti, niin selvitetään |
| `401 authentication_error` | Avain on väärin kopioitu tai poistettu |
| `400 ... credit balance` | Consolessa ei ole maksutapaa tai saldoa |
| `404 not_found_error ... model` | Mallin nimi on väärin `claude_malli_*`-asetuksessa |
| `Kuukauden raja ... on käytetty` | Nosta `claude_kuukausiraja` |

Java-konsolissa (palvelimen konsoli) näkyy `Claude.kirjaa_loki: ...`, jos lokin tallennus epäonnistuu.
