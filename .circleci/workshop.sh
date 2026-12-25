#!/usr/bin/env bash
# Called only by the manually gated CircleCI build workflow.
set -euo pipefail
mkdir -p workshop-report
report_dir=workshop-report

stage=${1:-}
case "$stage" in
  prepare|kotlin|archive|package|report) ;;
  *) echo "ERROR: invalid workshop stage"; exit 2 ;;
esac

if [ "$stage" = report ]; then
  {
    echo "reverie iOS workshop"
    echo "source: ${EXPECTED_SOURCE:-unknown}"
    echo "branch: ${CIRCLE_BRANCH:-unknown}"
    echo "CircleCI job: ${CIRCLE_BUILD_URL:-unknown}"
    if [ -f "$report_dir/package.ok" ]; then
      echo "SUCCESS: verified unsigned IPA; look under ios-ipa."
      echo "This file still needs personal device signing before installation."
    else
      echo "INCOMPLETE: no verified IPA."
      echo "Open the first failed stage in CircleCI and its corresponding diagnostic log."
      echo "If a Mac never started, no diagnostic files can be created."
    fi
    for step in prepare kotlin archive package; do
      if [ -f "$report_dir/$step.ok" ]; then
        echo "$step: passed"
      elif [ -f "$report_dir/$step.log" ]; then
        echo "$step: started but not completed; inspect $step.log"
      else
        echo "$step: not reached"
      fi
    done
  } | tee "$report_dir/result.txt"
  exit 0
fi

# Capture exit status through tee, including errors before compilation.
(
  set -euo pipefail
  test "${CIRCLE_BRANCH:-}" = "${WORKSHOP_BRANCH:-reverie-circleci-workshop}"
  test "$(git rev-parse HEAD)" = "${EXPECTED_SOURCE:?missing expected source revision}"
  test "$(uname -m)" = arm64
  export DEVELOPER_DIR=/Applications/Xcode-27.2.app/Contents/Developer
  test "$(xcodebuild -version | head -n 1)" = "Xcode 27.2"
  case "$stage" in
    prepare)
      git submodule sync --recursive
      git submodule update --init --recursive
      git submodule status --recursive
      if git submodule status --recursive | grep -qE '^[+U-]'; then
        echo "ERROR: a pinned dependency is missing or different."; exit 1
      fi
      test -x ./gradlew
      if ! /usr/libexec/java_home -v 21 >/dev/null 2>&1; then
        HOMEBREW_NO_AUTO_UPDATE=1 brew install --cask microsoft-openjdk@21
      fi
      export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
      export PATH="$JAVA_HOME/bin:$PATH"
      java -version
      java_major="$(java -XshowSettings:properties -version 2>&1 | awk '/java.specification.version =/ {print $NF; exit}')"
      test "$java_major" = 21 || { echo "ERROR: Java 21 is required."; exit 1; }
      # Cache only toolchain/dependency directories, not app outputs, secrets or credentials.
      # Include all tracked dependency inputs, core revision and actual tools in key.
      python3 - <<'PY'
import hashlib, pathlib, subprocess
def run(*args):
    return subprocess.check_output(args)
h = hashlib.sha256()
for cmd in (("xcodebuild", "-version"), ("java", "-version"), ("git", "submodule", "status", "--recursive")):
    h.update(subprocess.check_output(cmd, stderr=subprocess.STDOUT))
for raw in sorted(run("git", "ls-files", "-z").split(b"\0")):
    if not raw:
        continue
    path = pathlib.Path(raw.decode())
    if path.name.endswith((".gradle.kts", ".gradle", ".toml", ".properties")) and path.is_file():
        h.update(raw + b"\0" + path.read_bytes() + b"\0")
