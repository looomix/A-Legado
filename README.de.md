<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Ein ruhigerer Weg zum Lesen**

Buchquellen · Feeds · Vorlesen · Lokales Lesen · Abgleich & Sicherung

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#download)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | **Deutsch** | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Überblick

A-Legado ist ein lokaler Android-Leser, der auf einer optimierten Architektur des Open-Source-Projekts [gedoor/legado](https://github.com/gedoor/legado) basiert. Die App selbst liefert keine Bücher und keine audiovisuellen Inhalte: Sie bietet nur Regelauswertung, Satz und Darstellung, Vorlesen und Datenverwaltung. Buchquellen und Feeds importiert der Nutzer selbst, die Inhalte stammen von Drittseiten, die der Nutzer konfiguriert, und alle Daten bleiben auf dem Gerät.

Die Oberfläche folgt dem visuellen System „warmes Papier + Tintennacht + Gold“, bringt mehrere Open-Source-Schriften mit und verwendet standardmäßig die Systemschrift.

## Funktionen

**Buchquellen und Feeds**

- Eigene Buch- und Feedquellen mit Gruppen, Sortierung, Suche und Mehrfachauswahl; Import/Export mit automatischer Deduplizierung
- Schrittweises Debuggen von Quellen, Kopieren von Rohantworten und Debug-Protokollen, Protokoll mit Zeit pro Schritt
- Inhaltsverzeichnis-, Ersetzungs-/Bereinigungs- und Wörterbuchregeln konfigurierbar und werden mit Sicherungen exportiert

**Stapelprüfung**

- In der Quellenverwaltung in die Mehrfachauswahl (inkl. Alle auswählen) wechseln und auf „Auswahl prüfen“ tippen, um Domain / Suche / Entdecken / Details / Inhaltsverzeichnis / Text im Stapel zu prüfen
- Zeitlimit pro Quelle und „Bei Web-Verifizierung überspringen“ (standardmäßig an); die Prüfung blockiert Web-Audio/Video, sodass keine Webvideos erscheinen
- Nach erfolgreicher Prüfung bleibt die Quelle erhalten und alte Fehlerhinweise in Kommentaren werden entfernt; mit „Nach der Prüfung fragen, wie mit ungültigen Quellen zu verfahren ist“ erscheint am Ende ein nach Fehlerursache gruppierter Bericht
- Die Seite „Prüfbericht“ filtert nach Fehlerursache, deaktiviert oder löscht im Stapel, exportiert den Bericht; alle Aktionen sind umkehrbar
- Der Filter „Ungültig“ prüft nur die Quellgruppe; Name, URL oder Kommentar mit diesem Wort werden nicht fälschlich markiert

**Lesen und Vorlesen**

- Umblätteranimationen, Schriften und Größen, Zeilen- und Absatzabstand, Hintergründe und Nachtmodus; lokale epub-/txt-/umd-Bücher und Offline-Cache
- System-TTS und Online-HTTP-TTS; Online-TTS unterstützt mehrere Stimmen (`speakVoice`-Variable, Rollen-Stimmen-Zuordnung) und eine Anzahl vorab zwischengespeicherter Absätze des nächsten Kapitels
- Kopfhörer-/Bluetooth-Medientasten steuern Wiedergabe/Pause, vorheriger/nächster Absatz und vorheriges/nächstes Kapitel

**Statistik, Notizen und Designs**

- Die Leseliste zeigt das heutige Lesepensum, den Fortschritt des Tagesziels, ein Balkendiagramm der letzten 7 Tage, aktive und aufeinanderfolgende Lesetage sowie die Top 5 der Bücher nach Lesezeit
- Lesenotizen: Auszüge und Anmerkungen, Ansicht nach Buch, Teilen, Bearbeiten/Löschen, Export als Markdown
- 10 voreingestellte Designs mit eigenen Farben und Hintergrundbildern; Design-Pakete lassen sich exportieren/importieren

**Satz und Schriften**

- Die Oberflächenschrift folgt standardmäßig dem System (ein Wechsel der ROM-Schrift ändert die ganze Oberfläche); umschaltbar auf das mitgelieferte Inter mit normalem/halbfettem Schnitt
- Überschriften und Zahlen in Newsreader / JetBrains Mono; die mitgelieferte chinesische Leseschrift ist LXGW WenKai, wird beim ersten Start automatisch entpackt

**Sprachen**

- Sprache jederzeit wechselbar, sofort wirksam: System folgen + Englisch, vereinfachtes Chinesisch, traditionelles Chinesisch, Französisch, Deutsch, Spanisch, Portugiesisch, Japanisch, Koreanisch, Russisch und Hindi — insgesamt 11 Sprachen
- Bei „System folgen“ werden regionale Varianten automatisch erkannt (vereinfachtes/traditionelles Chinesisch, brasilianisches/europäisches Portugiesisch); nicht unterstützte Systemsprachen fallen auf Englisch zurück

**Daten und Sicherheit**

- Kein Server, keine Telemetrie, keine Werbung und kein Analyse-SDK
- WebDAV- und lokale Sicherung; Vorschau der Datensätze vor dem Wiederherstellen; Datenbankschreibvorgänge in einer Transaktion mit Rollback
- Auf Tablets (sw600dp) Buchregal und Einstellungsbereich zweispaltig; das Bücherregal unterstützt ein kompaktes Raster

## Download

| Paket | ABI | Geräte |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | alle | Bei Unsicherheit wählen — größte Datei |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | Aktuelle gängige Smartphones |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | Ältere 32-Bit-Geräte |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | Emulatoren, wenige Tablets |
| `A-Legado_app_3.4.3_x86.apk` | x86 | Ältere Emulatoren |

Die Pakete erscheinen unter Assets auf der Release-Seite des GitHub-Repositorys und erfordern Android 5.0 oder neuer. Jede Version enthält außerdem `SHA256SUMS.txt` und das Obfuskierungs-Mapping `mapping-appRelease.zip`; die Versionshinweise nennen den SHA-256-Fingerabdruck des Signaturzertifikats zur Überprüfung der Download-Quelle.

Beim ersten Start ist die Quellenliste leer. Fügen Sie Quellen, die Sie rechtmäßig nutzen dürfen, über „Ich → Buchquellen → Importieren“ hinzu.

## Änderungsprotokoll

| Version | Zusammenfassung |
| --- | --- |
| **Unveröffentlicht** | Sprachwechsel in der App: System folgen + Englisch, vereinfachtes Chinesisch, traditionelles Chinesisch, Französisch, Deutsch, Spanisch, Portugiesisch, Japanisch, Koreanisch, Russisch, Hindi (11 Sprachen), Übersetzungen vervollständigt; neue Einträge für offizielle Release-Seite und Kontakt-E-Mail unter „Über“ |
| **3.4.3** | Vollständiger zweisprachiger Haftungsausschluss (Chinesisch–Englisch); integrierte Dritt-Abo- und Teilen-Einträge entfernt; README neu geordnet |
| **3.4.2** | Falschtreffer im Filter „Ungültig“ behoben (nur noch Gruppenzuordnung); alte Fehlerhinweise nach erfolgreicher Prüfung entfernt; Start-Symbol wieder im klassischen „Lesen“-Design |
| **3.4.1** | Quellen-Bericht als eigene Seite: Filter nach Ursache, Stapel-Deaktivierung/-Löschung, Export und Rückgängigmachen |
| **3.4** | Oberflächenschrift folgt dem System und umschaltbar auf mitgeliefertes Inter; Prüfung überspringt Web-Verifizierung und blockiert Web-Audio/Video; Lesestatistik und Tagesziele; Lesenotizen; Import/Export von Design-Paketen; Vorlesen mit mehreren Stimmen und Medientasten; Sicherung in einer Transaktion und Wiederherstellungsvorschau |
| **3.3** | Oberfläche neu gestaltet („warmes Papier + Tintennacht + Gold“); mitgelieferte Open-Source-Schriften; Stapelprüfung der Quellen; automatische Releases per CI |

## Bauen

Voraussetzungen: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper ist enthalten).

