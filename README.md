# IlmanlaatuApp

Android-sovellus, joka hakee OpenAQ-mittausdataa aiemmin tehdystä REST API -sovelluksesta.

Sovellus on tehty Android Studiolla Kotlinilla ja Jetpack Composella.

## Käyttö

Käynnistä ensin REST API:

```powershell
cd "C:\Users\ellii\Documents\OPISKELU 2\Codex\2026-05-29\teht-v-t-m-teht-v\openaq-api"
.\.venv\Scripts\python.exe -m uvicorn src.main:app --reload
```

Android-emulaattori käyttää API-osoitetta:

```text
http://10.0.2.2:8000/
```

## Sovelluksen toiminta

Sovellus näyttää New Yorkin Queens College -mittauspaikan PM2.5-ilmanlaatudataa.

Käyttäjä valitsee päivämäärän kalenterista ja hakee mittaukset valitulle päivälle.

Tietokannassa on dataa tammikuulta 2024.
