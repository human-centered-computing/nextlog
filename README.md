# NextLog

[English](README.md) · [Deutsch](README.de.md) · [Türkçe](README.tr.md) · [العربية](README.ar.md)

> The implementation and local Compose project currently remain in the Framework; standalone source transfer and validation are separate work. This repository does not claim a working deployment.
>
> [Source specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextLog/README.md) · [Planning and analysis](https://github.com/human-centered-computing/nextroadmap/tree/main/NextLog)

> **Localization standard:** English is the canonical, default and fallback language; German, Turkish and Arabic are required selectable translations. Existing additional languages may be retained. See [HCC policy](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

## Repository and module dependencies

- **Independent product repository:** [NextLog](https://github.com/human-centered-computing/nextlog)
- [Framework repository catalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.md)

**Related modules and repositories (design references; not proof of runtime integration):**

- [NextID](https://github.com/human-centered-computing/nextid) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextID/README.md)
- [NextRole](https://github.com/human-centered-computing/nextrole) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextRole/README.md)
- [NextMonitor](https://github.com/human-centered-computing/nextmonitor) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextMonitor/README.md)
- [NextAudit](https://github.com/human-centered-computing/nextaudit) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAudit/README.md)

## Purpose

NextLog is the NextLife application workspace for application logs, operational telemetry, error investigation, and security event collection.

## Design and acceptance criteria (proposed)

Define structured events, sensitive-data redaction, retention and least-privilege access. Distinguish operational logs from independent audit evidence.

## Architecture

Application-specific configuration, interfaces, and integrations belong here. Shared open-source Core components should remain independently versioned and be referenced through the central [Core catalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/Core/README.md), rather than copied into this module.

## Existing work and local implementation

The [personal NextLife app workspace](https://github.com/muratdelen/NextLife/tree/main/apps/NextLog) remains a historical reference. Review dependencies, licenses, privacy and secrets before further migration.

This workspace now includes an independent Compose project. The interface is built from `../NextLife/frontend` with a module-specific runtime configuration supplied by private NextConfig. Each deployment has its own network and lifecycle. NextID is reached by URL rather than a cross-module Compose dependency.

NextLog builds the user-owned private logging product in `backend/`, migrated from source revision f8b19a813c419a636af01ccd95b5c187473301f2 with source ownership and provenance retained. It is not a third-party open-source Core.

Harran configuration is maintained only in [NextConfig](https://github.com/human-centered-computing/nextconfig/tree/main/harran.edu.tr). Use its `scripts/module.sh` launcher. See [migration provenance](https://github.com/human-centered-computing/nextlife-framework/blob/main/migration-provenance.json). Local SSO/API checks were reported successful on 30 November 2026; no production cutover is claimed. The implementation and local Compose project currently remain in the Framework; standalone source transfer and validation are separate work. This repository does not claim a working deployment.
