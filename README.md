<img src="docs/icon.svg" alt="Pacer icon" width="64" />

# Pacer — Minimalist Pomodoro & Task App (Android)

Natywna, szybka i w 100% offline aplikacja Pomodoro na Androida z listą zadań w stylu Todoist-lite, dziennymi statystykami nauki oraz widgetami na ekran główny.

## Pobieranie (Android)
- Bezpośredni plik APK (najnowszy build z GitHub Actions):
  **[Pobierz Pacer.apk](https://github.com/Volpisiek/Pacer-android-app/releases/latest/download/Pacer.apk)**

## Cele i zasady projektu (dla AI / developerów)
- **Zero „AI slop” UI:** bez gradientów, neonów, glassmorphismu, zbędnych animacji i przeładowanych kart. Czysty, spokojny design nastawiony na skupienie.
- **Szybkość i offline-first:** brak backendu, konta i sieci. Wszystkie dane użytkownika (zadania, historia sesji, wybrany motyw) są zapisywane lokalnie na urządzeniu.
- **Stabilny układ:** do cyfr zegara używaj `tabular-nums`, żeby tekst nie skakał podczas odliczania.
- **Prosta architektura:** trzymaj się podziału na pakiety (`data`, `ui`, `service`, `widget`). Nie dodawaj ciężkich, zbędnych bibliotek.

## Stack technologiczny
- **Język & UI:** Kotlin + Jetpack Compose (Material 3 jako baza, ale z własnym systemem kolorów i typografii)
- **Baza danych (offline):** Room (SQLite) — zadania, terminy, ukończone sesje i statystyki dzienne
- **Ustawienia:** DataStore Preferences — wybrany motyw, ostatni preset czasu
- **Widgety:** Jetpack Glance — otwarte zadania oraz statystyki nauki
- **Timer w tle & dźwięk:** Foreground Service (powiadomienie z czasem) + `SoundPool`/`MediaPlayer` (delikatny gong na koniec sesji, brak białych szumów)

## System 3 motywów (Onboarding)
Przy pierwszym uruchomieniu użytkownik wybiera jeden z 3 motywów (z możliwością późniejszej zmiany w ustawieniach):
1. **Paper / Minimalizm** — tło `#F7F5F0`, tekst `#1F1F1F`, akcent terakota `#C05621`
2. **Analog / Retro-minutnik** — grafit/krem (`#1C1B1A` / `#EAE6DF`), wyraźne przyciski, akcent `#D94848`
3. **Dark OLED** — czysta czerń `#000000`, linie `#262626`, tekst `#E5E5E5`, akcent bursztyn `#D97706`

## Główne funkcje (MVP)
1. **Licznik Pomodoro:**
   - Domyślny preset `25 / 5 min`, plus szybki wybór innych (`15/3`, `50/10`) i własnego czasu.
   - Pauza i wznowienie: przerwanie w trakcie (np. po 12 min) pozwala później wznowić od pozostałego czasu i zaliczyć sesję po dojściu do zera.
   - Delikatny dźwięk + opcjonalna wibracja na koniec sesji.
2. **Lista zadań (Todoist-lite):**
   - Szybkie dodawanie zadania (tekst) + wybór terminu w kalendarzu (`DatePicker`).
   - Jedno kliknięcie oznacza zadanie jako ukończone.
3. **Statystyki dzienne:**
   - Zapisywanie ukończonych sesji i minut dla każdego dnia.
   - Podsumowanie dzisiejszej nauki oraz prosty widok dni (siatka/kalendarz aktywności).
4. **Widgety (Android Home Screen):**
   - Zadania z terminami (do 8) i osobny widget minut, sesji oraz aktywności z 7 dni. Seria uwzględnia wczoraj do momentu ukończenia pierwszej sesji dziś.

## Struktura projektu
```text
app/src/main/java/.../
├── data/        # Room DB, encje, DAO, repozytoria, DataStore
├── service/     # Foreground Service dla timera + odtwarzanie dźwięku
├── ui/          # Ekrany (Onboarding, Timer, Tasks, Stats, Settings) + theme (3 motywy)
└── widget/      # Widgety Jetpack Glance

## Motyw, kalendarz i widgety

- W ustawieniach wybierz preset lub dostosuj bazę, akcent, cyfry i narożniki. HEX zatwierdź przyciskiem „Zastosuj”. Pozostałe zmiany zapisują się od razu. Widgety mogą mieć osobną bazę.
- W Kalendarzu Google na komputerze otwórz Ustawienia → Importuj/eksportuj → Eksportuj. Rozpakuj ZIP i przenieś wybrany plik ICS na telefon. W Pacerze w Zadaniach lub Ustawieniach wybierz „Importuj kalendarz (.ics)”.
- Import lokalny do 16 MB zapisuje daty i opisy jako zadania. Godziny służą do ustalenia dnia w strefie urządzenia. Każdy VEVENT z tytułem i prawidłową datą to jeden wpis. Reguły RRULE nie są rozwijane. Powtórny import pomija znane identyfikatory, zachowując stan ukończenia.
- Lista zadań startuje od 2×2, statystyki od 2×1. Rozciągnij widget w obu kierunkach, aby pokazać pełną listę lub wykres. Dostępne wymiary zależą od launchera.
