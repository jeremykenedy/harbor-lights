# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `harbor-lights` |
| Repository | `jeremykenedy/harbor-lights` |
| Package | `com.jeremykenedy.harborlights` |
| Dream | `com.jeremykenedy.harborlights/.HarborDreamService` |
| Settings | `com.jeremykenedy.harborlights/.SettingsActivity` |
| APK | `harbor-lights.apk` |
| Checksum | `harbor-lights.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.harborlights.settings/schema` |
| Values | `content://com.jeremykenedy.harborlights.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/harbor-lights/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `a25c8aaedea9a71dd2154f6b55d57b326c2b40c89bbfb703df61ec4ee4fe29e1`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.harborlights.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.harborlights.settings/settings --bind key:s:palette --bind value:s:amber
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.harborlights/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 66532 bytes. Its SHA-256 digest is `525f8f7b3f7523493ba7dff4f705ba8d941dba81f7f7dd0562443e36d621804d`.
