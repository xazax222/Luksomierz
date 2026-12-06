# Luksomierz 1.0
Natywny luksomierz Android (8+), korzystający z TYPE_LIGHT. Bez internetu, reklam i dodatkowych uprawnień. Pomiar aktualny, min/max/średnia ważona czasem, ekspozycja lx·h, odniesienie do 150 000 lx·h Garmin Solar i prognoza 8 godzin. Pauza i reset.
## APK
GitHub Actions → Build Luksomierz APK → ostatni udany przebieg → Artifacts → Luksomierz-1.0-APK. Rozpakuj ZIP i otwórz APK na telefonie. W razie potrzeby zezwól aplikacji Moje pliki na instalację z tego źródła. Nie wyłączaj Play Protect.
## Ograniczenia
Pomiar wyłącznie na otwartym ekranie aplikacji; sesja w pamięci, bez zapisu po zamknięciu procesu. Telefon nie jest wzorcowanym luksomierzem. Ekspozycja nie oznacza rzeczywistej energii ładowania. Nie testowano jeszcze na fizycznym Samsungu S24 FE.
## Budowanie lokalne
JDK 17, Gradle 8.9, Android SDK 35. Polecenie: gradle :app:assembleDebug. Wynik: app/build/outputs/apk/debug/app-debug.apk.
