# Luksomierz 1.1
Natywny luksomierz Android (8+), korzystający z TYPE_LIGHT. Bez internetu, reklam i dodatkowych uprawnień. Pomiar aktualny, min/max/średnia ważona czasem, ekspozycja lx·h, odniesienie do 150 000 lx·h Garmin Solar i prognoza 8 godzin. Pauza i reset.

## Bilans baterii Garmin
Wybór modelu (zapamiętywany lokalnie): Instinct 2X Solar 50 mm (40 dni), Instinct 3 Solar 45 mm (28 dni) lub Instinct 3 Solar 50 mm (40 dni). W trybie zegarka bez GPS:
- zużycie = (100 / deklarowany czas pracy w dniach) × czas pomiaru w godzinach / 24;
- odzysk referencyjny = (100 / deklarowany czas pracy w dniach) × ekspozycja lx·h / 150 000;
- bilans referencyjny = odzysk – zużycie.
Wyniki są zmianą poziomu baterii w punktach procentowych, dla zmierzonej sesji oraz prognozy 8 h przy średnim natężeniu sesji. To uproszczona liniowa symulacja oparta na deklaracji całodziennego noszenia i 3 h dziennie na zewnątrz przy 50 000 lx, a nie zmierzona moc ogniwa. Nie rozróżnia niepublikowanych indywidualnych charakterystyk ładowania modeli. Sztuczne światło może nie ładować zegarka w ogóle.
Źródła: [Garmin Instinct 2X – czas pracy](https://www8.garmin.com/manuals-apac/webhelp/instinct2series/EN-SG/GUID-561294BF-A2AF-4FC0-8B28-A372CE670A65-1704.html), [Instinct 3 Solar – czas pracy](https://www8.garmin.com/manuals/webhelp/GUID-2C274FD2-F0C3-445C-B0AC-700FECCE12E9/PL-PL/GUID-64755EF0-CC50-4E94-B0B8-17D6EBD62A23.html), [Garmin – czynniki wpływające na solar](https://support.garmin.com/id-ID/?faq=xsBjBJ8HXNArEo7gH1tR88).
## APK
GitHub Actions → Build Luksomierz APK → ostatni udany przebieg → Artifacts → Luksomierz-1.1-APK. Rozpakuj ZIP i otwórz APK na telefonie. W razie potrzeby zezwól aplikacji Moje pliki na instalację z tego źródła. Nie wyłączaj Play Protect. Wersje testowe z różnych maszyn CI mogą mieć różne klucze debug, więc Android może wymagać odinstalowania wcześniejszej wersji przed instalacją (lokalne ustawienia zostaną wtedy skasowane).
## Ograniczenia
Pomiar wyłącznie na otwartym ekranie aplikacji; sesja w pamięci, bez zapisu po zamknięciu procesu. Telefon nie jest wzorcowanym luksomierzem. Ekspozycja nie oznacza rzeczywistej energii ładowania. Wersja 1.0 działała na Samsungu S24 FE według użytkownika; 1.1 wymaga sprawdzenia na urządzeniu.
## Budowanie lokalne
JDK 17, Gradle 8.9, Android SDK 35. Polecenie: gradle :app:assembleDebug. Wynik: app/build/outputs/apk/debug/app-debug.apk.
