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

## Watch out when merging (easy to lose)

- **Spin-off check in `MainPreferencesFragment.java`**: upstream hides the "Project" settings and shows a red
  "based on AntennaPod" notice when the package name is not theirs (package hash check). We removed it and replaced it
  with our own About/license info. If upstream changes that block, it must not come back.
- **Translations**: "AntennaPod" is replaced by "Podjebcast" in all 45 translated `values-*/strings.xml` (texts only, keys unchanged).
  Upstream translation updates bring the old name back: re-run the replacement after the merge
  (only in texts, never in string names such as `antennapod_version`, `antennapod_echo`).
- **Polish texts for our own features** live in `values-pl/strings.xml` (sorting, rewind steps, widget, manual order …).
  Upstream only edits translations via Weblate, so conflicts there mean: keep their new strings and ours.
- **Database**: we added no database columns; manual subscription order is a preference (`prefManualFeedOrder`),
  `FeedOrder.MANUAL` uses code 4 – check upstream did not take 4 for something else.
- **Preference keys** are part of the settings backup – never rename ours (listed under Playback below).
- **App ID** (`pl.nyorbee.podjebcast`) and provider authority in `app/build.gradle` – upstream edits of these lines must not win.

---

## Identity and build

| Change | Files |
|---|---|
| App ID `pl.nyorbee.podjebcast`, provider authority, version `X (AntennaPod 3.13.0)` | `app/build.gradle` |
| App name "Podjebcast" / "Podjebcast Debug" | `common.gradle` |
| Own icon (normal, debug, monochrome) – pixel mic from the "Podcasty" cover, taller capsule (42×26 grid, 1.2.8) | `ui/common/src/*/res/mipmap-*/ic_launcher*.png`, `docs/podjebcast-icon.png` |
| Own teaser picture (About) | `ui/common/src/main/res/drawable-nodpi/teaser.webp` |
| User-Agent `Podjebcast/<version>` | `ClientConfigurator.java`, `net/common/.../UserAgentInterceptor.java` |
| "AntennaPod" → "Podjebcast" in texts, file names (backup `PodjebcastBackup-…`, OPML/HTML export, `PodjebcastEcho.png`, clipboard labels, feed repair messages) | `ui/i18n/.../values*/strings.xml`, `DatabaseExporter.java`, `AutomaticDatabaseExportWorker.java`, `OpmlWriter.java`, `html-export-template.html`, `ImportExportPreferencesFragment.java`, `FinalShareScreen.java`, `CoverFragment.java`, `ShownotesWebView.java`, `FeedDatabaseWriter.java` |
| Rating dialog removed | `MainActivity.java` |
| Spin-off package check + red notice removed, links to AntennaPod forum / contribute removed | `MainPreferencesFragment.java` |
| Bug report: issues go to github.com/nyorbee/Podjebcast, "Podjebcast version" in the report | `BugReportFragment.java`, `BugReportViewModel.java` |
| HTML export: own title, icon from our repo, link to our GitHub | `html-export-template.html` |
| "AntennaPod" → "Podjebcast" in all translations (texts only) | `ui/i18n/src/main/res/values-*/strings.xml` (45 files) |
| Build tools: AGP 9.5.3, Gradle 9.6.0, daemon JVM | `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties` |
| Ignored build outputs (`app/free/`, `app/play/`, `*.patch`) | `.gitignore` |
| No `android:autoVerify` on the antennapod.org and subscribeonandroid.com link filters (we can't verify domains that aren't ours; Play flagged them). Links still open via the app chooser (1.2.10) | `app/src/main/AndroidManifest.xml` (4 `<intent-filter>` of `MainActivity`) |

## About, license, docs

