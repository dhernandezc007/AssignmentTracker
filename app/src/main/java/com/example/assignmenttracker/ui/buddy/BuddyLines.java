package com.example.assignmenttracker.ui.buddy;

import androidx.annotation.ArrayRes;
import androidx.annotation.NonNull;

import com.example.assignmenttracker.R;

/** Which string-array holds the lines for each mood. */
final class BuddyLines {

    private BuddyLines() {
    }

    @ArrayRes
    static int forMood(@NonNull StudyBuddy.Mood m) {
        switch (m) {
            case EMPTY:
                return R.array.buddy_lines_empty;
            case CAUGHT_UP:
                return R.array.buddy_lines_caught_up;
            case OVERDUE:
                return R.array.buddy_lines_overdue;
            case DUE_TODAY:
                return R.array.buddy_lines_today;
            case CELEBRATE:
                return R.array.buddy_lines_celebrate;
            case SEED:
                return R.array.buddy_lines_seed;
            default:
                return R.array.buddy_lines_steady;
        }
    }
}
