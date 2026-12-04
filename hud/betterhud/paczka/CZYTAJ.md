# HUD DungeonRPG pod BetterHud 2.0.0 (wersja robocza, nietestowana w grze)

Zawartość:
- `BetterHud/` : skopiować zawartość do `plugins/BetterHud/` (assets, images, layouts, huds, texts, heads).
- `drpg-vanilla/` : nakładka na paczkę zasobów. Podmienia hotbar i chowa zwykłe serca, głód, zbroję, tlen i pasek EXP.

Zmiany w `plugins/BetterHud/config.yml`:
- `default-hud:` ustawić na `drpg_hud` (zamiast `test_hud`),
- `merge-other-folders:` dodać ścieżkę do folderu `drpg-vanilla`, żeby BetterHud dołączył go do budowanej paczki,
- przykładowe pliki `default-*.yml` usunąć albo poprzedzić myślnikiem.

Co pokazuje prawdziwe dane: HP, zbroja (mały pasek po lewej), głód jako energia (mały pasek po prawej), EXP i poziom, nick i głowa gracza, ostrzeżenie poniżej 50% HP.

Tymczasowe:
- pasek many jest podpięty pod tlen (na lądzie zawsze pełny), dopóki nie ma systemu many,
- pasek umiejętności to sama ramka, ikony i odliczanie dojdą z systemem klas,
- pasek bossa, zadanie i drużyna czekają na swoje systemy.

Do sprawdzenia w grze: położenie elementów (współrzędne wyliczone z makiety), kierunek ubywania pasków po prawej (`split-type`), czytelność tekstu na pasku HP.
