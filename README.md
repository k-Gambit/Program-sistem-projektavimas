# FitPlan – sporto treniruočių planuoklis

Java 17 sistema pagal tikslą, pasirengimo lygį, 1–5 pasirinktas savaitės dienas ir 20–60 min. trukmę generuoja savaitės treniruočių planą. Naudojami iš anksto aprašyti šablonai ir 24 pratimų katalogas. 

III etape pridėtas kelių organizacijų REST API (SaaS) su Spring Boot, HTTP Basic autentifikacija, rolėmis, SQLite nustatymais ir Docker Compose. Ankstesnė konsolinė sąsaja išsaugota kaip atskira demonstracinė programa.

## SaaS paleidimas (Windows PowerShell)

Reikalinga paleista Docker Desktop programa su Linux konteineriais ir internetas pirmam atvaizdų bei Maven priklausomybių parsisiuntimui.

Terminale atidarykite **repozitorijos šakninį aplanką**, kuriame yra `docker-compose.yml`:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Pirmoji komanda reikalinga tik pirmą kartą. Vėliau paleisti pakanka `docker compose up --build`.
Jeigu 8080 portas užimtas, pakeiskite `FITPLAN_PORT` faile `.env` (pvz. 8081) ir Postman kintamąjį `baseUrl`.

Patikrinkite: http://localhost:8080/api/ping – turi grąžinti `{"status":"veikia"}`.

Kitame terminale:
```powershell
docker compose ps
docker compose logs fitplan
docker compose stop
```

Nustatymai ir planai laikomi vardiniame Docker tome `fitplan-data`. Po `docker compose down` išlieka. **Nenaudokite `down -v`, jei norite išsaugoti duomenis.**

## Paskyros

Vietinės demonstracinės paskyros; jei pakeisti slaptažodžiai .env faile, naudokite pakeistą reikšmę. Paskyrų slaptažodžiai serveriui perduodami aplinkos kintamaisiais, autentifikacijai serveris sudaro BCrypt maišas.

| Username | Password (.env.example) | Organizacija | Rolė |
|---|---|---|---|
| adminA | AdminA123! | A | ADMIN |
| userA | UserA123! | A | USER |
| adminB | AdminB123! | B | ADMIN |
| userB | UserB123! | B | USER |

Administratorius gali keisti savo organizacijos nustatymus; abi rolės gali generuoti, skaityti ir redaguoti savo organizacijos planus. Jokia rolė negali prieiti prie kitos organizacijos planų. Tai fiksuotos mokomosios paskyros, ne registracijos sistema.

## REST API

Visos užklausos, išskyrus ping, naudoja Postman Authorization → Basic Auth. Serveris organizaciją nustato iš autentifikuotos paskyros.

| Metodas | URL | Paskirtis |
|---|---|---|
| GET | /api/ping | Serverio būklė |
| GET | /api/me | Prisijungęs vartotojas, organizacija, rolė |
| POST | /api/plans | Sugeneruoti ir išsaugoti planą |
| GET | /api/plans | Savo organizacijos planų sąrašas |
| GET | /api/plans/{id} | Atidaryti savo organizacijos planą |
| PUT | /api/plans/{id} | Redaguoti savo organizacijos plano tekstą |
| GET | /api/settings | Savo organizacijos nustatymas |
| PUT | /api/settings | Keisti nustatymą (tik ADMIN) |

POST /api/plans, Body → raw → JSON:
```json
{"goal":"BENDRA","level":"PRADEDANTYSIS","days":[1,3,5],"duration":60}
```
A pradinis VP variantas J (U05), B – I (U06). VP yra pirmos dienos trečias pratimas. Atsakymo laukas `id` – išsaugoto plano ID.

PUT /api/settings:
```json
{"bendraVpJ":false}
```
PUT /api/plans/{id}:
```json
{"planText":"Atnaujintas planas"}
```

## Postman demonstracija

Importuokite `FitPlan_SaaS.postman_collection.json`. Kolekcijos Variables skiltyje, jei reikia, pakeiskite `baseUrl` ir paskyrų slaptažodžius. Vykdykite užklausas eilės tvarka arba Run collection. Pradinės dvi nustatymų užklausos atkuria A=J ir B=I demonstracijai (nepakeičia jau išsaugotų planų). Kolekcija automatiškai įsimena A plano ID.

