# FitPlan Android

Atskira Java Android aplikacija, naudojanti jau veikiantį FitPlan REST API. Treniruotės generuojamos serveryje; programėlėje nėra dubliuojamo treniruočių algoritmo ar atskiros duomenų bazės. Visi planai ir klientų nustatymai saugomi toje pačioje SQLite DB Docker tome.

## Paleidimas Windows kompiuteryje

1. Nukopijuokite visą ANDROID_APP aplanką šalia esamo FitPlan aplanko (projekto šaknyje, kur yra docker-compose.yml).
2. Paleiskite Docker Desktop. Jeigu serveris dar neveikia, šakniniame aplanke PowerShell vykdykite:

   ```powershell
   docker compose up -d
   ```

   Jeigu atvaizdas dar nesukurtas: docker compose up --build -d. Pirmą kartą prieš tai reikia Copy-Item .env.example .env, jei .env dar nėra.

3. Windows naršyklėje patikrinkite http://localhost:8080/api/ping.
4. Android Studio pasirinkite File → Open ir atidarykite **ANDROID_APP** aplanką, ne visą Maven repozitoriją.
5. Leiskite Gradle Sync atsisiųsti reikalingas priklausomybes. Naudojami Android Gradle Plugin 8.7.3, Gradle 8.9, Android SDK 35, Java 17. Gradle JDK – JDK 17 (tinka suderinamas Android Studio Embedded JDK). Jei pranešama, kad trūksta SDK 35, įdiekite jį SDK Manager.
6. Pasirinkite Android emuliatorių, pvz. Pixel 7 su API 35 ar naujesniu Android, ir spauskite Run (žalias trikampis). 

Programėlės API bazinis adresas: http://10.0.2.2:8080/api. Standartiniame Android Studio emuliatoriuje 10.0.2.2 nurodo kompiuterio localhost. Docker prievadas yra 127.0.0.1:8080. Jeigu pakeistas FITPLAN_PORT, pakeiskite BASE_URL klasėje ApiClient.java ir perkompiliuokite. Fizinio telefono jungtis nenumatyta, nes dabartinis Docker portas skelbiamas tik localhost; emuliatorius atitinka užduoties reikalavimą.

## Vietinės demonstracinės paskyros
(Jei .env pakeisti slaptažodžiai, naudokite atitinkamas reikšmes.)

| Paskyra | Slaptažodis | Organizacija | Rolė |
|---|---|---|---|
| userA | UserA123! | A | USER |
| adminA | AdminA123! | A | ADMIN |
| userB | UserB123! | B | USER |
| adminB | AdminB123! | B | ADMIN |

## Scenarijus papildomam balui

1. Prisijunkite kaip userA.
2. Skiltyje **Kurti planą** pasirinkite Bendra fizinė forma, Pradedantysis, Pr / Tr / Pn, 60 min.
3. Paspauskite **Generuoti ir išsaugoti**. Laukiamas rezultatas – trijų dienų treniruotės, pratimų pavadinimai, ID, serijos ir pakartojimai, plano ID.
4. Paspauskite **Peržiūrėti mano planus**, pasirinkite ką tik sukurtą planą. Planas turi būti gautas iš serverio duomenų bazės.
5. Ekrano nuotraukoms: parodykite „Kurti planą“, sugeneruotą planą, išsaugotą planą.
6. Klaidos pavyzdys: spauskite Generuoti nepasirinkę savaitės dienų. Programėlė turi aiškiai pranešti: „Pasirinkite 1–5 skirtingas savaitės dienas.“ Tai vietinė įvesties validacija. Taip pat atsijunkite ir prisijunkite su neteisingu slaptažodžiu: API turi grąžinti 401, programėlė parodys suprantamą pranešimą.
7. Papildomai: prisijunkite kaip adminA. Nustatymuose pasirinkite J arba I variantą ir išsaugokite. Generuokite naują planą, kuriame yra VP grupė, su tokiais pačiais parametrais. Pirmą dieną VP pratimas turi atitikti nustatymą (J → U05, I → U06). Jau išsaugoti planai nesikeičia.
8. Prisijunkite userB: matomi tik B organizacijos planai ir B nustatymas. Su USER paskyra nustatymai rodomi tik peržiūrai. Serveris ir toliau tikrina organizaciją bei rolę nepriklausomai nuo UI.

## Projekto struktūra
- MainActivity.java – ekranai, navigacija, vartotojo įvestis, klaidų pranešimai, autentifikuotos paskyros kontekstas, foninių užklausų valdymas.
- ApiClient.java – HTTP Basic užklausos, JSON, HTTP statusų apdorojimas ir ryšio klaidos.
- Ui.java – bendri native Android UI komponentai ir spalvos.
- AndroidManifest.xml – interneto leidimas, programėlės paleidimo klasė.
- network_security_config.xml – lokaliam emuliatoriaus serveriui leidžiamas HTTP, kitoms paskirtims HTTP uždraustas.

Slaptažodis nelaikomas failuose ar SharedPreferences; autentifikacijos antraštė laikoma proceso atmintyje tik prisijungimo metu. Atsijungus klientas panaikinamas. Užklausos siunčiamos foninėje gijoje; HTTP be TLS naudojamas tik vietinei demonstracijai. Tikras serveris kiekvienoje užklausoje patikrina leidimus.

## Plano kortelės

Naujai Android programėlėje sugeneravus planą, jo tikslas, lygis, pasirinktos dienos ir trukmė išsaugomi vietiniuose SharedPreferences pagal API adresą, organizaciją ir plano ID. Tai tik peržiūros metaduomenys – pats planas ir nustatymai toliau saugomi serveryje. Slaptažodžiai nelaikomi SharedPreferences.

Senesniems arba kitu klientu (pvz., Postman) sukurtiems planams, kurių įvestis programėlėje nežinoma, rodomos tekste rastos dienos ir pranešimas „Generavimo parametrai neišsaugoti“. Metaduomenys išlieka perkrovus programėlę, bet nėra sinchronizuojami į kitą įrenginį. Pašalinus programėlės duomenis arba iš naujo sukūrus serverio DB su naujais ID, išvalykite vietinius programėlės duomenis.

## Patikros būsena

Atlikta Java 17 sintaksės analizė, XML konfigūracijų patikra, septynių API operacijų ir jau veikiančio serverio maršrutų palyginimas. Ankstesnio FitPlan Java kodo ir API konfigūracijos keisti nereikėjo.

Ankstesnė Android versija naudotojo kompiuteryje paleista emuliatoriuje: prisijungimas, plano generavimas, išsaugojimas, peržiūra ir netinkamos įvesties pranešimas patikrinti. Naujas kortelių parametrų rodymas dar turi būti patikrintas Android Studio emuliatoriuje.
