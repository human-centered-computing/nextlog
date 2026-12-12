[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextLog

[Workflow and algorithm](docs/WORKFLOW.md)

**NextLife module.**

![NextLog: Records operational events](assets/module-cover.webp)

## Role in NextLife

Records authorized operational and security events. A log does not prove human benefit.

### Scope and safeguards

Use only necessary event data and restrict access to records. A log does not establish that people benefited.

## Related modules

- [NextRole](https://github.com/human-centered-computing/nextrole/blob/main/README.md) · Defines who may do what and within which scope.
- [NextAI](https://github.com/human-centered-computing/nextai/blob/main/README.md) · Shared infrastructure for models and tools; it checks authorization and required approval before actions.
- [NextAudit](https://github.com/human-centered-computing/nextaudit/blob/main/README.md) · Independently checks evidence and exact revisions; it does not decide approvals.

## Existing documentation

> Product source and Docker packaging now live in this repository. Harran deployment configuration is loaded from NextConfig; Framework owns the specification. Local domain validation is recorded in the deployment runbook.
>
> [Source specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextLog/README.md) · [Planning and analysis](https://github.com/human-centered-computing/nextroadmap/tree/main/NextLog)

> **Localization standard:** English is the canonical, default and fallback language; German, Turkish and Arabic are required selectable translations. Existing additional languages may be retained. See [HCC policy](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

## Place in NextLife

![NextLog: Records operational events. Restricted access to records.](assets/module-relationships.en.svg)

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

This workspace now includes an independent Compose project. The interface is built from the shared NextLife product source with a module-specific runtime configuration supplied by private NextConfig. Each deployment has its own network and lifecycle. NextID is reached by URL rather than a cross-module Compose dependency.

NextLog builds the user-owned private logging product in `backend/`, migrated from source revision f8b19a813c419a636af01ccd95b5c187473301f2 with source ownership and provenance retained. It is not a third-party open-source Core.

Harran configuration is maintained only in [NextConfig](https://github.com/human-centered-computing/nextconfig/tree/main/harran.edu.tr). Use its `scripts/module.sh` launcher. See [migration provenance](https://github.com/human-centered-computing/nextlife-framework/blob/main/migration-provenance.json). Local SSO/API checks were reported successful on 30 November 2026; no production cutover is claimed. Product source and Docker packaging now live in this repository. Harran deployment configuration is loaded from NextConfig; Framework owns the specification. Local domain validation is recorded in the deployment runbook.

## Build and Docker run

```bash
docker build -t hcc/nextlog:local .
# Institution configuration and one-command startup:
cd ../nextconfig/harran.edu.tr/NextLog
./run.sh up -d --build
# After preparation, the equivalent Docker command is:
docker compose --env-file .runtime/deployment.env -f docker-compose.yml up -d --build
```

Source is fetched from the independent HCC repositories at revisions pinned by private NextConfig. Run the institution launcher rather than supplying demo passwords. TLS keys and credentials are runtime-only; human records stay in private databases. See `README.tr.md` for Turkish commands.

## Complete source-to-institution deployment

Clone the HCC `nextconfig` repository beside this product, then use its institution launcher. It fetches pinned product sources from HCC and builds images without any dependency on the previous NETXLIFE directory.

```bash
cd ../nextconfig/harran.edu.tr/NextLog
./run.sh up -d --build
```

The canonical local URLs are `https://nextlife.harran.edu.tr` and `https://nextid.harran.edu.tr`. Initial local hostname and certificate installation requires the operating-system administrator step documented in NextConfig. Existing databases are preserved; changing a realm image does not overwrite an existing realm automatically.

## How an audit event is recorded

```mermaid
flowchart TD
    A["Receive and validate an audit event"] --> B["Normalize action and fill missing event fields"]
    B --> C["Mask sensitive values in message, metadata and actor email"]
    C --> D["Persist the audit event"]
    D --> E["Return the created event"]
    D -.-> F["Authorized views query stored events"]
```

[Audit controller](backend/src/main/java/com/muratdelen/nextlog/audit/AuditEventController.java) · [Integration tests](backend/src/test/java/com/muratdelen/nextlog/NextLogApiIntegrationTest.java)

This diagram describes the implementation in this repository. It is not a deployment or browser acceptance claim.
