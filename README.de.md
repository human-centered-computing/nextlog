[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextLog

[Ablauf und Algorithmus (Englisch)](docs/WORKFLOW.md)

**NextLife-Modul.**

![NextLog: Protokolliert Betriebsereignisse](assets/module-cover.webp)

## Rolle in NextLife

Protokolliert autorisierte Betriebs- und Sicherheitsereignisse. Ein Protokoll ist kein Nachweis eines Nutzens für Menschen.

### Umfang und Schutzmaßnahmen

Nur notwendige Ereignisdaten verwenden und den Zugriff auf Protokolle beschränken. Ein Protokoll belegt keinen Nutzen für Menschen.

## Zugehörige Module

- [NextRole](https://github.com/human-centered-computing/nextrole/blob/main/README.de.md) · Legt fest, wer welche Handlungen in welchem Rahmen ausführen darf.
- [NextAI](https://github.com/human-centered-computing/nextai/blob/main/README.de.md) · Gemeinsame Infrastruktur für Modelle und Werkzeuge. Sie prüft vor einer Handlung die Berechtigung und die erforderliche Freigabe.
- [NextAudit](https://github.com/human-centered-computing/nextaudit/blob/main/README.de.md) · Prüft Nachweise und die jeweils konkrete Fassung unabhängig. Es trifft keine Freigabeentscheidungen.

## Vorhandene Dokumentation

> Implementierung und lokales Compose-Projekt verbleiben derzeit im Framework; Quellcodeübertragung und Validierung sind gesonderte Arbeiten. Dieses Repository belegt keine lauffähige Bereitstellung.
>
> [Quellspezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextLog/README.de.md) · [Planung und Analyse](https://github.com/human-centered-computing/nextroadmap/tree/main/NextLog)

> **Lokalisierungsstandard:** Englisch ist die maßgebliche Standard- und Ausweichsprache; Deutsch, Türkisch und Arabisch sind obligatorische auswählbare Übersetzungen. Bestehende zusätzliche Sprachen können beibehalten werden. Siehe [HCC-Richtlinie](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

## Rolle in NextLife

![NextLog: Protokolliert Betriebsereignisse. Beschränkter Protokollzugriff.](assets/module-relationships.de.svg)

## Repository und Modulabhängigkeiten

- **Eigenständiges Produkt-Repository:** [NextLog](https://github.com/human-centered-computing/nextlog)
- [Framework-Repository-Katalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.de.md)

**Verbundene Module und Repositories (Entwurfsreferenzen, kein Nachweis laufender Integrationen):**

- [NextID](https://github.com/human-centered-computing/nextid) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextID/README.de.md)
- [NextRole](https://github.com/human-centered-computing/nextrole) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextRole/README.de.md)
- [NextMonitor](https://github.com/human-centered-computing/nextmonitor) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextMonitor/README.de.md)
- [NextAudit](https://github.com/human-centered-computing/nextaudit) · [Framework-Spezifikation](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAudit/README.de.md)

## Zweck

NextLog ist der NextLife-Anwendungsarbeitsbereich für Anwendungsprotokolle, betriebliche Telemetrie, Fehleruntersuchung und Erfassung von Sicherheitsereignissen.

## Entwurfs- und Abnahmekriterien (vorgeschlagen)

Definieren Sie strukturierte Ereignisse, Schwärzung sensibler Daten, Aufbewahrung und Zugriff nach dem Prinzip der geringsten Rechte. Betriebsprotokolle sind von unabhängigen Audit-Nachweisen zu unterscheiden.

## Architektur

Anwendungsspezifische Konfiguration, Schnittstellen und Integrationen gehören hierher. Gemeinsame Open-Source-Core-Komponenten bleiben unabhängig versioniert und werden über den zentralen [Core-Katalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/Core/README.md) referenziert, statt in dieses Modul kopiert zu werden.

## Bestehende Arbeiten und lokale Implementierung

Der [persönliche NextLife-Anwendungsarbeitsbereich](https://github.com/muratdelen/NextLife/tree/main/apps/NextLog) bleibt als historische Referenz erhalten. Abhängigkeiten, Lizenzen, Datenschutz und Geheimnisse sind vor weiteren Migrationen zu prüfen.

Dieser Arbeitsbereich enthält nun ein eigenständiges Compose-Projekt. Die Oberfläche wird aus `../NextLife/frontend` mit modulspezifischer Laufzeitkonfiguration aus dem privaten NextConfig gebaut. Jede Bereitstellung hat ein eigenes Netzwerk und einen eigenen Lebenszyklus. NextID wird über eine URL statt einer modulübergreifenden Compose-Abhängigkeit erreicht.

NextLog baut das private Protokollierungsprodukt des Nutzers in `backend/`, migriert aus der Revision f8b19a813c419a636af01ccd95b5c187473301f2 unter Erhalt von Eigentum und Herkunft. Es ist kein Open-Source-Core eines Dritten.

Die Harran-Konfiguration wird ausschließlich in [NextConfig](https://github.com/human-centered-computing/nextconfig/tree/main/harran.edu.tr) verwaltet. Verwenden Sie dessen `scripts/module.sh`. Siehe [Migrationsherkunft](https://github.com/human-centered-computing/nextlife-framework/blob/main/migration-provenance.json). Die lokalen SSO/API-Prüfungen vom 30. November 2026 wurden als erfolgreich gemeldet; keine Produktionsumstellung wird behauptet. Implementierung und lokales Compose-Projekt verbleiben derzeit im Framework; Quellcodeübertragung und Validierung sind gesonderte Arbeiten. Dieses Repository belegt keine lauffähige Bereitstellung.
