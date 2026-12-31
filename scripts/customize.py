"""Applies a customer's branding and keys to the Android and iOS apps.

    pip install pillow
    python scripts/customize.py --config config.json --logo logo.png --icon icon.png --keystore keystore.jks

It only edits files of this project, so run it on a separate copy. See docs/customization.md.
"""

import argparse
import json
import re
import shutil
import sys
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parent.parent
SHARED_RES = ROOT / "common/resources/src/commonMain/composeResources"
TRANSLATIONS = ROOT / "strings-translator/res"
ANDROID_SRC = ROOT / "app/android/src"
ANDROID_RES = ANDROID_SRC / "main/res"
IOS = ROOT / "app/ios"

LOCAL_PROPERTIES = ROOT / "local.properties"
LOCAL_XCCONFIG = IOS / "Configuration/Local.xcconfig"
DEFAULT_SECRETS = ROOT / "secrets.default.properties"
# their values win over the ones of secrets.default.properties
DEVELOPER_SECRETS = [ROOT / "secrets.debug.properties", ROOT / "secrets.production.properties"]

REQUIRED = ["APP_NAME", "PACKAGE_NAME", "API_URL", "API_TOKEN"]

# config key -> key of secrets.default.properties
SECRETS = {
    "API_URL": "API_BASE_URL",
    "API_TOKEN": "API_KEY",
    "PUSHER_HOST": "PUSHER_HOST",
    "PUSHER_APP_KEY": "PUSHER_APP_KEY",
    "PLACES_API_KEY": "PLACES_API_KEY",
    "STRIP_PUBLISHABLE_KEY": "STRIP_PUBLISHABLE_KEY",
    "PRIVACY_POLICY_URL": "PRIVACY_POLICY_URL",
    "TERMS_AND_CONDITIONS_URL": "TERMS_AND_CONDITIONS_URL",
    "SUPPORT_NUMBER": "SUPPORT_NUMBER",
}

# launcher icon size in pixels, for Android 7
LAUNCHER_SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
MIN_ICON_SIZE = 192
IOS_ICON_SIZE = 1024

# languages with two codes: Android's old one, and the one iOS and new phones use
LANGUAGE_ALIASES = {"in": "id", "id": "in", "iw": "he", "he": "iw"}
# the codes iOS uses in place of Android's
IOS_LANGUAGES = {"in": "id", "iw": "he", "zh-rCN": "zh-Hans", "zh-rTW": "zh-Hant", "zh-rHK": "zh-Hant-HK"}


class ConfigError(Exception):
    """A wrong value. The message never holds a secret."""


def log(message):
    print(f"[customize] {message}")


def warn(message):
    print(f"[customize] WARNING: {message}")


def read(path):
    return path.read_text(encoding="utf-8")


