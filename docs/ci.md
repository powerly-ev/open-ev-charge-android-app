# CI Workflows

The workflows in `.github/workflows` test, build and deploy the apps. Android and web build with Gradle, and iOS with
Xcode. Fastlane signs the iOS app and uploads it to TestFlight.

| Workflow | Runs on | Does |
|---|---|---|
| `pull_request.yml` | A pull request into `test` or `main` | Runs the unit tests, and debug builds of Android, web and iOS |
| `deploy.yml` | A push or merge to `test` or `main` | Deploys the apps to the testers, see [Deploys](#deploys) |
| `release.yml` | A `v*` tag | Publishes a GitHub release with the production APK, unsigned IPA and web zip |
| `manual_build.yml` | **Actions → Manual build → Run workflow** | Builds the chosen app and server, and saves it in the run's artifacts |
| `build.yml` | The workflows above | Builds one app or all of them |

## Deploys

> **Don't push directly to `test` or `main`.** Every push to them builds and deploys all the apps, including iOS on a Mac
> runner, which is slow and expensive. Work on another branch and open a pull request into `test`, then one from `test`
> into `main`.

| Deployed | To | `test` | `main` |
|---|---|---|---|
| APK | Slack | Debug | Release |
| Unsigned IPA | Slack | Debug | Release |
| iOS app | TestFlight, when it is on | Debug | Release |
| Web app | GitHub Pages | [/test](https://powerly-ev.github.io/open-ev-charge-android-app/test/) | [/](https://powerly-ev.github.io/open-ev-charge-android-app/) |

Each one is a separate job, so one that fails doesn't stop the others. The APKs are of the `default` flavor.
In Slack, the test APK's name has the date, ex: `open-powerly-test-20-Mar.apk`. The production one is
`open-powerly-production.apk`.

## Servers

| Build | Type | Secrets |
|---|---|---|
| Pull request | Debug | None: placeholder keys |
| `test`, manual `test` | Debug | `SECRETS_DEBUG` |
| `main`, tags, manual `production` | Release | `SECRETS_PRODUCTION` |

## Release

```bash
git tag v0.3.0
git push origin v0.3.0
```

Set the version first, in `gradle/libs.versions.toml` and `app/ios/Configuration/Config.xcconfig`. The release needs the
APK only: when the iOS or web build fails, it is published without that file.

## The IPA

The IPA in Slack, a release or a manual build is unsigned. Install it on an iPhone with a tool that signs it again. The
one for iPhone testers is on TestFlight.

## Repository secrets

Set in **Settings → Secrets and variables → Actions**.

| Secret | Holds |
|---|---|
| `SECRETS_DEBUG` | The text of `secrets.debug.properties` |
| `SECRETS_PRODUCTION` | The text of `secrets.production.properties` |
| `LOCAL_PROPERTIES` | The text of `local.properties`: the signing passwords, and optional package name and version |
| `ANDROID_KEYSTORE` | The release keystore, in base64. Without it release APKs are signed with a temporary debug key |
| `SLACK_BOT_TOKEN` | The bot's token. The bot needs the `chat:write` and `files:write` scopes, and to be in the channel |
| `SLACK_CHANNEL` | The channel's ID, ex: `C0123456789` |
| `IOS_TEAM_ID` | The 10 characters of the Apple team ID |
| `IOS_BUNDLE_ID` | The bundle ID of the app in App Store Connect |
| `IOS_CERTIFICATE` | The Apple Distribution certificate with its private key, a `.p12` in base64 |
| `IOS_CERTIFICATE_PASSWORD` | The password of the `.p12` |
| `APP_STORE_KEY_ID` | The ID of the App Store Connect API key |
| `APP_STORE_ISSUER_ID` | The issuer ID of the API keys |
| `APP_STORE_KEY` | The text of the key's `.p8` file |

Copy a file as base64 on Windows, or on a Mac:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\path\to\file")) | Set-Clipboard
```

```bash
base64 -i file | pbcopy
```

## Web setup

1. The first push to `test` or `main` creates the `gh-pages` branch.
2. In **Settings → Pages**, set **Source** to **Deploy from a branch**, then choose `gh-pages` and `/ (root)`.

The branch holds both websites, and each deploy replaces only its own. The website is public, and so are the keys in it.

## iOS setup

1. In the Apple Developer account, create the app ID with the **Associated Domains** capability.
2. In App Store Connect, create an app with that ID.
3. In **Users and Access → Integrations**, create a team API key with the **Admin** role.
4. Export the **Apple Distribution** certificate and its private key as a `.p12` with a password.

5. Set the `IOS_*` and `APP_STORE_*` secrets.
6. In **Settings → Secrets and variables → Actions → Variables**, add `TESTFLIGHT` with the value `true`. Without it the
   TestFlight job is skipped.

To build the `iosApp-Google` target, add the variable `IOS_SCHEME` with the value `iosApp-Google`. Without it CI builds
`iosApp`.

The provisioning profile is created on the first deploy. Each deploy takes the next TestFlight build number. `test` and
`main` upload to the same app.
