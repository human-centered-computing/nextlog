# NextLog · Authorized event to operational evidence

[English](WORKFLOW.md) · [Türkçe](WORKFLOW.tr.md) · [Module page](../README.md)

**Local product source; no new deployment checked.** This documentation change is not evidence of a new runtime test or deployment.

![Workflow and stop condition](../assets/workflow.en.svg)

## Algorithm

1. **Choose the correct event type.** Use `/api/application-logs` for operational logs, `/api/audit-events` for audit events, and `/api/developer-incidents` for incident work. Do not use one as proof of the others.
2. **Submit only necessary authorized data.** Supply relevant source, event time, correlation and scope under the established access policy. Do not include secrets, raw private payloads, or unrelated personal data.
3. **Query within the permitted scope.** Apply permitted module/time filters and report the observed subset. Preserve a missing record or time gap rather than inferring an event.
4. **Handle an incident separately.** Authorized operators use the incident lifecycle for read, action, resolution or reopening. A dashboard count and an action record mean different things.
5. **Present traceable evidence.** Record the listed source revision and the known gap. Keep raw logs restricted and separate operational evidence from NextAudit verification, approvals and human benefit.

## Stop condition

**Record unavailable or unauthorized.** Mark the gap; do not reconstruct.

## Proposed acceptance checks

- A synthetic incident and its operational log remain distinguishable.
- A review marks an unavailable event record as unknown, not as zero events.
- Public support evidence contains no raw restricted data.

## Sources and scope

- Reviewed `main` commit: `7787a61be1d80ce8c839a61727ebdebbfd59c590`.
- [Product README](../README.md)
- [NextLog analysis](https://github.com/human-centered-computing/nextroadmap/blob/main/NextLog/ANALYSIS.md)
