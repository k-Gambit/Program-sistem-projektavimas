# Kokybės atributo bandymas

## Faktinė patikra

Papildant SaaS, iš pradinio ZIP palyginti failai PlanGenerator.java, WorkoutTemplates.java, ExerciseCatalog.java, ClientSettings.java ir ClientSettingsStore.java: identiški baitas į baitą.

Pagrindinis modulis ir nauja SQLite nustatymų saugyklos klasė sukompiliuoti Java 21 kompiliatoriumi su -source 17 -target 17 (Java 17 API apribojimas atskirai nepatikrintas). Nepriklausomas bandymas FitPlanCheck.java įvykdytas sėkmingai. Faktinis konsolės rezultatas:

```
PASS: core A/B, change A only, JEGA/ISTVERME unchanged, formatter
```

Tai patvirtina A/B taisyklių ir generatoriaus moduliarumą, tačiau nėra REST ar SQLite integracinio veikimo įrodymas.

## Pakartojimas

Maven: iš FitPlan aplanko `mvnw.cmd clean test` (Windows) arba `bash mvnw clean test` (Linux). Vykdomi 8 ankstesni ir 5 nauji testai. Pagrindinis papildomas bandymas Linux / macOS su JDK 17:

```sh
mkdir -p target/quality
javac --release 17 -d target/quality src/main/java/lt/fitplan/*.java quality/FitPlanCheck.java
java -cp target/quality FitPlanCheck
```

SaaS demonstravimas – Docker Compose ir Postman kolekcija pagal README. Po A nustatymo pakeitimo galima vykdyti docker compose restart ir nauja auth užklausa patikrinti, kad A nustatymas išliko.

## SaaS patikrinimas (2026-12-14)

Patikrinimas atliktas projekto autoriaus kompiuteryje, Windows aplinkoje naudojant Docker Desktop ir Postman. Rezultatai pagrįsti autoriaus pateiktais terminalo ir Postman vaizdais bei pranešimu apie kolekcijos rezultatą.

| Bandymas | Rezultatas |
|---|---|
| `docker compose up --build` | Atvaizdas sukurtas; Spring Boot sėkmingai paleistas 8080 porte |
| `docker compose ps` | FitPlan konteinerio būsena Up |
| Postman kolekcija | Autoriaus patvirtinimu 22 iš 22 patikrinimų sėkmingi |
| `docker compose down` ir `docker compose up -d` | Konteineris pašalintas ir iš naujo paleistas, nepašalinus tomo |
| GET /api/plans (userA) po pakartotinio paleidimo | 200 OK; išlikę A organizacijos planai, tarp parodytų ID yra 1, 3, 5 ir 7 |
| GET /api/settings (userA) po pakartotinio paleidimo | 200 OK; išlikęs nustatymas `bendraVpJ=false` |

Docker atvaizdo kūrimo etape vykdoma Maven komanda `mvn -B clean package`, kuri apima automatinius testus. Atvaizdas sėkmingai sukurtas, tačiau atskira JUnit testų skaičiaus ir rezultatų suvestinė nepateikta. Ją galima gauti vykdant `mvnw.cmd clean test` iš FitPlan aplanko.

Išvada: patikrintas vietinis SaaS paleidimas, HTTP funkcionalumas ir duomenų išlikimas po konteinerio atkūrimo. Pagrindinio Java modulio moduliarumo bandymas taip pat sėkmingas.