| Change | Files |
|---|---|
| "Created by IT Guy" banner (left half → Facebook, right half → GitHub), author's website (itguy.com.pl), source code link, "Based on AntennaPod" link, copyright + GPL-3.0 summary, AntennaPod contributors, privacy policy link → our `PRIVACY.md`, Podjebcast entry in licenses | `AboutFragment.java`, `CreatedBannerPreference.java`, `about_created_banner.xml`, `created_banner_half_highlight.xml`, `drawable-nodpi/created.png`, `preferences_about.xml`, `licenses.xml` |
| English README with credits and license; original kept | `README.md`, `README-AntennaPod.md`, `PRIVACY.md`, `docs/podjebcast-icon.png`, `docs/screenshots/*.png` (sample podcasts made up) |
| This file | `docs/FORK_CHANGES.md` |

## Playback

| Change | Files |
|---|---|
| New preference keys (keep the names, they are in backups): `prefAutoRewind`, `prefAutoRewindSteps` (default `1:0.8;60:3;1440:10;20`), `prefRewindAfterInterruption`, `prefContinueQueueAfterNonQueueEpisode`, `prefMarkPlayedRemovesFromQueue`, `prefManualFeedOrder` | `UserPreferences.java` |
| Rewind after pause: automatic / off / fixed 3–30 s | `UserPreferences.java`, `RewindAfterPauseUtils.java`, `PlaybackPreferencesFragment.java`, `preferences_playback.xml`, `ui/preferences/.../arrays.xml` |
| Editable steps of the automatic rewind | `AutoRewindStepsDialog.java`, `UserPreferences.java`, `RewindAfterPauseUtils.java` |
| Separate switch for the short rewind after interruptions | `Media3PlaybackService.java`, `UserPreferences.java`, `preferences_playback.xml` |
| Continue with the first queue episode after an episode outside the queue (option) | `PodDBAdapter.getNextInQueue(item, fallbackToFirst)`, `DBReader.java`, `UserPreferences.shouldContinueQueueAfterNonQueueEpisode()` |
| "Mark as played" removes from the queue (option) | `DBWriter.java`, `UserPreferences.shouldMarkPlayedRemoveFromQueue()` |
| **Fix:** rewind after pause applied twice – removed from `MediaLibrarySessionCallback`, applied only in `Media3PlaybackService.play()` | `MediaLibrarySessionCallback.java`, `Media3PlaybackService.java` |
| **Fix:** notifications during a pause moved the position back | `Media3PlaybackService.java` |
| **Fix:** rewind no longer goes back into a skipped intro | `SkipUtils.java`, `RewindAfterPauseUtils.java` |
| **Fix:** continuous playback stopped when the finished episode was no longer in the queue | `PodDBAdapter.java`, `DBReader.java` |
| **Fix:** play button shown after playback stops | `Media3PlaybackService.java` |
| **Fix:** podcast artwork shown instead of the episode's own (notification, lock screen, car, other apps) when the episode image wasn't in the image cache within 0.5 s at playback start: the episode artwork is loaded properly in the background and replaced; failures are logged (1.2.6) | `MediaItemAdapter.withEpisodeArtwork()` + log in `loadArtworkBitmap()`, `Media3PlaybackService.refreshEpisodeArtwork()` (called from `onMediaItemTransition`) |

## Lists, queue, subscriptions, sorting

