package de.danoeh.antennapod.playback.base;

import java.util.concurrent.TimeUnit;

/**
 * This class calculates the proper rewind time after the pause and resume.
 * <p>
 * User might lose context if he/she pauses and resumes the media after longer time.
 * Media file should be "rewinded" x seconds after user resumes the playback.
 */
public abstract class RewindAfterPauseUtils {
    public static final long ELAPSED_TIME_FOR_SHORT_REWIND = TimeUnit.MINUTES.toMillis(1);
    public static final long ELAPSED_TIME_FOR_MEDIUM_REWIND = TimeUnit.HOURS.toMillis(1);
    public static final long ELAPSED_TIME_FOR_LONG_REWIND = TimeUnit.DAYS.toMillis(1);

    public static final long MINIMUM_REWIND = TimeUnit.MILLISECONDS.toMillis(800);
    public static final long SHORT_REWIND = TimeUnit.SECONDS.toMillis(3);
    public static final long MEDIUM_REWIND = TimeUnit.SECONDS.toMillis(10);
    public static final long LONG_REWIND = TimeUnit.SECONDS.toMillis(20);

    /**
     * @param currentPosition  current position in a media file in ms
     * @param lastPlayedTimeStatistics  timestamp when was media paused
     * @param fixedRewindSecs  user setting: negative = automatic (depends on pause length),
     *                         0 = no rewind, positive = always rewind this many seconds
     * @return  new rewinded position for playback in milliseconds
     */
    public static int calculatePositionWithRewind(int currentPosition, long lastPlayedTimeStatistics,
                                                  int fixedRewindSecs) {
        if (fixedRewindSecs < 0) {
            return calculatePositionWithRewind(currentPosition, lastPlayedTimeStatistics);
        } else if (fixedRewindSecs == 0 || currentPosition <= 0 || lastPlayedTimeStatistics <= 0) {
            return currentPosition;
        }
        return Math.max(currentPosition - (int) TimeUnit.SECONDS.toMillis(fixedRewindSecs), 0);
    }

    /**
     * Like {@link #calculatePositionWithRewind(int, long, int)}, but the automatic mode uses the given steps.
     *
     * @param pauseThresholdsMs ascending pause lengths (ms) separating the steps
     * @param rewindsMs         rewind (ms) for each step, length = pauseThresholdsMs.length + 1;
     *                          rewindsMs[i] is used for pauses up to pauseThresholdsMs[i], the last one for longer
     */
    public static int calculatePositionWithRewind(int currentPosition, long lastPlayedTimeStatistics,
                                                  int fixedRewindSecs, long[] pauseThresholdsMs,
                                                  long[] rewindsMs) {
        if (fixedRewindSecs >= 0) {
            return calculatePositionWithRewind(currentPosition, lastPlayedTimeStatistics, fixedRewindSecs);
        }
        return calculatePositionWithSteps(currentPosition, lastPlayedTimeStatistics, pauseThresholdsMs, rewindsMs);
    }

    /**
     * Automatic rewind with custom steps (see above).
     */
    public static int calculatePositionWithSteps(int currentPosition, long lastPlayedTimeStatistics,
                                                 long[] pauseThresholdsMs, long[] rewindsMs) {
        if (pauseThresholdsMs == null || rewindsMs == null || rewindsMs.length != pauseThresholdsMs.length + 1) {
            return calculatePositionWithRewind(currentPosition, lastPlayedTimeStatistics);
        }
        if (currentPosition <= 0 || lastPlayedTimeStatistics <= 0) {
            return currentPosition;
        }
        long elapsedTime = System.currentTimeMillis() - lastPlayedTimeStatistics;
        if (elapsedTime <= 0) {
            return currentPosition;
        }
        long rewindTime = rewindsMs[rewindsMs.length - 1];
        for (int i = 0; i < pauseThresholdsMs.length; i++) {
            if (elapsedTime <= pauseThresholdsMs[i]) {
                rewindTime = rewindsMs[i];
                break;
            }
        }
        return Math.max(currentPosition - (int) rewindTime, 0);
    }

    public static int calculatePositionWithRewind(int currentPosition, long lastPlayedTimeStatistics) {
        if (currentPosition > 0 && lastPlayedTimeStatistics > 0) {
            long elapsedTime = System.currentTimeMillis() - lastPlayedTimeStatistics;
            long rewindTime = 0;

            if (elapsedTime > ELAPSED_TIME_FOR_LONG_REWIND) {
                rewindTime = LONG_REWIND;
            } else if (elapsedTime > ELAPSED_TIME_FOR_MEDIUM_REWIND) {
                rewindTime = MEDIUM_REWIND;
            } else if (elapsedTime > ELAPSED_TIME_FOR_SHORT_REWIND) {
                rewindTime = SHORT_REWIND;
            } else if (elapsedTime > 0) {
                rewindTime = MINIMUM_REWIND;
            }

            int newPosition = currentPosition - (int) rewindTime;

            return Math.max(newPosition, 0);
        } else {
            return currentPosition;
        }
    }
}
