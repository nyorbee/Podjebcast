<div align="center">

<img src="docs/podjebcast-icon.png" alt="Podjebcast" width="140">

# Podjebcast

**A podcast player for Android that does what you expect.**<br>
My fork of [AntennaPod](https://github.com/AntennaPod/AntennaPod) with a "Now playing" queue, a queue widget, smarter rewind and a pile of fixes.

[![Latest release](https://img.shields.io/github/v/release/nyorbee/Podjebcast?label=download&color=2196F3)](https://github.com/nyorbee/Podjebcast/releases/latest)
[![Based on AntennaPod 3.13.0](https://img.shields.io/badge/based%20on-AntennaPod%203.13.0-555)](https://github.com/AntennaPod/AntennaPod)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
![Android](https://img.shields.io/badge/Android-6.0%2B-3DDC84?logo=android&logoColor=white)

**[⬇ Download the latest APK](https://github.com/nyorbee/Podjebcast/releases/latest)**

</div>

## What is it?

Podjebcast is a free, open-source podcast app: subscribe to any podcast by its RSS feed, download or stream episodes, keep a queue, sync your subscriptions and listening progress with gpodder.net or your own Nextcloud. No ads, no account, no tracking.

It is built on AntennaPod – a great app – and changes the things I kept bumping into: how the queue works, rewinding after a pause, a widget that shows what's next, and a few bugs. It installs **next to** AntennaPod, so you can try it without losing anything.

<div align="center">

<img src="docs/screenshots/queue.png" alt="Queue with Now playing" width="15.5%"> <img src="docs/screenshots/menu.png" alt="Download and set as next" width="15.5%"> <img src="docs/screenshots/sort.png" alt="Sort direction" width="15.5%"> <img src="docs/screenshots/subs.png" alt="Manual subscription order" width="15.5%"> <img src="docs/screenshots/widget.png" alt="Queue widget on the home screen" width="15.5%"> <img src="docs/screenshots/settings.png" alt="Rewind settings" width="15.5%">

<sub>Queue with <i>Now playing</i> · <i>Download and set as next</i> · sort direction · manual subscription order · queue widget on the home screen · rewind settings<br>Sample podcasts in the screenshots are made up.</sub>

</div>

## Highlights

| Feature | What it does |
|---|---|
| 🎧 **"Now playing" in the queue** | The episode you're listening to sits on top as *Now playing* – also when paused. *Move to top* puts episodes right after it, playing another episode keeps the previous one right below. |
| ⏭️ **Download and set as next** | One tap in any episode list: the episode goes right after *Now playing* and starts downloading. |
| 📱 **Queue widget** | Current episode with big controls plus the next episodes, scrollable or fixed, with opacity and color options. |
| ⏪ **Rewind your way** | Rewind after pause: automatic with your own steps, fixed 3–30 s, or off. Separate switch for the short rewind after notifications. |
| 🔀 **Clear sorting** | Sort dialogs say *Newest / Oldest*, *A → Z / Z → A*… instead of a tiny arrow. |
| 🗂️ **Manual subscription order** | Drag your podcasts into any order, in list and grid layout. |
| 💾 **Backup with settings** | Database export also stores all settings, so a new phone is set up in one go. |
| 🐞 **Bug fixes** | No more double rewind, no rewind from notifications during a pause, continuous playback that doesn't just stop. |


## All changes compared to AntennaPod

<details>
<summary><b>Click to expand the full list</b></summary>

### Playback (Settings → Playback)
- **Rewind after pause** – choose automatic, off, or a fixed 3 / 5 / 10 / 15 / 20 / 30 s.
- **Automatic rewind steps** – in automatic mode you set how far to rewind for which pause length. Defaults are AntennaPod's: pause up to 1 min → 0.8 s, up to 60 min → 3 s, up to 1 day → 10 s, longer → 20 s. A "Defaults" button restores them.
- **Rewind after interruption** – separate switch for the short rewind after a notification sound or a call. Works independently of the rewind after pause (also when that one is off).
- **Continue with queue after other episodes** – when an episode that is not in the queue ends, playback continues with the first episode of the queue (can be turned off).
- **Marking as played removes from queue** – a manual "Mark as played" takes the episode out of the queue right away.

### Queue
- **Easier dragging** – wider drag handle; dragging starts anywhere in the strip left of the cover.
- **"Now playing" in the queue** – the episode you're listening to (also when paused) stays on top as *Now playing*, the rest is *Up next*. *Move to top* puts an episode right after it, and playing another episode makes it *Now playing* with the previous one right below.
- **Download and set as next** – in the long-press menu of any episode list: puts the episode right after *Now playing* and downloads it. Already downloaded or downloading episodes are just moved (*Set as next*).

### Episode lists
- **Longer titles** – episode titles get up to 3 lines instead of 2, and words are no longer split with a hyphen.

### Sorting
- **Clear sort direction** – instead of a small arrow, the chosen sort order shows two labelled buttons for the direction: *Newest / Oldest*, *A → Z / Z → A*, *Shortest / Longest*, *Smallest / Largest* (in every episode list: podcast, queue, inbox, all episodes, downloads).

### Subscriptions
- **Manual order** – menu ⋮ → **Arrange subscriptions** (or Sort → Manual order), then long-press a podcast and drag it to a new place – in list and in grid layout. "Done" finishes arranging. Inside an open folder (tag) only its podcasts are rearranged, the others keep their places.
- The menu entry "Number of columns" is now called **Layout**.

### "Podjebcast – queue" widget

A new widget (AntennaPod's player widget is still there, unchanged):
- at the top: cover, title, time left and ⏪ ▶ ⏩ buttons with a big play button,
- below: the next episodes in the queue with thumbnail, title, duration (or time left) and a ▶ button,
- **▶ next to an episode** plays it right away, **tapping the row** opens the queue,
- the list updates itself whenever the queue changes.

Settings when adding the widget (and later: long-press the widget → reconfigure):
- **Scrollable list** – all next episodes, or only as many as really fit (the fixed list doesn't block home-screen swipe gestures),
- background **opacity** 0–100 %,
- **button color** (e.g. `#2196F3`) and optionally **titles in the same color**,
- **button background** – dark tiles, or no tiles with bigger outline icons (fits minimalist themes).

### Backup
- **Database export** and **automatic backup** now also store **all settings** in the file, and import restores them. Not included: sync login and password, the sync state of this device, and widget settings. A Podjebcast backup can still be imported into AntennaPod (the settings are just ignored).

### Bug fixes
- The rewind after pause is no longer applied twice (it could rewind much further than it should).
- Notifications during a pause no longer move the episode back.
- The rewind doesn't go back into the intro when skipping the intro is set ([AntennaPod #8848](https://github.com/AntennaPod/AntennaPod/issues/8848)).
- If the finished episode is no longer in the queue, continuous playback doesn't stop – it continues with the first episode of the queue.
- After playback stops, the button shows "play" instead of "pause".

### Name and look
- Name **Podjebcast**, application ID `pl.nyorbee.podjebcast`, own pixel-art icon.
- "AntennaPod" replaced with "Podjebcast" in the app's texts.
- **About** screen: "Created by IT Guy" banner, link to this fork's source code and a note that the app is based on AntennaPod (GPL-3.0).
- **Report bug** leads to [this repository's issues](https://github.com/nyorbee/Podjebcast/issues).
- Removed: the "rate the app" dialog and the links to the AntennaPod forum and "Contribute" page (the AntennaPod team doesn't support this version – please report problems here, not to them).

</details>

## Installing and moving over from AntennaPod

Ready-made APK files are under [Releases](https://github.com/nyorbee/Podjebcast/releases). Podjebcast has its own application ID, so it installs **next to** AntennaPod.

1. In AntennaPod: **Settings → Import/Export → Database export**.
2. In AntennaPod, log out of synchronization and turn off automatic refresh/download and resuming on headphone/Bluetooth reconnect – so the two apps don't get in each other's way.
3. In Podjebcast: **Settings → Import/Export → Database import** (subscriptions, queue, history, positions).
4. Downloaded files don't move over (they live in AntennaPod's private folder) – download the queued episodes again.
5. Log in to synchronization again and set your options (an AntennaPod backup has no settings).
6. Make a database export in Podjebcast – from now on the backup includes the settings, too.

## Building

Same as AntennaPod: Android Studio, build variant **`freeRelease`** (no Google services; the `play` variant only adds Google Cast). Signing key: *Build → Generate Signed APK* wizard, or `~/.gradle/gradle.properties` (`releaseStoreFile`, `releaseStorePassword`, `releaseKeyAlias`, `releaseKeyPassword`). Updating the app on a phone requires the same signing key.

## Credits and license

Podjebcast exists thanks to **AntennaPod** and its many developers and translators – see [CONTRIBUTORS.md](CONTRIBUTORS.md) and the "AntennaPod contributors" screen in the app. Thank you!

- Copyright © the AntennaPod contributors – original app: [github.com/AntennaPod/AntennaPod](https://github.com/AntennaPod/AntennaPod)
- Changes © 2026 nyorbee – listed above under [Changes compared to AntennaPod](#changes-compared-to-antennapod); the full history is in the git log of this repository.

Like AntennaPod, Podjebcast is free software under the [GNU General Public License v3](LICENSE), **without any warranty**. The source code of every released APK is available in this repository (each release has a matching tag). Third-party libraries keep their own licenses – listed in the app under About → Licenses.

"AntennaPod" and its logo belong to the AntennaPod project. Podjebcast uses its own name and icon and is **not affiliated with or supported by the AntennaPod team** – please report problems with Podjebcast [here](https://github.com/nyorbee/Podjebcast/issues), not to them.

Privacy: [PRIVACY.md](PRIVACY.md). The original AntennaPod README: [README-AntennaPod.md](README-AntennaPod.md).

---

<sub>Created by IT Guy · [itguy.com.pl](https://itguy.com.pl) · [GitHub](https://github.com/nyorbee) · [Facebook](https://www.facebook.com/ajtiguy)</sub>
