# III etapas – moduliarumas ir SaaS

## Keitimo vieta
`WorkoutTemplates.getVariant(goal, group, clientSettings)`: jeigu tikslas BENDRA ir grupė VP, rezultatas priklauso nuo boolean bendraVpJ (true → J → U05, false → I → U06). Kitiems atvejams kviečiamas senas metodas. 

CLI naudoja `ClientSettingsStore` atmintyje, SaaS – `SqliteClientSettingsStore` DB. Abu perduoda tokį pat `ClientSettings` modeliu pagrįstam `PlanGenerator`.

## Demonstracija
Paleidimas ir Postman kolekcija aprašyti šakniniame README. Generuoti abiejų klientų planus su BENDRA/PRADEDANTYSIS/[1,3,5]/60. A pradžioje U05, B U06. AdminA nustato false, A gauna U06, B lieka U06. Paprastam userA toks nustatymo pakeitimas draudžiamas. Kiti tikslai ir ankstesni išsaugoti planai nekeičiami.

## Patikra
- `ClientSettingsTest`: skirtingi A/B nustatymai, vienos organizacijos pakeitimo poveikis, JEGA/ISTVERME nepriklausomumas.
- `PlanGeneratorTest`: senieji pagrindinio modulio ir moduliarumo testai.
- `PlanRepositoryTest`: klientų duomenų atskyrimas.
- `SaasApiTest`: HTTP Basic, rolės, SQL izoliacija, nustatymų išlikimas, įvesties validacija.
- Bandymo rezultatai: quality/REZULTATAI.md.
