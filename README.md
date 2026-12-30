# compose-style

Der gemeinsame Look von [hermes-assistant](https://github.com/theoretischer/hermes-assistant) und
[todonotes](https://github.com/theoretischer/todonotes): Farben, Schrift, Symbole, Karten, Knöpfe und Fenster.
Kotlin Multiplatform (Android, Desktop, Web).

## Einbinden

Den Ordner neben das Projekt klonen und in dessen `settings.gradle.kts`:

```kotlin
include(":style")
project(":style").projectDir = file("../../compose-style")
```

Dazu im obersten `build.gradle.kts` die Plugins Kotlin Multiplatform, Android, Compose und Compose-Compiler mit
`apply false` nennen und in der App `implementation(project(":style"))` eintragen. Die Versionen kommen aus der App.

Außen um die App gehören `StyleTheme { BlurBehindDialogs { … } }`.

## Fremdes

Schrift [Figtree](https://github.com/erikdkennedy/figtree) (OFL), Symbole [Lucide](https://lucide.dev) (ISC),
Lizenzen in `licenses/`. Neue Symbole: SVG herunterladen, in `tools/symbols.py` eintragen, Skript ausführen.
