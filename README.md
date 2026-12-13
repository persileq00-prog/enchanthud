# Enchant HUD (Minecraft 1.21.4, Fabric)

Po najechaniu celownikiem na gracza pokazuje tabelkę z enchantami na jego zbroi.
Klawisz **H**: ustawienia (przeciąganie tabelki, scroll = rozmiar).

## Budowanie na komputerze (Windows)
1. Zainstaluj JDK 21 (np. Temurin 21 z adoptium.net).
2. Rozpakuj ten folder i otwórz w nim terminal (w Eksploratorze wpisz `cmd` w pasku adresu).
3. Wpisz `gradlew.bat build` (Linux/macOS: `./gradlew build`). Pierwszy raz trwa kilka minut.
4. Mod będzie w `build/libs/enchanthud-1.0.0.jar` (nie ten z `-sources`).

## Budowanie na GitHubie (bez instalowania Javy)
1. Stwórz nowe repozytorium i wgraj zawartość folderu, razem z ukrytym `.github`.
2. Zakładka Actions, workflow "build", po zakończeniu pobierz artefakt `enchanthud`.

## Instalacja
Fabric Loader dla 1.21.4, a do folderu `.minecraft/mods`:
`enchanthud-1.0.0.jar` oraz Fabric API dla 1.21.4.

## Konfiguracja
`config/enchanthud.json`: `range` to zasięg w blokach (domyślnie 32).
