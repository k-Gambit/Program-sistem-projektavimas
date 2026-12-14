# FitPlan – III etapo architektūros dokumentas

## 1. Sistemos sandara

FitPlan generuoja taisyklėmis paremtą treniruočių planą. SaaS versijoje A ir B organizacijos turi atskirus planus ir BENDRA + VP taisyklės nustatymus. Kiekviena turi ADMIN ir USER paskyrą.

```mermaid
flowchart TD
    P[Postman HTTP Basic] --> S[SecurityConfig: paskyra ir rolė]
    S --> C[PlanController: clientId iš autentifikacijos]
    C --> SS[SqliteClientSettingsStore]
    SS --> DB[(SQLite: client_settings, plans)]
    C --> G[PlanGenerator]
    G --> T[WorkoutTemplates]
    G --> E[ExerciseCatalog]
    C --> R[PlanRepository]
    R --> DB
    CLI[Main: atskira CLI demonstracija] --> G
    CLI --> M[ClientSettingsStore: atmintyje]
    CLI --> R2[PlanRepository: CLI DB]
```

## 2. Duomenų kelias

1. userA siunčia POST /api/plans su Basic Auth, tikslu BENDRA, lygiu PRADEDANTYSIS, dienomis [1,3,5], trukme 60.
2. Spring Security tikrina pateiktą vardą bei BCrypt slaptažodžio maišą. `SecurityConfig.clientId` gauna A iš ROLE_A. Užklausa negali pati pasirinkti organizacijos.
3. `PlanController.generate` kviečia `SqliteClientSettingsStore.get("A")`, kuris skaito A eilutę iš SQLite. Pradinė reikšmė true.
4. `PlanGenerator.generate(request, clientSettings)` validuoja įvestį, rikiuoja dienas, gauna UPPER_A, LOWER_A, FULL_B. `WorkoutTemplates.getVariant` BENDRA + VP atveju grąžina J; `ExerciseCatalog.findExercise` randa U05.
5. `PlanFormatter.formatPlan` sukuria tekstą, `PlanRepository.savePlan("A", ...)` išsaugo planą. Atsakymas HTTP 201 su ID, clientId, planu.
6. Kita užklausa su adminB ir tuo pačiu ID negali perskaityti ar pakeisti plano: SQL WHERE plan_id = ? AND client_id = ? neranda A eilutės B kontekste. Grąžinamas 404, neatskleidžiant svetimo įrašo egzistavimo.

## 3. Projektavimo sprendimas

Atsakomybių atskyrimas: generatorius nežino HTTP, prisijungimo, JDBC ar Docker. Taisyklių klasė žino, kaip nustatymas pakeičia vieną variantą, tačiau nežino organizacijos ar saugojimo technologijos. Controller perduoda ClientSettings objektą generatoriui. CLI naudoja tą patį generatorių, o API nustatymams naudoja atskirą SQLite saugyklą.

Pakeitimo demonstracija: adminA siunčia PUT /api/settings su false. `SecurityConfig` leidžia tik ADMIN, `SqliteClientSettingsStore.setBendraVpJ` atnaujina tik A eilutę. Kitame POST A gaus U06, B liks U06. Kitas taisykles valdo tas pats ankstesnis metodas `getVariant(goal, group)`. Pakeitimas nereikalauja perrašyti generatoriaus ar esamų planų schemos.

## 4. SaaS ir paleidimas

- Organizacijos A ir B susietos su autentifikuotomis paskyromis serverio konfigūracijoje. Kiekvienai du vaidmenys – ADMIN ir USER.
- Prieigos kontrolė: 401 neprisijungus, 403 paprastam vartotojui keičiant nustatymą, 404 svetimam plano ID. Nustatymų ir planų SQL parametrizuotas; savavališkas clientId JSON atmetamas.
- Be sesijos: SessionCreationPolicy.STATELESS, kiekvienas HTTP Basic prašymas autentifikuojamas atskirai. Paskyros konfigūracija ir nekintamas pratimų katalogas yra proceso objektai, bet ankstesnės užklausos duomenų nereikia. Planai/nustatymai skaitomi iš DB. Nenurodomas vartotojas iš ankstesnio veiksmo.
- Compose vienu paleidimu sukuria konteinerį ir vardinį SQLite tomą. Slaptažodžiai, DB kelias ir portas perduodami aplinkos kintamaisiais. README nurodyta, kaip paleisti ir pakartoti bandymus.
- Projektas vietinis: HTTP Basic be HTTPS skirtas tik lokaliai demonstracijai; CLI ir API DB atskiros.

## 5. Pokyčiai nuo I etapo

I etape buvo planuota konsolinė sąsaja, Java taisyklės, 24 pratimai, SQLite ir demonstracinis A/B pasirinkimas. Prisijungimas ir internetinė sąsaja buvo už apimties ribų. II etape įgyvendintas generavimas, saugojimas ir client_id izoliacija. Pirmajame III etapo papildyme atsirado ClientSettings, ClientSettingsStore, individuali BENDRA + VP taisyklė.

Galutiniame III etapo sprendime pagal SaaS reikalavimą pridėti HTTP sluoksnis, Spring Security, DB nustatymų lentelė, Compose ir integraciniai testai. Senoji konsolinė sąsaja liko atskira. Generatorius, WorkoutTemplates, ExerciseCatalog ir ClientSettings neperrašyti šiame SaaS papildyme; bendras formatavimas iškeltas į PlanFormatter. PlanRepository išlaiko SQL filtrus pagal kliento ID ir naudoja SQLite laukimo laiką užimtos DB atveju.

## 6. Kokybės atributas – palaikomumas / moduliarumas

I etape tikslas – pakeisti tik BENDRA + VP atitikmenį, nekeičiant kitų tikslų, CLI ar saugomų planų struktūros. III etape tas pats tikslas pritaikytas organizacijoms: A ir B gali pasirinkti skirtingą taisyklę nekeisdamos generatoriaus.

Sėkmės kriterijai: esamas generavimo kodas lieka nepakeistas, A VP gali pasikeisti iš U05 į U06, B rezultatas nesikeičia, JEGA ir ISTVERME variantai nesikeičia, ankstesni JUnit testai išlieka sėkmingi. Pakartojamas bandymas ir nustatyti rezultatai pateikti FitPlan/quality/REZULTATAI.md. Naujos SaaS klasės prideda prieigos ir nuolatinio saugojimo funkcijas. Projekto autorius sėkmingai paleido Docker konteinerį, patvirtino 22 sėkmingus Postman patikrinimus ir pademonstravo išsaugotų duomenų bei nustatymų išlikimą po konteinerio atkūrimo. Atskiros JUnit rezultatų suvestinės nėra.

## 7. AI panaudojimas

ChatGPT padėjo parengti papildomą REST API, saugyklos, saugumo konfigūracijos, Docker, testų ir dokumentacijos kodą. Pagrindinio generatoriaus ir taisyklių perrašymo atsisakyta; išlaikytas ankstesnis modulis. Java pagrindinio modulio bandymas atliktas. Projekto autorius savo kompiuteryje paleido SaaS, išbandė Postman kolekciją ir patikrino duomenų išlikimą. Gynime svarbu paaiškinti atsakomybių atskyrimą, taisyklės pakeitimą ir organizacijų izoliaciją. AI pačioje sistemoje nenaudojamas.
