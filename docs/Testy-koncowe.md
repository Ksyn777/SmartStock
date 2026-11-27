# Testy końcowe SmartStock

Wersja: kod z gałęzi main. Wyniki ręczne należy wpisać po wykonaniu, nie przed.

## Telefon lub emulator
| Nr | Czynność | Oczekiwany wynik | Wynik |
|---|---|---|---|
| 1 | Dodaj produkt Mąka, 0,5 kg, minimum 1 kg, wybierz datę | Produkt zapisany, ostrzeżenie o niskim stanie | Do wykonania |
| 2 | Zwiększ i zmniejsz ilość | Zmiana o 0,1 kg, historia operacji | Do wykonania |
| 3 | Edytuj nazwę i datę, zamknij i ponownie otwórz aplikację | Dane pozostają w bazie | Do wykonania |
| 4 | Wyszukaj produkt i włącz filtr Niski stan | Lista pokazuje właściwy produkt | Do wykonania |
| 5 | Zapisz produkt bez nazwy | Komunikat walidacji, brak zapisu | Do wykonania |
| 6 | Usuń produkt i sprawdź historię | Produkt znika, historia pozostaje | Do wykonania |
| 7 | Zmień ustawienie ostrzeżeń i uruchom aplikację ponownie | Ustawienie zachowane | Do wykonania |
| 8 | Obróć ekran w trakcie edycji | Formularz zachowuje dane | Do wykonania |
| 9 | Sprawdź telefon i tablet | Brak uciętych elementów, dostępne przyciski | Do wykonania |

## Fizyczny telefon z Google Play Services
| Nr | Czynność | Oczekiwany wynik | Wynik |
|---|---|---|---|
| 10 | Zeskanuj kod produktu spożywczego | Kod w formularzu, nazwa jeśli jest w API | Do wykonania |
| 11 | Wpisz kod, którego nie ma w API | Komunikat i możliwość ręcznego wpisania nazwy | Do wykonania |
| 12 | Wyłącz internet po przygotowaniu skanera i pobierz nazwę po kodzie | Komunikat o błędzie, formularz nadal działa | Do wykonania |

## Zrzuty do dokumentacji
Ekran powitalny, Start, Produkty, Nowy produkt (z kalendarzem), Historia, Ustawienia.

## Potwierdzone wyniki testów (27.11.2026)

Testowany commit: `3ddce28`.

| Środowisko | Zakres | Wynik |
|---|---|---|
| GitHub Actions, JDK 17 | 8 testów jednostkowych i kompilacja APK | PASS |
| GitHub Actions, emulator API 35 | 7 testów instrumentalnych | PASS |
| Lokalny Pixel Tablet, Android 16 (API 36) | 4 testy UI i 3 testy SQLite | 7/7 PASS, 57 s |
| Lokalny Pixel 9a, Android 17 (API 37) | 7 testów instrumentalnych | 3/7 PASS; 4 testy UI zakończone wyjątkiem Espresso |

Na API 37 wystąpił wyjątek `NoSuchMethodException: android.hardware.input.InputManager.getInstance`. Na API 35 i 36 testy przeszły. Nie potwierdzono jeszcze zgodności testów UI z API 37.

Łącznie: 15 różnych testów automatycznych zaliczonych na wspieranym środowisku. Użytkownik potwierdził działanie etapu sprawdzania skanera i pobierania nazwy z API (27.11.2026). Nie podano osobnych wyników poszczególnych prób, modelu urządzenia ani kodu testowego, dlatego scenariusze 10–12 pozostają do indywidualnego udokumentowania. Pozostałe scenariusze ręczne wymagają potwierdzenia.

Raporty: [kompilacja i testy jednostkowe](https://github.com/Ksyn777/SmartStock/actions/runs/46047491902), [testy na emulatorze](https://github.com/Ksyn777/SmartStock/actions/runs/46047491915).

## Automatyczne testy
Na Windows: `gradlew.bat testDebugUnitTest`, a po uruchomieniu emulatora `gradlew.bat connectedDebugAndroidTest`.
Raport testów Android: `app/build/reports/androidTests/connected/debug/index.html`.
