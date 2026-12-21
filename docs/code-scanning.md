# Code and dependency scanning

Every pull request and every night, CI runs these scanners. All of them are free. A finding fails
the check; it is fixed, or allowed in the scanner's own file with a reason (and an expiry date where
the tool supports one), so each exception shows up in review.

| Scanner | What it checks | Workflow | Configuration |
|---|---|---|---|
| CodeQL (`security-and-quality`) | Java and Kotlin code, workflows | `codeql.yml` | `codeql.yml` |
| Semgrep | Java, workflows, secrets (registry rule sets) | `code-scanners.yml` | rule sets in the workflow, `// nosemgrep: <rule>` with a reason |
| OSV-Scanner | known vulnerabilities of all Gradle dependencies (`gradle/verification-metadata.xml`) | `code-scanners.yml` | `osv-scanner.toml` |
| OWASP Dependency-Check | the same from the NVD, on the shipped jar | `code-scanners.yml` | needs `NVD_API_KEY` |
| SonarCloud | bugs, vulnerabilities, hotspots, smells, coverage, duplication | `code-scanners.yml` | `sonar-project.properties`, needs `SONAR_TOKEN` |
| Snyk | dependencies and code (Snyk Code) | `code-scanners.yml` | needs `SNYK_TOKEN` |
| Dependency review | new vulnerable or unlicensed dependencies in a pull request | `dependency-review.yml` | |
| Secrets, containers, SBOM | gitleaks, TruffleHog, Hadolint, Trivy, Syft, Grype | `secrets-and-containers.yml` | `.gitleaks.toml`, `.hadolint.yaml`, `.grype.yaml`, `.trivyignore.yaml` |
| Workflows and infrastructure | actionlint, zizmor, Checkov, ZAP baseline | `static-checks.yml`, `zap-baseline.yml` | `.zap/rules.tsv` |

Results of CodeQL, Semgrep, OSV-Scanner, Trivy, Grype and Checkov appear under *Security, Code
scanning* of the repository.

## Steps only the owner can do

SonarCloud, Snyk and the NVD key need an account. Until the secret exists, the job ends green with
a notice in its log; it never claims a clean scan.

1. **SonarCloud.** Sign in at sonarcloud.io with GitHub, import `VectoDE/VectolynCloud` (free for
   public repositories), switch off *Automatic Analysis* (Administration, Analysis Method), create a
   token (My Account, Security) and store it as repository secret `SONAR_TOKEN`. If SonarCloud
   proposes another organisation or project key than the ones in `sonar-project.properties`,
   change the file. Set the quality gate under *Quality Gates*: on new code, coverage at least 80 %,
   duplication at most 3 %, all ratings A, no unreviewed security hotspots.
2. **Snyk.** Sign in at snyk.io with GitHub (free plan), copy the *Auth Token* from Account
   Settings and store it as repository secret `SNYK_TOKEN`.
3. **NVD API key.** Request a free key at nvd.nist.gov/developers/request-an-api-key (it arrives by
   e-mail) and store it as repository secret `NVD_API_KEY`.
4. After the secrets exist, run the workflow *Code and dependency scanners* once with *Run workflow*
   and check that the three jobs ran instead of printing a notice.

## Exceptions

`osv-scanner.toml` holds the one allowed advisory (commons-lang 2.6, test scope, no fixed release)
with an expiry date. See also [dependency-verification.md](dependency-verification.md).

## Triage of code scanning alerts

An alert is shown with the level the tool wrote into its SARIF report. Only some tools set a
GitHub severity (`security_severity_level`); the rest keep their own level words. This is how they
map, and what a decision on them means:

| Tool | Reported level | Treated as | Meaning |
|---|---|---|---|
| CodeQL, security query | `error` (with `security_severity_level`) | high or critical | a real code finding; fix it, or dismiss only with a written false-positive reason |
| CodeQL, quality query | `warning` | medium | correctness or reliability; fix it or justify it |
| CodeQL, quality query | `note` | informational | a hint without security impact; a provably unreachable parse may be dismissed with the guard that makes it unreachable |
| Checkov | `warning` | medium | policy check of workflows and Dockerfiles; fix it or add `# checkov:skip=<ID>: <reason>` in the file. Checkov reports paths relative to its mount point, so `tf/.github/...` is `.github/...` in the repository |
| OpenSSF Scorecard | `high` | process finding | a repository setting or history, not code; see [openssf.md](openssf.md) |
| Grype, Trivy (image) | CVSS of the advisory | per CVSS | a package of the base image; fixed by refreshing the pinned base image digest |
| Trivy (license) | `note` | informational | a license of a dependency; allowed only through `.trivyignore.yaml` with a statement |

Dismissal rules:

- An alert is dismissed only with a written reason in its comment, one alert at a time. No bulk
  dismissal, no silent closing.
- The reason names why the alert does not apply (the guard, the version bound, the test scope) or
  what remains open and where it is documented. It repeats when the same reason applies to several
  alerts of one rule.
- Container CVEs are not dismissed while the base image can be refreshed: the pinned digest of
  `cloud/dist/docker/Dockerfile` is updated and the next scan shows whether they are gone. Only a
  CVE without a fixed package version is dismissed, with the upstream link.
- License findings are allowed only for one path and one license, with a statement in
  `.trivyignore.yaml`. Vulnerability exceptions are documented per advisory in `.grype.yaml` and
  `.trivyignore.yaml`.
- A dismissal is reviewed again when the tool version or the code changes; it stays visible with
  its reason in the code scanning list.


