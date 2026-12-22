# Podjebcast – list of changes against AntennaPod

Checklist for merging a new AntennaPod release: everything here must still be
present (and working) after the merge. Keep it updated with every change that
goes into a release.

- Upstream base: AntennaPod 3.13.0, commit `69ed9d1` ("Support downloading episodes on WearOS (#8985)")
- Remotes: `origin` = github.com/nyorbee/Podjebcast, `upstream` = AntennaPod/AntennaPod
- Comments in the code that start with `Podjebcast:` mark our changes.

## Merging a new AntennaPod version

1. `git fetch upstream --tags`, then `git merge <upstream tag>` on a new branch (not straight on `main`).
2. Conflicts: keep our side for everything listed below, take theirs for the rest.
3. Check `git diff <upstream tag> HEAD --stat`: every file in this list should still differ from upstream.
4. Look for new upstream texts containing "AntennaPod" (`grep -rn "AntennaPod" --include=strings.xml ui/i18n/src/main/res/values*`)
   and new links to the AntennaPod forum, rating or "contribute" screens.
5. New upstream preferences: check that `SettingsBackup` still exports them (it backs up all keys except the exclusions).
6. Bump versionName to the new base, e.g. `"1.3 (AntennaPod 3.14.0)"`, versionCode above the old one.
7. Build `freeRelease`, test the checklist at the bottom, then tag the release.

---

## Identity and build

| Change | Files |
|---|---|
| App ID `pl.nyorbee.podjebcast`, provider authority, version `X (AntennaPod 3.13.0)` | `app/build.gradle` |
| App name "Podjebcast" / "Podjebcast Debug" | `common.gradle` |
| Own icon (normal, debug, monochrome) | `ui/common/src/*/res/mipmap-*/ic_launcher*.png` |
| Own teaser picture (About) | `ui/common/src/main/res/drawable-nodpi/teaser.webp` |
| User-Agent `Podjebcast/<version>` | `ClientConfigurator.java`, `net/common/.../UserAgentInterceptor.java` |
| "AntennaPod" → "Podjebcast" in texts, file names (backup `PodjebcastBackup-…`, OPML/HTML export, `PodjebcastEcho.png`, clipboard labels, feed repair messages) | `ui/i18n/.../values*/strings.xml`, `DatabaseExporter.java`, `AutomaticDatabaseExportWorker.java`, `OpmlWriter.java`, `html-export-template.html`, `ImportExportPreferencesFragment.java`, `FinalShareScreen.java`, `CoverFragment.java`, `ShownotesWebView.java`, `FeedDatabaseWriter.java` |
| Rating dialog removed | `MainActivity.java` |
| Links to AntennaPod forum / contribute removed, bug report adjusted | `MainPreferencesFragment.java`, `BugReportFragment.java`, `BugReportViewModel.java` |
| Build tools: AGP 9.5.3, Gradle 9.6.0, daemon JVM | `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties` |
| Ignored build outputs (`app/free/`, `app/play/`, `*.patch`) | `.gitignore` |

## About, license, docs

| Change | Files |
|---|---|
| "Created by IT Guy" banner (left half → Facebook, right half → GitHub), author's website, source code link, copyright + GPL-3.0 summary, AntennaPod contributors, privacy policy | `AboutFragment.java`, `CreatedBannerPreference.java`, `about_created_banner.xml`, `created_banner_half_highlight.xml`, `drawable-nodpi/created.png`, `preferences_about.xml`, `licenses.xml` |
| English README with credits and license; original kept | `README.md`, `README-AntennaPod.md`, `PRIVACY.md`, `docs/podjebcast-icon.png`, `docs/podjebcast-widget.png` |
| This file | `FORK_CHANGES.md` |

## Playback