| Change | Files |
|---|---|
| Wider drag area in the queue (28dp handle + whole strip left of the cover starts dragging) | `feeditemlist_item.xml`, `QueueRecyclerAdapter.java`, `EpisodeItemListAdapter.java` |
| Manual order of subscriptions (`FeedOrder.MANUAL` = 4), menu entry "Manual order", drag in list and grid, arrange mode with "Done" Snackbar | `FeedOrder.java`, `DBReader.java`, `UserPreferences.getManualFeedOrder()`, `FeedSortDialog.java`, `SubscriptionFragment.java`, `SubscriptionsRecyclerAdapter.java`, `menu/subscriptions.xml` |
| "Number of columns" renamed to "Layout" | `strings.xml`, `menu/subscriptions.xml` |
| Episode titles in lists: up to 3 lines instead of 2, no hyphenation (no "pod-cast" breaks) (1.2.5) | `ui/common/src/main/res/values/styles.xml` (`AntennaPod.TextView.FeedListItemPrimaryTitle`), `EpisodeItemViewHolder.java` (`HYPHENATION_FREQUENCY_NONE`) |
| "Now playing" queue (1.2.7): the current episode (playing, or started and paused) always stays on top as "Now playing" (card + header), the rest under "Up next"; Move to top (menu, gesture, multi-select) puts episodes right below it; playing another episode puts it on top and the previous current right below; Enqueue location Front/Random and undo never go above it; manual sort keeps it on top; drag can't move it or above it; not applied while "Keep sorted" is on | `DBWriter` (`isCurrentMedia`, `firstFreeQueueIndex`, `keepCurrentOnTop`, `moveQueueItemToTopAsCurrent`, `addQueueItemAsNext`, `placeInQueue`, changes in `addQueueItem`, `addQueueItemAt`, `moveQueueItem`, `moveQueueItemsSynchronous`, `reorderQueue`), `Media3PlaybackService` (pins the current episode instead of `addQueueItem`), `QueueSectionDecoration.java` (new), `QueueRecyclerAdapter.hasCurrentOnTop()`, `QueueFragment` (decoration, drag guard, move to top), strings `queue_now_playing_header`, `queue_up_next_header` |
| "Now playing" follow-ups (1.2.8): resetting the position of the current episode only rewinds it (upstream stopped playback and cleared the player); removing the current episode from the queue or marking it as played moves on to the next queue episode (plays if it was playing and continuous playback is on); clearing the queue stops playback; multi-select move to top/bottom keeps the current episode on top; the "Now playing" card can't be multi-selected (no "Select multiple" on it, select all skips it); "Remove from Now playing" in the card's long-press menu stops playback like closing the mini player, so the queue behaves like upstream until something is played again; the queue screen refreshes as soon as the current episode changes or the player is closed (preference listener) | `FeedItemMenuHandler` + `EpisodeMultiSelectActionHandler` (reset position), `Media3PlaybackService` (`currentEpisodeQueueChanged`, `currentEpisodeMarkedPlayed`, `leaveCurrentEpisode`, `startNextInQueue(…, leftQueue, playNext)`), `DBReader.getNextInQueue(item, fallbackToFirst)`, `DBWriter.moveQueueItemsSynchronous`, `SelectableAdapter.isSelectable()` + `QueueRecyclerAdapter.isSelectable()`, `queue_context.xml` (`remove_from_now_playing_item`), `QueueFragment` (+ listener via `PlaybackPreferences.isCurrentlyPlayingKey()`), string `remove_from_now_playing_label` |
| "Download and set as next" / "Set as next" in the episode long-press menu of every episode list (1.2.7): puts the episode right below "Now playing" and downloads it if needed; an already downloading/downloaded episode is only moved | `feeditemlist_context.xml` (`set_as_next_item`), `FeedItemMenuHandler`, `DBWriter.addQueueItemAsNext()`, strings `set_as_next_label`, `download_and_set_as_next_label` |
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
- [ ] Now playing: reset position only rewinds; remove from queue / mark as played -> next episode; clear queue -> playback stops; "Remove from Now playing" and closing the mini player -> card disappears at once, first episode gets its drag handle, queue order unchanged
- [ ] Queue: "Now playing" card on top (also when paused); Move to top goes below it; Play on 3rd item -> it goes on top, previous one right below; "Set as next" from a podcast list; widget list does not show the current episode twice
- [ ] Episode with its own artwork started from the widget: notification shows the episode artwork, not the podcast one
- [ ] Widget: scrollable and fixed variant, buttons, swipe on home screen
- [ ] Export database → import on a clean install restores settings
- [ ] Backup file name `PodjebcastBackup-…`