Laukiama: be Basic Auth – 401; paprastam vartotojui keičiant nustatymą – 403; bandant pasiekti ar keisti svetimą ID – 404; administratorius pakeičia tik savo organizacijos taisyklę; po pakeitimo A → U06, B lieka U06. Vėliau B → U05, A lieka U06. Kiekvienoje užklausoje siunčiami prisijungimo duomenys, sesija nesaugoma.

## Paleidimas be Docker

Konsolinė programa (atskira demonstracinė DB `fitplan.db`) iš `FitPlan` aplanko:

```powershell
.\mvnw.cmd compile exec:java
```

SaaS be Docker: iš `FitPlan` aplanko nustatykite 4 slaptažodžių aplinkos kintamuosius PowerShell:
```powershell
$env:FITPLAN_A_ADMIN_PASSWORD="AdminA123!"
$env:FITPLAN_A_USER_PASSWORD="UserA123!"
$env:FITPLAN_B_ADMIN_PASSWORD="AdminB123!"
$env:FITPLAN_B_USER_PASSWORD="UserB123!"
$env:FITPLAN_DB_PATH="fitplan-saas.db"
.\mvnw.cmd spring-boot:run
```

CLI klientų pasirinkimas nėra autentifikuotas; CLI nustatymai, kaip anksčiau, saugomi atmintyje. SaaS turi atskirą DB ir CLI nėra skirtas darbui su serverio DB.

## Testai

Iš `FitPlan` aplanko, JDK 17 ir interneto ryšys:
```powershell
.\mvnw.cmd clean test
```

Linux / macOS: `bash mvnw clean test`.

8 ankstesni testai + 5 nauji SaaS integraciniai testai (Spring MockMvc su realia Basic autentifikacija, SQLite laikiname kataloge). Testai apima generavimą, kliento nustatymų izoliaciją, svetimo ID skaitymą ir keitimą, roles, autentifikaciją, netinkamą įvestį ir DB nustatymų išlikimą. Docker build taip pat vykdo Maven testus.

**Patikrinimo būsena (2026-12-14):** Docker Compose atvaizdas sėkmingai sukurtas ir Spring Boot serveris paleistas projekto autoriaus kompiuteryje. Autorius patvirtino, kad Postman kolekcijoje visi 22 patikrinimai sėkmingi. Po `docker compose down` ir `docker compose up -d` užklausos grąžino išsaugotus planus ir nustatymą. Dockerfile vykdo `mvn -B clean package` su testais; atskira JUnit rezultatų suvestinė nepateikta. Žr. `FitPlan/quality/REZULTATAI.md`.

## Kodo struktūra

| Klasė | Atsakomybė |
|---|---|
| Main / PlanFormatter | CLI ir bendras plano teksto formatavimas |
| PlanGenerator | Įvesties validacija ir planų generavimas |
| WorkoutTemplates | Savaitės šablonai, J/I taisyklės |
| ExerciseCatalog | Pratimų katalogas |
| ClientSettings / ClientSettingsStore | Nustatymo modelis ir CLI demonstracinė saugykla |
| PlanRepository | SQLite planai, filtravimas pagal client_id |
| saas/SaasApplication | Spring Boot paleidimas, komponentų sujungimas |
| saas/SecurityConfig | Basic Auth, rolės ir organizacija |
| saas/PlanController | REST užklausos, generatoriaus iškvietimas |
| saas/SqliteClientSettingsStore | Ilgalaikis A/B nustatymų saugojimas |

## Dokumentacija

- `FitPlan_I_etapasv2.pdf` – pradinė architektūra ir kokybės atributo kriterijai.
- `FitPlan_III_etapo_architekturos_dokumentas.docx` – galutinė SaaS architektūra ir palyginimas.
- `FitPlan/III_ETAPAS_PROJEKTAVIMAS.md` – moduliarumo demonstracija.
- `FitPlan/quality/REZULTATAI.md` – pakartojamas bandymas ir faktinė būsena.

## Apribojimai

Mokomasis vietinis prototipas, ne viešai diegiama komercinė paslauga. HTTP Basic naudojamas per localhost; viešam diegimui reikėtų HTTPS, saugių paslapčių, registracijos / paskyrų valdymo, atitinkamų apsaugų ir papildomų testų. Organizacijai priklausantys naudotojai dalijasi jos planais. Treniruotės nėra individuali medicininė rekomendacija. AI treniruočių negeneruoja.
