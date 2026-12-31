# Customizing the App

`scripts/customize.py` applies a customer's name, logo, colors, languages and keys to the Android and iOS apps. It only
edits files, then the apps are built as usual.

It needs Python 3.10+ and Pillow. Run it on a fresh copy of the repo:

```bash
pip install pillow
python scripts/customize.py --config config.json --logo logo.png --icon icon.png --keystore keystore.jks
```

`--logo`, `--icon` and `--keystore` are optional. The script stops on a folder that has `local.properties`,
`Local.xcconfig` or your own secrets files. `--force` runs it anyway, and replaces the values in them.

## Config

```json
{
  "APP_NAME": "My EV App",
  "APP_SLOGAN": "Charge anywhere",
  "PACKAGE_NAME": "com.company.app",
  "API_URL": "https://api.company.com/",
  "API_TOKEN": "...",
  "PRIMARY_COLOR": "#008CE9",
  "SECONDARY_COLOR": "#222222",
  "LOCALE_CODES": "en,de",
  "LOCALE_NAMES": "English,Deutsch",
  "VERSION_NAME": "1.0.0",
  "VERSION_CODE": "1"
}
```

| Key | Changes |
|---|---|
| `APP_NAME` (required), `APP_SLOGAN` | The app's name and slogan |
| `PACKAGE_NAME` (required) | The Android package, and the iOS bundle ID with `-` in place of `_` |
| `API_URL`, `API_TOKEN` (required) | The server |
| `PUSHER_HOST`, `PUSHER_APP_KEY` | Live charging updates |
| `PLACES_API_KEY` | Google Maps and place search, in the Android `gms` flavor and the iOS `iosApp-Google` target |
| `STRIP_PUBLISHABLE_KEY` | Payments |
| `PRIVACY_POLICY_URL`, `TERMS_AND_CONDITIONS_URL`, `SUPPORT_NUMBER` | Links and support |
| `PRIMARY_COLOR`, `SECONDARY_COLOR` | The theme colors |
| `LOCALE_CODES`, `LOCALE_NAMES` | The languages, from the project or from `strings-translator/res` |
| `VERSION_NAME`, `VERSION_CODE` | The version. iOS keeps its numbers only |
| `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | Android signing, required with `--keystore` |
| `TEAM_ID`, `BUNDLE_ID` | iOS only: the Apple team, and a bundle ID other than the package name |
| `APP_STORE_ID` | iOS only: the number in the app's App Store page, for the invite and update links. Without it they open the App Store itself |

Missing optional values keep the project's, and other keys are ignored. Wrong values stop the script before it changes
anything.

## Images

- **Logo:** used in the app and on the splash.
- **Icon:** a square image of 1024x1024, at least 192x192. Keep its content away from the corners, which Android rounds.

## iOS

Build the `iosApp-Google` scheme for a customer with a `PLACES_API_KEY`, and `iosApp` for the others.

`fastlane ios deploy` signs the customized app and uploads it to TestFlight, with the `IOS_*` and `APP_STORE_*` values of
[ci.md](ci.md#repository-secrets) as environment variables. It sets the team, the bundle ID and the build number, and
keeps the script's other values.

The script empties `iosApp.entitlements`, so station links of `powerly.app` don't open a customized app.