| Change | Files |
|---|---|
| Rewind after pause: automatic / off / fixed 3–30 s | `UserPreferences.java`, `RewindAfterPauseUtils.java`, `PlaybackPreferencesFragment.java`, `preferences_playback.xml`, `ui/preferences/.../arrays.xml` |
| Editable steps of the automatic rewind | `AutoRewindStepsDialog.java`, `UserPreferences.java`, `RewindAfterPauseUtils.java` |
| Separate switch for the short rewind after interruptions | `Media3PlaybackService.java`, `UserPreferences.java`, `preferences_playback.xml` |
| Continue with the first queue episode after an episode outside the queue (option) | `PodDBAdapter.getNextInQueue(item, fallbackToFirst)`, `DBReader.java`, `UserPreferences.shouldContinueQueueAfterNonQueueEpisode()` |
| "Mark as played" removes from the queue (option) | `DBWriter.java`, `UserPreferences.shouldMarkPlayedRemoveFromQueue()` |
| **Fix:** rewind after pause applied twice | `MediaLibrarySessionCallback.java`, `Media3PlaybackService.java` |
| **Fix:** notifications during a pause moved the position back | `Media3PlaybackService.java` |
| **Fix:** rewind no longer goes back into a skipped intro | `SkipUtils.java`, `RewindAfterPauseUtils.java` |
| **Fix:** continuous playback stopped when the finished episode was no longer in the queue | `PodDBAdapter.java`, `DBReader.java` |
| **Fix:** play button shown after playback stops | `Media3PlaybackService.java` |

## Lists, queue, subscriptions, sorting

| Change | Files |
|---|---|
| Wider drag area in the queue (28dp handle) | `feeditemlist_item.xml`, `QueueRecyclerAdapter.java`, `EpisodeItemListAdapter.java` |
| Manual order of subscriptions (`FeedOrder.MANUAL`), drag in list and grid, arrange mode with "Done" | `FeedOrder.java`, `DBReader.java`, `UserPreferences.getManualFeedOrder()`, `FeedSortDialog.java`, `SubscriptionFragment.java`, `SubscriptionsRecyclerAdapter.java`, `menu/subscriptions.xml` |
| "Number of columns" renamed to "Layout" | `strings.xml`, `menu/subscriptions.xml` |
| Episode titles in lists: up to 3 lines instead of 2, no hyphenation (no "pod-cast" breaks) (1.2.5) | `ui/common/src/main/res/values/styles.xml` (`AntennaPod.TextView.FeedListItemPrimaryTitle`), `EpisodeItemViewHolder.java` (`HYPHENATION_FREQUENCY_NONE`) |
| Sort dialogs: direction chosen with labelled buttons (Newest / Oldest, A → Z / Z → A …) instead of an arrow (1.2.4) | `ItemSortDialog.java`, `sort_dialog.xml`, strings `sort_dir_*` |

## Queue widget ("Podjebcast – queue")

| Change | Files |
|---|---|
| New widget: current episode with cover, big play, rewind/forward, next episodes; row tap opens the queue, only play starts | `ui/widget/.../UpNextWidget*.java`, `UpNextWidgetUpdater.java`, `upnext_widget.xml`, `upnext_widget_static.xml`, `upnext_widget_item.xml`, `upnext_*` drawables, `values/upnext.xml`, `xml/upnext_widget_info.xml`, `ui/widget/src/main/AndroidManifest.xml` |
| Config at creation: scrollable or fixed list, background opacity, icon color, titles in accent color, button tiles | `UpNextWidgetConfigActivity.java` |
| Fixed list without a ListView (keeps home-screen swipe working), responsive size variants (no half-cut rows) | `upnext_widget_static.xml`, `UpNextWidgetUpdater.java` |
| Refresh hooks (queue/playback events, restart fallback) | `PodcastApp.java`, `UpNextWidgetEventListener.java`, `WidgetUpdater.java`, `WidgetActionActivity.java`, `app/src/main/AndroidManifest.xml` |

## Backup

| Change | Files |
|---|---|
| Database export / automatic backup also contain all settings (except sync login/state and widget settings), import restores them | `SettingsBackup.java`, `DatabaseExporter.java`, `AutomaticDatabaseExportWorker.java`, `ImportExportPreferencesFragment.java` |

---

## Test checklist after a merge

- [ ] App installs next to AntennaPod, name and icon are Podjebcast
- [ ] About: banner halves open Facebook / GitHub, license info shown
- [ ] Rewind after pause (auto / off / fixed), editable steps, interruption switch
- [ ] Episode outside the queue → continues with the first queue episode
- [ ] Mark as played removes from queue
- [ ] Manual subscription order (list + grid)
- [ ] Sort dialog direction buttons
- [ ] Long episode titles: 3 lines, words not split
- [ ] Widget: scrollable and fixed variant, buttons, swipe on home screen
- [ ] Export database → import on a clean install restores settings
- [ ] Backup file name `PodjebcastBackup-…`
