English · [简体中文](CONFIGURATION_FORMAT_ZH.md) · [README](../README.md)

# Configuration Format and Language Guard

This document describes the portable JSON format used to import and export saved configurations, how draft editing works, and how Language Guard behaves at runtime.

## JSON Configuration Schema

Imports and exports use a JSON array with a 1 MiB limit per file. Exports write schema version 2; schema version 1 remains readable on import.

```json
[
  {
    "schemaVersion": 2,
    "id": "example-configuration-id",
    "createdAt": 1786608000000,
    "entries": [
      {
        "packageName": "com.example.app",
        "label": "Example App",
        "mode": "locale",
        "localeTag": "zh-CN"
      }
    ]
  }
]
```

### Field Rules and Validation

- `schemaVersion`: Must be `2` (or legacy `1` when importing). Unknown versions reject the entire file.
- `id`: Non-empty string. Duplicate IDs inside one file fail the import; importing an ID that already exists locally replaces the older local copy.
- `createdAt`: Positive Unix timestamp in milliseconds.
- `entries`: Must contain at least one valid entry, with no duplicate `packageName` values inside the same configuration.
- `mode` and `localeTag`:
  - `"mode": "locale"` pairs with a non-empty BCP 47 tag in `localeTag` (for example `zh-CN` or `ja-JP`).
  - `"mode": "systemDefault"` pairs with an empty `localeTag` and explicitly resets the target app to follow the system language.
  - Omitting an app means it is outside the configuration and will not be touched when applying.
- Any invalid entry or inconsistent `mode` / `localeTag` combination rejects the entire import.

### Export Staging and Draft Editing

- **Staged export**: Export content is snapshotted before the Android document picker opens, so later edits cannot alter the file you chose to export. Canceling the picker cleans up the temporary snapshot.
- **Drafts**: Opening a saved configuration shows entries with differences by default, with an option to display all entries. Changing an app's language or removing an entry only updates an in-memory draft—it never writes live app locales.
- **Saving**: Saving a modified draft creates a new configuration ID and keeps the original untouched. Empty drafts cannot be saved. Leaving a modified draft (via back, switching tabs, or switching configurations) asks whether to save, discard, or stay.

## Language Guard Behavior

Language Guard keeps per-app languages that were successfully applied inside Fuyao Locale—including explicit "System default" choices—from being reverted by app updates or external changes.

- **How it runs**: A privileged Shizuku or Root (`libsu`) daemon checks guarded targets every 30 seconds without showing a Fuyao Locale persistent notification. While the app process is alive, package-change broadcasts trigger an earlier check.
- **Conflict handling**: Guard checks are serialized with manual language changes so stale state does not overwrite a new choice. Temporarily missing packages are skipped without dropping their guarded entry.
- **Manual changes elsewhere**: Turn Language Guard off before intentionally changing a guarded app's language outside Fuyao Locale.
- **Reconnecting**: After a device reboot, Shizuku restart, app update, or lost Root service, open Fuyao Locale to reconnect. Root authorization is only requested when you tap the explicit Root connection option in Settings.
