# Strings Translator

A Python script that translates the app's texts with the Gemini API.

It reads the English texts of `common/resources/src/commonMain/composeResources/values/strings.xml`, and saves each
translation in `strings-translator/res`, ex: `res/values-tr/strings.xml`.

## Requirements

- Python 3.9+
- A Gemini API key

```bash
pip install google-genai
```

Set the key in `local.properties`, in the project root:

```properties
GEIMIN_API_KEY=your-api-key-here
```

## Usage

Run it from this folder, with one or more languages:

```bash
cd strings-translator
python strings_translator.py tr de
```

The languages are `de`, `hi`, `in`, `ja`, `ko`, `pt`, `th`, `tr`, `vi` and `zh-rCN`. Others are skipped.

To add a translation to an app, see [Customizing the App](../docs/customization.md).

## License

This project is free to use and modify under the MIT License.
