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

## Automatyczne testy
Na Windows: `gradlew.bat testDebugUnitTest`, a po uruchomieniu emulatora `gradlew.bat connectedDebugAndroidTest`.
Raport testów Android: `app/build/reports/androidTests/connected/debug/index.html`.
