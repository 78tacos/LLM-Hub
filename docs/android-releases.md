# Android Releases (Fork Setup)

This fork keeps `main` aligned with upstream `timmyy123/LLM-Hub` and maintains fork release automation and security fixes on the `fork-releases` branch.

## 1. Create a Release Keystore (one-time)

Generate a PKCS12 signing keystore locally and store it securely (never commit it to git):

```bash
keytool -genkeypair -v \
  -keystore llmhub-release.keystore \
  -storetype PKCS12 \
  -alias llmhub \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

Encode it as a single-line base64 string for GitHub Actions:

```bash
base64 -w 0 llmhub-release.keystore
# macOS: base64 -i llmhub-release.keystore | tr -d '\n'
```

## 2. Configure GitHub Repository Secrets

In **GitHub → Settings → Secrets and variables → Actions**, add:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded contents of `llmhub-release.keystore` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias (e.g. `llmhub`) |
| `ANDROID_KEY_PASSWORD` | Key password |

## 3. Publish an Android Release

Two ways to trigger [`.github/workflows/android-release.yml`](../.github/workflows/android-release.yml):

1. **Tag push (recommended):**
   ```bash
   git checkout fork-releases
   git tag android-v4.8.3
   git push origin android-v4.8.3
   ```
2. **Manual run:** **Actions → Android Release → Run workflow**, with optional inputs:
   - `publish_release`: publish/update a GitHub Release with the signed APK and `SHA256SUMS-android.txt`.
   - `release_tag`: custom tag (defaults to `android-v<versionName>`).
   - `debug_premium`: opt-in `DEBUG_PREMIUM=true` for personal non-Play builds (default `false`).
   - `application_id_suffix`: optional suffix (e.g. `.fork`) to install side-by-side with the Play Store app.
   - `build_aab`: also build a signed `.aab` bundle.

## 4. Local Signed Release Build

Provide signing settings via environment variables, Gradle properties (`-P...`), or `android/local.properties`:

```bash
cd android
ANDROID_KEYSTORE_PATH=/path/to/llmhub-release.keystore \
ANDROID_KEYSTORE_PASSWORD='...' \
ANDROID_KEY_ALIAS=llmhub \
ANDROID_KEY_PASSWORD='...' \
REQUIRE_RELEASE_SIGNING=true \
./gradlew :app:assembleRelease
```

Optional overrides:
- `-PAPPLICATION_ID_SUFFIX=.fork` (or `-PAPPLICATION_ID=com.example.llmhub`)
- `-PDEBUG_PREMIUM=true`

## 5. Syncing Upstream Updates

Because `main` tracks upstream cleanly:

```bash
git fetch upstream
git checkout main
git merge --ff-only upstream/main
git push origin main

git checkout fork-releases
git rebase main
# or: git merge main
git push origin fork-releases
```
