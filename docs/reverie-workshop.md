# reverie: iphone-only build workshop

This branch is based on `reverie-collection` at `636865a63443a9ac756edfc9468f1c768c049e65`, the latest customization branch on GitHub as of 2026-12-25. It does not include unpushed local changes.

## Why the previous build failed

[Run 51027932469](https://github.com/allshyn6/reverie/actions/runs/51027932469) was launched on `reverie-baseline`. All four attempts (jobs 157544317249, 157562377031, 157576308211 and 157916297196) ended after around 15 minutes with runner ID 0, no runner name and no job steps. The compiler never ran. The logs could not be retrieved. [Other users reported the same issue](https://github.com/actions/runner-images/issues/15291) on the standard xcode-27 pool on December 22. This is evidence of an allocation problem, not proof of exactly why GitHub could not assign a Mac.

[GitHub's standard runner reference](https://docs.github.com/en/actions/reference/runners/github-hosted-runners) lists xcode-27 as a free Apple Silicon pool for public repositories. [The installed software list](https://github.com/actions/runner-images/blob/main/images/macos/xcode-27-arm64-Readme.md) lists Xcode 27.2. Do not switch to an older SDK, an Intel machine, or a paid larger machine just to avoid a queue problem.

## Manual steps (only after permission)

1. Open [Actions](https://github.com/allshyn6/reverie/actions/workflows/ios-ipa.yml) in your browser while signed into GitHub.
2. Choose **Run workflow**, select branch **reverie-ios-workshop**, then mode **probe**. Verify the selected branch before running. Never select dev or main for this workshop.
3. A probe checks that GitHub assigned an Apple Silicon Mac and that Xcode 27.2 is available. It does not download or compile the application.
4. Read the workflow summary. If it says no Mac was assigned, try a probe later. Do not repeatedly queue jobs or change the app to fix a scheduling problem. A report job on a standard Linux machine attempts to classify failures even when the Mac never starts; if the entire workflow is canceled, even that report might not run. In that case inspect the Mac job details.
5. With a successful probe and separate approval, select the same branch and mode **build**. It uses the existing full build flow, JDK 21, pinned core submodule, Kotlin/Native release cache and Xcode 27.2. The Mac pool has just 7 GB RAM, so the existing limited heap and worker count are preserved. A probe does not guarantee the next Mac allocation or compilation.
6. A successful build produces **ios-ipa** under Artifacts, downloadable for 3 days. The download includes an unsigned IPA, its SHA-256 checksum and build-info.txt. On an installed copy, open Settings > About us > reverie build and compare the identifier with build-info.txt. It identifies the exact commit, GitHub run and attempt. Mac-local builds without an explicit REVERIE_BUILD_ID say local-untracked and are not claimed to match a remote commit.
7. If GitHub does not display the branch-specific mode selector (the upstream default branch may still have the old dispatch definition), stop: don't run the default branch. An approved API dispatch using this branch and mode is another option. No default-branch edits are included here.

## Safety and limitations

- This branch's workflow is manual-only. Other workflows on the base build only on dev/main pushes or pull requests; do not open a pull request to dev merely to test this branch.
- No app bundle identifier or upstream version, entitlements policy, database format, playback logic, or account data is changed. The packaged metadata contains a new build identifier only. The IPA is unsigned for personal device installation, just as before; ad-hoc packaging does not use Apple signing credentials.
- Existing optional service configuration remains as before. Public workflow artifacts can be downloaded by signed-in readers; do not add private service keys to the public build. Absent optional credentials may disable associated service integrations.
- No claim of a successful remote build, real-device update or preservation of an existing installation can be made until tested. An in-place update needs the same final signing team and app identifier; back up personal data before changing installation tools.
- If build mode fails, read the first failed stage and its log. No automated reruns, paid fallback, releases, uploads to preview providers, or signing operations are triggered by this branch creation.
