# Spritpreise: Prüfanleitung und Testdateien

Alles, um die Android-App [Spritpreise](https://github.com/Ped1er/Spritpreise) (Version 1.12) von Hand über die Oberfläche zu prüfen.

> [!NOTE]
> Ein privates Projekt, vollständig mit KI (Claude) erstellt. Nutzung auf eigene Verantwortung, ohne Garantie und ohne Anspruch auf Support.

**Alle Daten sind erfunden:** Fahrzeuge, Tankfüllungen, Beträge, Notizen und Kassenbons. Echt sind nur Namen, Adressen und Kennungen öffentlicher Tankstellen (Quelle: Tankerkönig / MTS-K, CC BY 4.0).

## So geht es

1. Repo über „Code“ → „Download ZIP“ laden und entpacken.
2. Die APK von der [Release-Seite](https://github.com/Ped1er/Spritpreise/releases/tag/v1.12) laden und in den Ordner `Spritpreise-Test` legen.
3. `Anleitung.html` am PC im Browser öffnen und den Schritten folgen.

Die Anleitung funktioniert ohne Internet. Eingaben bleiben im eigenen Browser und werden nirgendwohin gesendet. Sie erklärt auch, wie man Fehler gut protokolliert.

> [!WARNING]
> Bitte nur in einem eigenen Android-Nutzerprofil prüfen, nicht mit der echten App. Sicherungen einzulesen ersetzt alle Daten.

Passwort für alle verschlüsselten Testdateien: `Testpasswort-2026`

## Inhalt

| Ordner oder Datei | Wofür |
|---|---|
| `Anleitung.html` | Schritte mit erwartetem Ergebnis, zum Abhaken |
| `Spritpreise-Test/Sicherungen` | Sicherungen ohne und mit Fotos, verschlüsselt, klein, beschädigt und eine fremde Datei |
| `Spritpreise-Test/Fremder-Sicherungsordner` | Verschlüsselte automatische Sicherungen einer früheren Installation |
| `Spritpreise-Test/Tankbuch-CSV` | Tankbücher zum Importieren, auch mit Fehlern |
| `Spritpreise-Test/Kassenbons` | Muster-Kassenbons als Foto, PNG und PDF, dazu eine Datei, die kein Bild ist |
| `werkzeuge` | Quelltext der Anleitung und Erzeugung der Testdateien |

## Testdateien neu erzeugen

`werkzeuge/bilder.py` (braucht Pillow) zeichnet die Kassenbons in den Ordner `img`. `werkzeuge/GenTest.kt` gehört vorübergehend in den Testordner der App (`app/src/test/java/de/local/spritpreise/`) und schreibt mit dem echten App-Code nach `out`, dazu die Sollwerte nach `erwartet.txt`:

```bash
cd <Arbeitsordner> && python3 <Repo>/werkzeuge/bilder.py
cd <Spritpreise> && PRUEF=<Arbeitsordner> ./gradlew testDebugUnitTest --tests '*GenTest*'
```

Der Schlüssel ist jedes Mal zufällig: Verschlüsselte Sicherungen und ihre Kassenbons immer zusammen ersetzen. Die Anleitung baut `python3 werkzeuge/anleitung/build.py`.

## Funde melden

Prüfprotokolle und Bildschirmfotos können private Angaben enthalten. Bitte nicht ins Repo legen, `.gitignore` schließt die Protokolldateien aus.

## Lizenz

[PolyForm Noncommercial 1.0.0](LICENSE.md)