```bash
# 1. SDK-Pfad angeben
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Signierung konfigurieren (optional; ohne sie entstehen unsignierte Pakete)
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. Bauen (erzeugt 5 Pakete: je ABI plus universal)
./gradlew :app:assembleAppRelease
```

Werden Abhängigkeiten in Festlandchina langsam geladen, vor dem Bauen die Umgebungsvariable `GRADLE_CN_MIRROR=1` setzen, um inländische Spiegel zu bevorzugen (die CI nutzt stets die offiziellen Quellen). Ein-Schritt-Bau mit Prüfsummen: `powershell -File scripts\build-release.ps1`.

Einzige Quelle der Versionsnummer ist `version.properties` (`versionName` / `versionCode`); Gradle und CI lesen beide daraus.

## Kontinuierliche Integration

| Workflow | Auslöser | Inhalt |
| --- | --- | --- |
| `CI` | Push, Pull Request | Release-Variante bauen → Unit-Tests → Markenspuren-Scan; statische Prüfungen nur zur Information |
| `Release` | Push von `v*`-Tags | Signierung wiederherstellen → 5 Pakete bauen → Prüfsummen sammeln → Release erstellen und Dateien hochladen |

`Release` benötigt die Repository-Secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Projektstruktur

```text
app/                Hauptmodul (Kotlin, Paket com.alegado.reader)
modules/book/       E-Book-Analyse (epub / umd)
modules/rhino/      Hülle für die Rhino-JS-Engine
modules/web/        Web-Bücherregal (optional)
scripts/            Veröffentlichungsskripte
```

