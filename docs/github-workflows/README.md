# GitHub workflows (owner activation required)

The GitHub App integration has no `workflows` permission
(creating `.github/workflows/*.yml` via the connector returns
`403 Resource not accessible by integration`), so these workflow files are
delivered here instead of under `.github/workflows/`.

Owner: either grant the app the Workflows permission, or move each `*.yml`
in this folder to `.github/workflows/` (same filenames) in the GitHub web
UI. Until then this automation is **not active**.

- `issue-checklist-guard.yml` — reopens closed issues that still contain
  unchecked task-list items or open sub-issues (on close + daily sweep).
- `branch-cleanup.yml` — deletes only provably merged branches (merged PR
  in this repo + branch tip unchanged since merge). Never deletes `main`,
  the default branch, protected branches, branches with an open PR, or
  unmerged branches. Also enable "Automatically delete head branches"
  under Settings > General > Pull Requests.

## Egress for hasky.mariadb.org

`archive.mariadb.org` redirects every file to `hasky.mariadb.org` since
November 2026. The code allowlist permits that host, and the harden-runner
egress lists in `managed-mariadb.yml`, `network-smoke.yml`,
`operations.yml` (systemd job) and `cloud-e2e-live.yml` carry the matching
line after `archive.mariadb.org:443`:

```yaml
            hasky.mariadb.org:443
```