def write(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")


# ---------------------------------------------------------------- config


def load_config(path):
    """Reads the config, without its empty values."""
    try:
        data = json.loads(read(path))
    except OSError:
        raise ConfigError(f"can't read {path}")
    except ValueError as e:
        # the error's own text is left out, since it may quote the file
        raise ConfigError(f"{path} isn't valid JSON (line {getattr(e, 'lineno', '?')})")
    if not isinstance(data, dict):
        raise ConfigError(f"{path} must hold a JSON object")

    config = {}
    for key, value in data.items():
        if value is None or isinstance(value, (dict, list)):
            continue
        text = str(value).strip()
        if any(ord(char) < 32 for char in text):
            raise ConfigError(f"{key} can't hold line breaks or control characters")
        if text:
            config[key] = text
    return config


def color(config, key):
    """The color as `#RRGGBB`, or None. Reads `#RGB`, `#RRGGBB` and Android's `#AARRGGBB`."""
    value = config.get(key)
    if value is None:
        return None
    digits = value.removeprefix("#")
    if not re.fullmatch(r"[0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8}", digits):
        raise ConfigError(f"{key} must be a color like #008CE9")
    if len(digits) == 3:
        digits = "".join(digit * 2 for digit in digits)
    return f"#{digits[-6:].upper()}"


def bundle_id(config):
    """The iOS app id: BUNDLE_ID, or the package name, where iOS allows no underscores."""
    value = config.get("BUNDLE_ID")
    if value is None:
        value = config["PACKAGE_NAME"].replace("_", "-")
        if value != config["PACKAGE_NAME"]:
            warn(f"iOS ids can't hold '_', so the iOS app uses {value}")
    if not re.fullmatch(r"[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)+", value):
        raise ConfigError("BUNDLE_ID must look like com.company.app")
    return value


def ios_version(config):
    """The version iOS accepts: one to three numbers. None when there is no version."""
    value = config.get("VERSION_NAME")
    if value is None:
        return None
    match = re.match(r"\d+(\.\d+){0,2}", value)
    if match is None:
        warn("VERSION_NAME doesn't start with a number, so iOS keeps the default version")
        return None
    if match.group() != value:
        warn(f"iOS versions hold numbers only, so the iOS app uses {match.group()}")
    return match.group()


def languages(config):
    """The chosen languages as (code, name) pairs. Empty when the config has none."""
    codes = [code.strip() for code in config.get("LOCALE_CODES", "").split(",") if code.strip()]
    names = [name.strip() for name in config.get("LOCALE_NAMES", "").split(",") if name.strip()]
    if len(codes) != len(names):
        raise ConfigError("LOCALE_CODES and LOCALE_NAMES must have the same number of items")
    for code in codes:
        if not re.fullmatch(r"[a-z]{2,3}(-r[A-Z]{2})?", code):
            raise ConfigError("LOCALE_CODES must be codes like en or zh-rCN")
    return list(zip(codes, names))


def validate(config, keystore):
    """Checks every value before any file changes."""
    missing = [key for key in REQUIRED if key not in config]
    if missing:
        raise ConfigError(f"missing values: {', '.join(missing)}")
    if not re.fullmatch(r"[A-Za-z]\w*(\.[A-Za-z]\w*)+", config["PACKAGE_NAME"], re.ASCII):
        raise ConfigError("PACKAGE_NAME must look like com.company.app")
    if not re.match(r"https?://", config["API_URL"]):
        raise ConfigError("API_URL must start with https://")
    if any(part in config["APP_NAME"] for part in ("//", "$(", "${")):
        raise ConfigError("APP_NAME can't hold '//', '$(' or '${'")
    if "VERSION_CODE" in config and not re.fullmatch(r"[1-9]\d{0,9}", config["VERSION_CODE"]):
        raise ConfigError("VERSION_CODE must be a whole number")
    if "APP_STORE_ID" in config and not re.fullmatch(r"\d{6,12}", config["APP_STORE_ID"], re.ASCII):
        raise ConfigError("APP_STORE_ID must be the number of the app's App Store page")
    if "TEAM_ID" in config and not re.fullmatch(r"[A-Z0-9]{10}", config["TEAM_ID"]):
        raise ConfigError("TEAM_ID must be the 10 characters of an Apple team id")
    if keystore:
        missing = [k for k in ("STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD") if k not in config]
        if missing:
            raise ConfigError(f"the keystore needs: {', '.join(missing)}")


# ---------------------------------------------------------------- settings files


def property_line(key, value):
    """A line of a .properties file. The build removes the quotes."""
    text = value.replace("\\", "\\\\")
    # characters over U+FFFF take two escapes
    units = text.encode("utf-16-be")
    escaped = "".join(
        chr(unit) if unit < 127 else f"\\u{unit:04x}"
        for unit in (int.from_bytes(units[i:i + 2], "big") for i in range(0, len(units), 2))
    )
    return f'{key}="{escaped}"'


def set_properties(path, values):
    """Sets [values] in a .properties file, and keeps its other lines."""
    lines = read(path).splitlines() if path.is_file() else []
    kept = [line for line in lines if re.split(r"[=:\s]", line.strip(), maxsplit=1)[0] not in values]
    write(path, "\n".join(kept + [property_line(k, v) for k, v in values.items()]) + "\n")


def apply_settings(config, primary, secondary, keystore):
    secrets = {name: config[key] for key, name in SECRETS.items() if key in config}
    set_properties(DEFAULT_SECRETS, secrets)
    for key in SECRETS:
        if key not in config:
            warn(f"{key} is missing, so it keeps the project's value")

    local = {key: config[key] for key in ("PACKAGE_NAME", "VERSION_NAME", "VERSION_CODE") if key in config}
    # empty in place of the project's id, which opens the original app
    local["APP_STORE_ID"] = config.get("APP_STORE_ID", "")
    if not local["APP_STORE_ID"]:
        warn("APP_STORE_ID is missing, so the iOS app's store link opens the App Store only")
    if primary:
        local["PRIMARY_COLOR"] = primary
    if secondary:
        local["SECONDARY_COLOR"] = secondary
    if keystore:
        target = ROOT / "keystore.jks"
        if keystore.resolve() != target:
            shutil.copyfile(keystore, target)
        for prefix in ("DEBUG", "RELEASE"):
            # read from the app folder
            local[f"{prefix}_STORE_FILE"] = "../keystore.jks"
            local[f"{prefix}_STORE_PASSWORD"] = config["STORE_PASSWORD"]
            local[f"{prefix}_KEY_ALIAS"] = config["KEY_ALIAS"]
            local[f"{prefix}_KEY_PASSWORD"] = config["KEY_PASSWORD"]
    set_properties(LOCAL_PROPERTIES, local)
    log("set the keys, the package name and the version")
    log("set the Android signing" if keystore else "no keystore, so Android signing is not set")


def apply_ios(config, app_id, version):
    values = {
        "TEAM_ID": config.get("TEAM_ID"),
        "PRODUCT_BUNDLE_IDENTIFIER": app_id,
        "APP_NAME": config["APP_NAME"],
        "MARKETING_VERSION": version,
        "CURRENT_PROJECT_VERSION": config.get("VERSION_CODE"),
    }
    write(LOCAL_XCCONFIG, "".join(f"{key}={value}\n" for key, value in values.items() if value))
    # powerly.app opens the original apps only, and Apple signs the domains for their own app id
    write(IOS / "iosApp/iosApp.entitlements", """<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict/>
</plist>
""")
    log("set the iOS name, id and version")


# ---------------------------------------------------------------- texts and colors


def set_string(path, name, xml):
    """Replaces the text of a <string>."""
    pattern = rf'(<string name="{name}"[^>]*>).*?(</string>)'
    text, count = re.subn(pattern, lambda m: m[1] + xml + m[2], read(path), flags=re.DOTALL)
    if count != 1:
        raise RuntimeError(f"{name} isn't in {path}")
    write(path, text)


def shared_text(value):
    """Text for composeResources, which reads a backslash as an escape."""
    return escape(value.replace("\\", "\\\\"))


def android_text(value):
    """Text for the Android res folder."""
    text = re.sub(r"([\\'\"])", r"\\\1", value)
    return escape("\\" + text if text[0] in "@?" else text)


def apply_names(config):
    name = config["APP_NAME"]
    shared = SHARED_RES / "values/strings_notranslate.xml"
    set_string(shared, "app_name", shared_text(name))
    if "APP_SLOGAN" in config:
        set_string(shared, "app_slogan", shared_text(config["APP_SLOGAN"]))
    set_string(ANDROID_RES / "values/strings.xml", "app_name", android_text(name))
    set_string(ANDROID_SRC / "debug/res/values/strings.xml", "app_name", android_text(f"Test-{name}"))
    log("set the app name and slogan")


def apply_drawable_colors(primary):
    path = SHARED_RES / "drawable/checked_sign.xml"
    text, count = re.subn(r'(android:fillColor=")#[0-9A-Fa-f]+', rf"\g<1>{primary}", read(path))
    if count != 1:
        raise RuntimeError(f"expected one color in {path}")
    write(path, text)


def strings_of(xml):
    return dict(re.findall(r'<string name="([^"]+)"[^>]*>(.*?)</string>', xml, re.DOTALL))


def convert_translation(xml, base):
    """
    Turns an Android translation into the format of composeResources: quotes have no backslash,
    arguments are numbered, ex: `%s` becomes `%1$s`, and `<array>` becomes `<string-array>`.
    """
    def unquote(text):
        return text.replace("\\'", "'").replace('\\"', '"')

    def convert(match):
        opening, name, text, closing = match.groups()
        text = unquote(text)
        if re.search(r"%\d+\$s", base.get(name, "")):
            index = 0

            def number(argument):
                nonlocal index
                index += 1
                return f"%{argument[1] or index}$s"

            text = re.sub(r"%(?:(\d+)\$)?(?:\.\d+)?[sdf]", number, text)
        return opening + text + closing

    xml = re.sub(r"<(/?)array\b", r"<\1string-array", xml)
    xml = re.sub(r"(?<=<item>).*?(?=</item>)", lambda m: unquote(m[0]), xml, flags=re.DOTALL)
    return re.sub(r'(<string name="([^"]+)"[^>]*>)(.*?)(</string>)', convert, xml, flags=re.DOTALL)


def apply_languages(chosen):
    if not chosen:
        log("no languages in the config, so the default ones stay")
        return
    default = SHARED_RES / "values/strings.xml"
    base = strings_of(read(default))

    for code, _ in chosen:
        alias = LANGUAGE_ALIASES.get(code)
        target = SHARED_RES / f"values-{code}/strings.xml"
        source = TRANSLATIONS / f"values-{code}/strings.xml"
        if alias and not source.is_file():
            source = TRANSLATIONS / f"values-{alias}/strings.xml"
        # the project's own translations are already in the right format
        if code != "en" and not target.is_file():
            if not source.is_file():
                warn(f"there is no translation for {code}, so its texts show in the default language")
                continue
            write(target, convert_translation(read(source), base))
        if alias:
            write(SHARED_RES / f"values-{alias}/strings.xml", read(target))

    # the first language replaces the English texts, and what it lacks stays in English
    first = SHARED_RES / f"values-{chosen[0][0]}/strings.xml"
    if "en" not in [code for code, _ in chosen] and first.is_file():
        for name, text in strings_of(read(first)).items():
            if name in base:
                set_string(default, name, text)

    def array(name, items):
        rows = "".join(f"        <item>{shared_text(item)}</item>\n" for item in items)
        return f'    <string-array name="{name}">\n{rows}    </string-array>\n'

    write(SHARED_RES / "values/strings_locales.xml", "<resources>\n" + array(
        "available_languages", [name for _, name in chosen]
    ) + "\n" + array("available_language_codes", [code for code, _ in chosen]) + "</resources>\n")
    codes = dict.fromkeys(IOS_LANGUAGES.get(code, code.replace("-r", "-")) for code, _ in chosen)
    plist = IOS / "iosApp/Info.plist"
    text, count = re.subn(
        r"(<key>CFBundleLocalizations</key>\s*<array>\n).*?(\t</array>)",
        lambda m: m[1] + "".join(f"\t\t<string>{code}</string>\n" for code in codes) + m[2],
        read(plist),
        flags=re.DOTALL,
    )
    if count != 1:
        raise RuntimeError(f"CFBundleLocalizations isn't in {plist}")
    write(plist, text)
    log(f"set the languages: {', '.join(code for code, _ in chosen)}")


# ---------------------------------------------------------------- images


def open_image(path, name):
    from PIL import Image

    try:
        with Image.open(path) as image:
            return image.convert("RGBA")
    except OSError:
        raise ConfigError(f"the {name} isn't an image")


def on_background(image, background):
    """The image without transparency."""
    from PIL import Image

    result = Image.new("RGB", image.size, background)
    result.paste(image, mask=image.getchannel("A"))
    return result


def open_icon(path):
    """The icon as a square, with its background color: the one of its corner, or white."""
    from PIL import Image

    icon = open_image(path, "icon")
    corner = icon.getpixel((0, 0))
    background = corner[:3] if corner[3] == 255 else (255, 255, 255)
    if icon.width != icon.height:
        warn("the icon isn't square, so its sides are filled")
        side = max(icon.size)
        square = Image.new("RGBA", (side, side), (*background, 255))
        square.paste(icon, ((side - icon.width) // 2, (side - icon.height) // 2), icon)
        icon = square
    if icon.width < MIN_ICON_SIZE:
        raise ConfigError(f"the icon must be at least {MIN_ICON_SIZE}x{MIN_ICON_SIZE} pixels")
    if icon.width < IOS_ICON_SIZE:
        warn(f"the icon is smaller than {IOS_ICON_SIZE}x{IOS_ICON_SIZE}, so it may look soft on iOS")
    return on_background(icon, background), background


def apply_logo(logo):
    logo = logo.copy()
    logo.thumbnail((1024, 1024))
    logo.save(SHARED_RES / "drawable/logo.png")
    # the splash reads the format from the content, so a still PNG works under this name
    on_background(logo, (255, 255, 255)).save(SHARED_RES / "files/splash_animation.gif", format="PNG")
    log("set the logo and the splash")


def apply_icon(icon, background):
    from PIL import Image, ImageDraw

    def resized(size):
        return icon.resize((size, size), Image.LANCZOS)

    # Android 7: a square and a round icon
    for density, size in LAUNCHER_SIZES.items():
        folder = ANDROID_RES / f"mipmap-{density}"
        for old in folder.glob("ic_launcher*"):
            old.unlink()
        folder.mkdir(exist_ok=True)
        image = resized(size)
        image.save(folder / "ic_launcher.png")
        mask = Image.new("L", (size * 4, size * 4))
        ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
        image.putalpha(mask.resize((size, size), Image.LANCZOS))
        image.save(folder / "ic_launcher_round.png")

    # Android 8 and up: the icon fills the middle 72dp of 108dp, which is the part phones show
    for old in ANDROID_RES.glob("drawable*/ic_launcher_foreground.*"):
        old.unlink()
    foreground = Image.new("RGBA", (432, 432))
    foreground.paste(resized(288), (72, 72))
    folder = ANDROID_RES / "drawable-xxxhdpi"
    folder.mkdir(exist_ok=True)
    foreground.save(folder / "ic_launcher_foreground.png")
    colors = ANDROID_RES / "values/colors.xml"
    text, count = re.subn(
        r'(<color name="ic_launcher_background">)[^<]*',
        lambda m: m[1] + "#%02X%02X%02X" % background,
        read(colors),
    )
    if count != 1:
        raise RuntimeError(f"ic_launcher_background isn't in {colors}")
    write(colors, text)

    resized(IOS_ICON_SIZE).save(IOS / "iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png")
    log("set the app icon")


# ---------------------------------------------------------------- main


def check_copy(force):
    """Stops on a developer's own folder, where the script would replace local keys."""
    found = [f.name for f in [LOCAL_PROPERTIES, LOCAL_XCCONFIG, *DEVELOPER_SECRETS] if f.exists()]
    if found and not force:
        raise ConfigError(
            f"this folder has local files ({', '.join(found)}). "
            "Run the script on a fresh copy of the repo, or pass --force"
        )
    if any(f.exists() for f in DEVELOPER_SECRETS):
        warn("secrets.debug/production.properties exist, and their values win over the config's")


def main():
    parser = argparse.ArgumentParser(description="Applies a customer's branding and keys to the apps.")
    parser.add_argument("--config", type=Path, required=True, help="JSON file with the values")
    parser.add_argument("--logo", type=Path, help="logo image")
    parser.add_argument("--icon", type=Path, help="app icon, best at 1024x1024")
    parser.add_argument("--keystore", type=Path, help="Android signing keystore")
    parser.add_argument("--force", action="store_true", help="run on a folder with local files")
    args = parser.parse_args()

    try:
        for name in ("logo", "icon", "keystore"):
            path = getattr(args, name)
            if path and not path.is_file():
                raise ConfigError(f"the {name} file doesn't exist: {path}")

        # everything is checked before the first change
        check_copy(args.force)
        config = load_config(args.config)
        validate(config, args.keystore)
        primary, secondary = color(config, "PRIMARY_COLOR"), color(config, "SECONDARY_COLOR")
        chosen = languages(config)
        app_id, version = bundle_id(config), ios_version(config)
        logo = open_image(args.logo, "logo") if args.logo else None
        icon = open_icon(args.icon) if args.icon else None

        apply_settings(config, primary, secondary, args.keystore)
        apply_ios(config, app_id, version)
        apply_names(config)
        if primary:
            apply_drawable_colors(primary)
        apply_languages(chosen)
        if logo:
            apply_logo(logo)
        if icon:
            apply_icon(*icon)
    except ConfigError as e:
        sys.exit(f"[customize] ERROR: {e}")
    except ImportError:
        sys.exit("[customize] ERROR: images need Pillow: pip install pillow")
    log("done")


if __name__ == "__main__":
    main()
