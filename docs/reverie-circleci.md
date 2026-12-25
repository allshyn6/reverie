# reverie: circleci workshop (free plan only)

This is an isolated alternative to GitHub Actions, based on reverie-ios-workshop at 84c3c1dc85ea54259f09d76af759ab5addc010c0. No app source, GitHub workflow, signing credentials, app identifier, or user data migration is changed here.

## Set up in the CircleCI web app (do not run yet)

- Confirm your CircleCI organization is on the $0 Free plan, no billing/payment method, and the Mac allowance is available. The M4 Pro Medium is included in the Free plan: 30,000 credits / 200 credits per Mac minute = up to 150 minutes per month before ancillary use.
- Use the installed GitHub App, scoped to allshyn6/reverie. Configure an existing config file: .circleci/config.yml, from reverie-circleci-workshop. Select the same branch and repository for checkout. If the setup offers to commit a starter file, add an automatic trigger, or start a first build, stop. Do not choose that option. Remove or leave disabled all push, PR, webhook and schedule triggers before requesting a manual run.
- The config separately guards against accidental execution: mode defaults to off, and both workflows require the API event (manual button/API) and exact checkout branch. Ordinary push/PR/schedule events cannot start a job even if a trigger exists. A UI-created pipeline record is not necessarily an allocated Mac. Do not set up scheduled/API automation with mode parameters.
- A manually requested probe and a full build require separate approval. No automatic retries, paid machines, or publishing are configured.

## Approved connection check

Only after explicit approval: Pipelines > Trigger Pipeline. Select the correct config and checkout repo/branch (both reverie-circleci-workshop). Set mode to probe; leave reuse_cache false. The probe only checks the Mac architecture, exact Xcode version and iOS SDK, and writes a diagnostic file. It does not check out or compile app source, install Java or access signing credentials. It can fail before any steps start if CircleCI cannot allocate a Mac; inspect the job status.

## Approved full build

Only after separate approval and checking the remaining allowance: same branch and mode build. Java 21 is installed if absent (Microsoft OpenJDK via Homebrew) and checked before the existing framework build. The original KotlinRelease/Gradle parameters, pinned recursive core submodule, unsigned Xcode archive and original IPA packaging are retained. No Apple account or certificates are imported. Optional Last.fm, Discord and Sentry keys are deliberately blank: GitHub secrets are not copied to CircleCI. Any later key configuration needs separate approval and public artifact risk review.

The CircleCI image lists Java 27, not Java 21. It also does not establish that the Android SDK required by some shared Gradle configuration is installed. If Gradle reports an Android SDK requirement, review the exact error and obtain approval for any additional setup; do not downgrade the app. No real build is yet verified.

Default reuse_cache=false avoids spending storage/transfer credits on first build. With separate approval and sufficient free capacity, set reuse_cache=true on a subsequent build to restore/save the Kotlin/Native toolchain, Gradle wrapper and dependency downloads. Cache uses one-day retention and a key tied to tools and dependencies; no project build outputs, local.properties or credentials are cached. A cold cache takes longer. The free storage/transfer allowances can reduce effective compute time. Keep billing disabled and check remaining allowance before every run. No paid fallback.

## Download and troubleshoot

- CircleCI job > Artifacts > diagnostics: preflight, stage logs, result.txt (when the job ran far enough to produce it).
- For successful builds, Artifacts > ios-ipa: verified unsigned IPA, sha256.txt, build-info.txt.
- In the installed app, Settings > About us > reverie build must match build-info.txt. The identifier is source commit prefix plus CircleCI job number.
- Errors: inspect the first failed step, not skipped later steps. An allocation failure cannot produce an in-job report; a canceled/timed-out job may not upload diagnostic files.
- The IPA still requires signing using the existing personal device installation method. Same final app ID/signing team are necessary for in-place updates; back up data first. Do not delete the current app or change signing credentials. Real-device compatibility and user data retention remain untested.

References: https://circleci.com/pricing/ ; https://circleci.com/pricing/price-list/ ; https://circleci.com/docs/guides/orchestrate/github-trigger-event-options/ ; https://discuss.circleci.com/t/xcode-27-2-released/55110 .
