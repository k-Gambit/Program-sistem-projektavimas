# III etapas – Projektavimas galutinėje sistemoje (be SaaS)

## Sprendimas
Klientai A ir B turi atskirus **BENDRA + VP** varianto nustatymus. Pradžioje A = J (U05), B = I (U06). Per konsolinį kliento meniu, punktą **5**, galima pakeisti tik pasirinkto kliento nustatymą. Nustatymai **neisaugomi duomenu bazeje**: po programos paleidimo is naujo atstatomi pradiniai A/B nustatymai.

## Pagrindinis modulis ir projektavimo pasirinkimas
Pagrindinis modulis `PlanGenerator.generate(request, clientSettings)`. Kliento nustatymas saugomas `ClientSettingsStore`, taisykle pritaikoma `WorkoutTemplates.getVariant(goal, group, clientSettings)`. `ExerciseCatalog` randa konkretu pratima. Naudojamas **atsakomybiu atskyrimas**: vieno kliento taisykles galima keisti neperrasant generatoriaus ir nekeiciant kito kliento rezultato.

## Kaip pademonstruoti
1. Paleisti programa: Windows ` .\mvnw.cmd exec:java ` aplanke `FitPlan`.
2. Pasirinkti klienta A, generuoti plana su BENDRA, PRADEDANTYSIS, dienomis `1,3,5`, trukme `60`. Pirmos dienos VP pratimas `U05`.
3. Pasirinkti klienta B, su tais paciais parametrais: VP pratimas `U06`.
4. Kliento A meniu pasirinkti `5` ir `2` (I / U06); sugeneruoti vel: A gauna `U06`.
5. Kliento B rezultatas nepasikeicia: `U06`. Pakeisti A atgal i `1` – A gauna `U05`, B vis dar `U06`.
6. Paleisti testus ` .\mvnw.cmd clean test ` ir parodyti `ClientSettingsTest` bei `PlanGeneratorTest`.

## Keitimo vieta ir testas
- Keitimo vieta: `ClientSettingsStore.setBendraVpJ(clientId, useJ)`.
- Pagrindine logika: `WorkoutTemplates.getVariant(..., clientSettings)`; generatoriaus kilpos nekeiciamos.
- Testo ivestis: klientai A ir B, BENDRA, PRADEDANTYSIS, dienos 1/3/5, 60 min.
- Laukiamas rezultatas: A=U05, B=U06; keiciant tik A, B visada lieka U06.
- Testai: `ClientSettingsTest.duKlientaiNaudojaSkirtingusNustatymus`, `pakeitusTikAKlientaBNesikeicia`, `kitiTikslaiNepriklausoNuoKlientoNustatymo`.

## Ribojimai
Tai **ne SaaS**: nera REST API, autentifikacijos, roliu ar Docker. Klientu pasirinkimas yra demonstracinis, todel jis nera saugus prisijungimas.
