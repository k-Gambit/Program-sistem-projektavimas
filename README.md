FitPlan – sporto treniruočių planuoklis

Projekto aprašymas

FitPlan – Java 17 konsolinė programa, kuri automatiškai generuoja savaitės treniruočių planus pagal naudotojo pasirinktus parametrus.

Sistema leidžia pasirinkti:

Treniruočių tikslą: jėga, ištvermė arba bendra fizinė forma.

Pasirengimo lygį: pradedantysis arba vidutinis.

Nuo 1 iki 5 treniruočių dienų per savaitę.

Vienos treniruotės trukmę nuo 20 iki 60 minučių.

Sistema naudoja deterministines taisykles ir 24 pratimų katalogą. Vienoda įvestis ir tas pats katalogas visada duoda vienodą rezultatą.

Naudojamos technologijos

Java 17

Maven 3.9.16 (per Maven Wrapper)

JUnit 5

SQLite JDBC

SQLite duomenų bazė

Projekto struktūra

Pagrindinis programos kodas yra FitPlan/src/main/java/lt/fitplan/.

Main.java – konsolinė naudotojo sąsaja.

Exercise.java – pratimo duomenų modelis.

ExerciseCatalog.java – 24 pratimų katalogas.

WorkoutTemplates.java – savaitės ir judesių grupių šablonai.

PlanGenerator.java – pagrindinė treniruočių generavimo logika.

PlanRequest.java – įvesties duomenų modelis.

Workout.java – vienos treniruotės modelis.

WorkoutPlan.java – savaitės plano modelis.

PlanRepository.java – planų saugojimas SQLite duomenų bazėje.

Automatiniai testai yra FitPlan/src/test/java/lt/fitplan/.

Reikalingi įrankiai

Įdiegtas JDK 17 (naudojamas Oracle JDK).

Interneto ryšys pirmą kartą atsisiunčiant Maven ir priklausomybes.

IntelliJ IDEA (nebūtina – projektas veikia ir iš terminalo).

Maven atskirai diegti nereikia, nes projekte yra Maven Wrapper.

Programos paleidimas

Atsisiųskite arba klonuokite projekto GitHub repozitoriją.

Atidarykite terminalą pagrindiniame repozitorijos aplanke.

Pereikite į programos aplanką:

cd FitPlan

Paleiskite programą Windows aplinkoje:

.\mvnw.cmd exec:java

Programa sukurs SQLite duomenų bazę fitplan.db darbiniame aplanke, jeigu jos dar nėra.

Papildomų API raktų ar prisijungimo duomenų nereikia.

Automatiniai testai

Windows terminale, būdami FitPlan aplanke, vykdykite:

.\mvnw.cmd test

Įgyvendinti keturi JUnit 5 testai:

Įprastas trijų dienų treniruočių plano generavimas.

Ribinis penkių dienų treniruočių plano generavimas.

Netinkamos įvesties apdorojimas.

Dviejų klientų duomenų izoliavimas.

Visi keturi testai turi būti sėkmingi.

Pavyzdiniai įvesties duomenys

Tikslas: 3 – bendra fizinė forma.

Lygis: 1 – pradedantysis.

Treniruočių dienos: 1,3,5.

Trukmė: 60.

Laukiamas rezultatas – trys treniruotės: UPPER_A, LOWER_A, FULL_B, kiekvienoje po šešis pratimus, 2 serijos po 8–12 pakartojimų.

Klientų duomenų atskyrimas

Demonstracijai naudojami du iš anksto apibrėžti klientai: A ir B.

Kiekvienas klientas gali generuoti ir išsaugoti planus, peržiūrėti savo planų sąrašą ir atidaryti planą pagal ID.

Planai saugomi SQLite lentelėje plans, kurioje yra plan_id, client_id ir plan_text laukai.

Duomenų atskyrimą užtikrina SQL užklausos su client_id. Klientas B negali perskaityti ar pakeisti klientui A priklausančio plano.

Klientų pasirinkimas yra demonstracinis, be tikros naudotojų autentifikacijos.

Demonstravimo eiga

Paleisti programą komanda .\mvnw.cmd exec:java.

Pasirinkti klientą A.

Sugeneruoti planą naudojant aukščiau pateiktą pavyzdinę įvestį.

Peržiūrėti sugeneruotą planą ir užsirašyti jo ID.

Pasirinkti klientą B.

Pabandyti atidaryti kliento A planą pagal jo ID – turi būti parodyta „Nerasta.“

Pabandyti pakeisti tą patį planą – operacija turi būti atmesta.

Grįžti prie kliento A ir patikrinti, kad planas nepasikeitė.

Pademonstruoti klaidingą įvestį, pavyzdžiui, 10 min. treniruotės trukmę.

Paleisti automatinius testus komanda .\mvnw.cmd test.

Apribojimai

Programa yra mokomasis prototipas. Ji nevertina medicininių apribojimų, neoptimizuoja poilsio dienų ir neskaičiuoja tikslios treniruotės trukmės. AI treniruočių generavimui nenaudojamas.

Duomenų bazė sukuriama lokaliai ir nėra įkeliama į GitHub repozitoriją.