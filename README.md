# FitPlan – sporto treniruočių planuoklis

## Projekto aprašymas

FitPlan – Java 17 konsolinė programa, kuri pagal naudotojo pasirinktus parametrus automatiškai sudaro ir išsaugo savaitės treniruočių planus.

Naudotojas gali pasirinkti:

- Treniruočių tikslą: jėga, ištvermė arba bendra fizinė forma.
- Pasirengimo lygį: pradedantysis arba vidutinis.
- Nuo 1 iki 5 treniruočių dienų per savaitę.
- Treniruotės trukmę nuo 20 iki 60 minučių.

Sistema naudoja taisyklėmis pagrįstą algoritmą ir 24 pratimų katalogą.

## Naudojamos technologijos

- Java 17
- Maven (Maven Wrapper)
- JUnit 5
- SQLite ir JDBC

## Projekto struktūra

Pagrindinis kodas: `FitPlan/src/main/java/lt/fitplan/`

| Klasė | Paskirtis |
|---|---|
| `Main` | Konsolinė naudotojo sąsaja ir meniu |
| `PlanGenerator` | Treniruočių plano generavimas |
| `WorkoutTemplates` | Treniruočių šablonai ir pratimų variantų taisyklės |
| `ExerciseCatalog` | 24 pratimų katalogas |
| `ClientSettings` | Individualūs kliento treniruočių nustatymai |
| `ClientSettingsStore` | A ir B klientų nustatymų saugojimas |
| `PlanRepository` | Planų saugojimas SQLite duomenų bazėje |
| `PlanRequest`, `Workout`, `WorkoutPlan`, `Exercise` | Duomenų modeliai |

Automatiniai testai: `FitPlan/src/test/java/lt/`

## Programos paleidimas

Reikalingas JDK 17 ir interneto ryšys pirmą kartą atsisiunčiant Maven priklausomybes.

Atidarykite terminalą projekto repozitorijos aplanke ir vykdykite:

```powershell
cd FitPlan
.\mvnw.cmd exec:java
```

Programa automatiškai sukuria `fitplan.db` duomenų bazę, jeigu jos dar nėra.

## Automatiniai testai

Paleidimas iš `FitPlan` aplanko:

```powershell
.\mvnw.cmd clean test
```

Įgyvendinti **8 JUnit 5 testai**:

- 3 treniruočių generatoriaus veikimo testai.
- 1 moduliarumo regresinis testas.
- 1 klientų planų izoliavimo testas.
- 3 individualių klientų nustatymų testai.

Paskutinio vietinio testavimo rezultatas: **8 testai sėkmingi, 0 klaidų (`BUILD SUCCESS`)**.

## III etapo funkcionalumas

Įgyvendinti individualūs klientų A ir B treniruočių nustatymai.

Kiekvienas klientas per konsolinio meniu 5 punktą gali pakeisti BENDRA tikslo VP (vertikalaus spaudimo) grupės pratimo variantą:

- **J** – U05 („Dumbbell Shoulder Press“).
- **I** – U06 („Resistance Band Shoulder Press“).

Klientų nustatymai veikia nepriklausomai. Abiem klientams naudojamas tas pats `PlanGenerator`, tačiau skirtingi nustatymai gali lemti skirtingus pratimus.

Nustatymai saugomi programos atmintyje ir iš naujo paleidus programą grąžinami į pradines reikšmes.

## Klientų planų saugojimas

Demonstracijai naudojami klientai A ir B.

Planai išsaugomi SQLite lentelėje `plans`, kurios laukai yra `plan_id`, `client_id` ir `plan_text`.

Skaitymo bei keitimo operacijose naudojamas `client_id`, todėl pasirinkus klientą B negalima pasiekti klientui A priskirto plano per programos numatytas operacijas.

Klientų pasirinkimas yra demonstracinis – autentifikacija ir naudotojų rolės neįgyvendintos.

## Demonstravimo pavyzdys

1. Paleiskite programą ir pasirinkite klientą A.
2. Generuokite planą: BENDRA, PRADEDANTYSIS, dienos 1, 3, 5, trukmė 60 min.
3. Per meniu 5 punktą pakeiskite kliento A VP variantą iš J į I.
4. Pakartotinai sugeneruokite planą ir patikrinkite, kad vietoj U05 parenkamas U06.
5. Pasirinkite klientą B ir patikrinkite, kad jo nustatymas nepasikeitė.
6. Paleiskite automatinius testus.

## Dokumentacija

- I etapo projektavimo dokumentas: `FitPlan_I_etapasv2.pdf`
- III etapo architektūros dokumentas: `FitPlan_III_etapo_architekturos_dokumentas.docx`
- III etapo projektavimo demonstracija: `FitPlan/III_ETAPAS_PROJEKTAVIMAS.md`

## Apribojimai

FitPlan yra mokomasis prototipas. Programa neteikia individualių medicininių rekomendacijų ir neskaičiuoja tikslios treniruočių trukmės.

Treniruočių planai generuojami be AI. REST API, autentifikacija, naudotojų rolės ir Docker paleidimas neįgyvendinti.

SQLite duomenų bazė kuriama lokaliai ir nėra skirta įkelti į GitHub repozitoriją.