pathlib.Path(".circleci/cache-key.txt").write_text(h.hexdigest() + "\n")
PY
      # Existing workflow uses full build and optional integration keys.
      # Do not transfer GitHub secrets or populate private credentials in a public artifact.
      printf '\nisFullBuild=true\n' >> gradle.properties
      printf '%s\n' 'SENTRY_DSN_IOS=' 'LASTFM_API_KEY=' 'LASTFM_SECRET=' 'DISCORD_CLIENT_ID=' > local.properties
      echo "Optional service keys not transferred; associated services may be unavailable."
      echo "Android SDK (if present): ${ANDROID_HOME:-${ANDROID_SDK_ROOT:-not set}}"
      echo "If Gradle requires Android SDK 37.2 during configuration, stop and review that error; do not downgrade dependencies."
      ;;
    kotlin)
      export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
      export PATH="$JAVA_HOME/bin:$PATH"
      export REVERIE_BUILD_ID="$(git rev-parse HEAD | cut -c1-12)-cc${CIRCLE_BUILD_NUM:?missing CircleCI job number}"
      echo "Build identifier: $REVERIE_BUILD_ID"
      python3 scripts/build-ios-framework.py :iosFramework:linkReleaseFrameworkIosArm64 \
        -Pkotlin.native.binary.enableReleaseBinaryCache=true \
        "-Dorg.gradle.jvmargs=-Xmx4g -XX:+UseParallelGC" --max-workers=2
      ;;
    archive)
      export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
      export PATH="$JAVA_HOME/bin:$PATH"
      export REVERIE_BUILD_ID="$(git rev-parse HEAD | cut -c1-12)-cc${CIRCLE_BUILD_NUM:?}"
      xcodebuild archive \
        -project iosApp/SimpMusic.xcodeproj -scheme SimpMusic \
        -configuration Release -destination 'generic/platform=iOS' \
        -archivePath build/ios/SimpMusic.xcarchive \
        CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" \
        AD_HOC_CODE_SIGNING_ALLOWED=YES SKIP_KOTLIN_BUILD=YES
      ;;
    package)
      export REVERIE_BUILD_ID="$(git rev-parse HEAD | cut -c1-12)-cc${CIRCLE_BUILD_NUM:?}"
      app="$(find build/ios/SimpMusic.xcarchive/Products/Applications -maxdepth 1 -name '*.app' -type d | head -n 1)"
      test -n "$app" || { echo "ERROR: No .app in archive"; exit 1; }
      version="$(python3 -c 'import tomllib; print(tomllib.load(open("gradle/libs.versions.toml", "rb"))["versions"]["version-name"])')"
      name="reverie-$version-$REVERIE_BUILD_ID-unsigned.ipa"
      rm -rf build/ios/Payload
      mkdir -p build/ios/Payload dist
      cp -R "$app" build/ios/Payload/
      signed="build/ios/Payload/$(basename "$app")"
      /usr/libexec/PlistBuddy -c "Add :ReverieBuildID string $REVERIE_BUILD_ID" "$signed/Info.plist"
      test "$(/usr/libexec/PlistBuddy -c 'Print :ReverieBuildID' "$signed/Info.plist")" = "$REVERIE_BUILD_ID"
      test "$(/usr/libexec/PlistBuddy -c 'Print :CFBundleIdentifier' "$signed/Info.plist")" = "com.maxrave.simpmusic"
      executable="$(/usr/libexec/PlistBuddy -c 'Print :CFBundleExecutable' "$signed/Info.plist")"
      lipo -verify_arch arm64 "$signed/$executable"
      # Same ad-hoc packaging as the existing GitHub workflow. No Apple identity.
      printf '%s\n' '<?xml version="1.0" encoding="UTF-8"?>' \
        '<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">' \
        '<plist version="1.0"><dict/></plist>' > build/ios/empty.entitlements
      for fw in "$signed"/Frameworks/*.framework; do
        [ -d "$fw" ] || continue
        codesign --force --sign - "$fw"
      done
      codesign --force --sign - --entitlements build/ios/empty.entitlements "$signed"
      codesign --verify --deep --strict "$signed"
      # Only put verified packages in the artifact directory.
      (cd build/ios && zip -qry "$name" Payload)
      unzip -tq "build/ios/$name"
      (
        cd build/ios
        shasum -a 256 "$name" > sha256.txt
        printf 'build_id=%s\nsource=%s\ncore=%s\nrun=%s\n' "$REVERIE_BUILD_ID" "$EXPECTED_SOURCE" "$(git -C ../../core rev-parse HEAD)" "${CIRCLE_BUILD_URL:-unknown}" > build-info.txt
        mv "$name" sha256.txt build-info.txt ../../dist/
      )
      echo "Verified IPA: dist/$name"
      ;;
  esac
) 2>&1 | tee "$report_dir/$stage.log"
touch "$report_dir/$stage.ok"