Lizenzen und Herkunft der mitgelieferten Schriften stehen in `app/src/main/assets/字体说明.md`; alle unter der SIL Open Font License 1.1.

## Rechtskonformität und Haftungsausschluss

- Dieses Projekt ist ein **lokales Lesewerkzeug**: Es stellt keine Bücher oder audiovisuellen Inhalte bereit, speichert oder verbreitet sie nicht und hat keinen Inhaltsserver; der Autor kann die Inhalte von Drittseiten weder kontrollieren noch prüfen.
- Alle Quellen und Feed-Regeln importiert oder schreibt der Nutzer selbst; er muss deren Rechtmäßigkeit und die Rechtmäßigkeit seines Handelns sicherstellen und trägt die Folgen.
- Bitte unterstützen Sie legale Ausgaben. Die Nutzung der Software zum Erlangen oder Verbreiten rechtsverletzender Inhalte, zur Umgehung technischer Schutzmaßnahmen oder zum Scrapen oder Angreifen von Drittseiten ist untersagt.
- Rechteinhaber, die Code, Dokumentation oder Material in diesem Repository für rechtsverletzend halten, können über ein Issue Eigentumsnachweis und Fundstelle einreichen; der Autor wird gesetzeskonform handeln.

Die vollständigen Bedingungen (einschließlich Nutzerentschädigung, Haftungsbeschränkung, Open-Source-Lizenz und Benachrichtigungspflichten) stehen im **[Haftungsausschluss (Chinesisch–Englisch)](app/src/main/assets/disclaimer.md)**, auch in der App unter „Ich → Über → Haftungsausschluss“. Dieser Haftungsausschluss ist keine Rechtsberatung.

## Danksagung

Dieses Projekt ist aus dem Open-Source-Projekt [gedoor/legado](https://github.com/gedoor/legado) optimiert. Dank an den ursprünglichen Autor und die Mitwirkenden der Community sowie an die Autoren aller mitgelieferten Open-Source-Schriften.

## Lizenz

Dieses Projekt enthält Code aus einem GPL-3.0-lizenzierten Open-Source-Projekt und wird insgesamt unter **GPL-3.0** veröffentlicht. Ursprüngliche Urheberrechts- und Lizenzhinweise bleiben in `LICENSE` und `app/src/main/assets/LICENSE.md` erhalten und dürfen nicht entfernt werden; bei Weitergabe sind die Pflichten der GPL-3.0 zu beachten.