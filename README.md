# SmartStock

Aplikacja na Androida do zarządzania produktami w magazynie lub spiżarni.

## Uruchomienie

1. Pobierz repozytorium i otwórz folder SmartStock w Android Studio.
2. W SDK Manager zainstaluj Android SDK 36. Gradle używa JDK 17 lub nowszego.
3. Poczekaj na synchronizację Gradle.
4. Wybierz telefon lub emulator z Google Play Services i kliknij Run.
5. Skaner Google może potrzebować internetu przy pierwszym uruchomieniu.

Na Windows można też użyć `gradlew.bat assembleDebug`. APK powstaje w `app/build/outputs/apk/debug/app-debug.apk`.

## Funkcje

- Ekran powitalny przy pierwszym uruchomieniu, z możliwością ponownego otwarcia w ustawieniach.
- Dodawanie, edycja i usuwanie produktów.
- Zmiana ilości przyciskami + i - (0,1 kg/l lub 1 dla pozostałych jednostek).
- Jednostki: szt., kg, g, l, ml, opak. Ilości ułamkowe dla miar wagi i objętości.
- Wybór daty ważności z kalendarza.
- Wyszukiwanie po nazwie lub kodzie.
- Skanowanie kodu i pobieranie nazwy z Open Food Facts.
- Historia zmian, ostrzeżenia o niskim stanie i terminach do 3 dni (także po terminie).
- Ustawienie widoczności listy ostrzeżeń.
- Dane lokalne, bez konta i bez osobnego serwera.

## Kod

- `MainActivity` uruchamia interfejs.
- `ui` zawiera ekrany Jetpack Compose.
- `StockViewModel` przechowuje stan ekranów i wywołuje operacje.
- `data` zawiera model produktu, bazę SQLite i połączenie z API.

## Testy

`gradlew.bat testDebugUnitTest` – testy walidacji i ostrzeżeń.
`gradlew.bat connectedDebugAndroidTest` – testy interfejsu na uruchomionym emulatorze.

Kod przygotowany z pomocą AI jako materiał edukacyjny do samodzielnej weryfikacji. Przed oddaniem należy przeprowadzić testy i uzupełnić dokumentację rzeczywistymi zrzutami i wynikami.

Źródło informacji o produktach: [Open Food Facts](https://world.openfoodfacts.org/).
