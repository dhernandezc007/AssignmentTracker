package com.example.assignmenttracker.ui.buddy;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.assignmenttracker.ui.assignments.HomeItem;

import java.util.List;
import java.util.Random;
import java.util.function.ToIntFunction;

/**
 * The study buddy's state: who it is, what mood it's in, which line it's saying, and when to
 * hop. Lives through rotation, so a cheer in progress, the current line and the seed count it
 * last saw aren't lost or replayed. {@link StudyBuddyController} only draws this.
 *
 * <p>The line follows the home list's mood. After a mark done it cheers for {@link #CHEER_MS},
 * then goes back to the mood. A mark done that earns a milpa seed gets the seed line instead.
 */
public class BuddyViewModel extends ViewModel {

    public static final long CHEER_MS = 4500;

    /** Where the abuelita / abuelo choice is kept. */
    public interface WhoStore {
        @NonNull
        StudyBuddy.Who load();

        void save(@NonNull StudyBuddy.Who who);
    }

    /** Delayed work on the main thread (a Handler in the app, a fake in tests). */
    public interface Timer {
        void schedule(@NonNull Runnable r, long delayMs);

        void cancel(@NonNull Runnable r);
    }

    /** What the strip shows. {@code mood} is null (bubble empty) until the home list loads. */
    public static final class State {
        @NonNull public final StudyBuddy.Who who;
        @Nullable public final StudyBuddy.Mood mood;
        /** Index into the mood's lines; -1 with no mood. */
        public final int line;
        /** Goes up by one per hop; the view hops when it changes (not on its first look). */
        public final int hops;

        State(@NonNull StudyBuddy.Who who, @Nullable StudyBuddy.Mood mood, int line, int hops) {
            this.who = who;
            this.mood = mood;
            this.line = line;
            this.hops = hops;
        }
    }

    private final WhoStore store;
    private final Timer timer;
    private final ToIntFunction<StudyBuddy.Mood> lineCount;
    private final Random random;
    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final Runnable endCheer = this::endCheer;

    @NonNull private StudyBuddy.Who who;
    /** The home list's mood, or null before it loads. */
    @Nullable private StudyBuddy.Mood homeMood;
    /** The mood whose line is showing (CELEBRATE / SEED while cheering). */
    @Nullable private StudyBuddy.Mood shown;
    private int line = -1;
    private int hops;
    private boolean cheering;
    /** Milpa seeds waiting when last told; -1 before the first count, so launch never "earns" one. */
    private int seenSeeds = -1;

    public BuddyViewModel(@NonNull WhoStore store, @NonNull Timer timer,
                          @NonNull ToIntFunction<StudyBuddy.Mood> lineCount, @NonNull Random random) {
        this.store = store;
        this.timer = timer;
        this.lineCount = lineCount;
        this.random = random;
        this.who = store.load();
        emit();
    }

    @NonNull
    public LiveData<State> getState() {
        return state;
    }

    /** The home list changed. A new mood gets a new line, unless it's mid-cheer. */
    public void onHomeItems(@Nullable List<HomeItem> items) {
        StudyBuddy.Mood next = StudyBuddy.moodFor(items);
        if (next == homeMood) return;
        homeMood = next;
        if (cheering) return;
        say(next, false);
        emit();
    }

    /** An assignment was just marked done: ¡a celebrar! */
    public void celebrate() {
        cheer(StudyBuddy.Mood.CELEBRATE);
    }

    /** The milpa's seed count. More than last time means a mark done just earned one. */
    public void onSeeds(int seeds) {
        if (seenSeeds >= 0 && seeds > seenSeeds) cheer(StudyBuddy.Mood.SEED);
        seenSeeds = seeds;
    }

    /** Tap on the bubble: a different line in the same mood. */
    public void nextLine() {
        say(shown != null ? shown : currentMood(), true);
        emit();
    }

    /** Tap on the avatar: abuelita ⇄ abuelo, remembered. */
    public void switchWho() {
        who = who.other();
        store.save(who);
        hops++;
        emit();
    }

    private void cheer(@NonNull StudyBuddy.Mood m) {
        cheering = true;
        say(m, false);
        hops++;
        emit();
        timer.cancel(endCheer);
        timer.schedule(endCheer, CHEER_MS);
    }

    private void endCheer() {
        cheering = false;
        say(currentMood(), false);
        emit();
    }

    @NonNull
    private StudyBuddy.Mood currentMood() {
        return homeMood != null ? homeMood : StudyBuddy.Mood.STEADY;
    }

    /** Picks a line for {@code m}; the same mood again (or a tap) never repeats the last one. */
    private void say(@NonNull StudyBuddy.Mood m, boolean fresh) {
        int avoid = (m == shown || fresh) ? line : -1;
        line = StudyBuddy.pick(lineCount.applyAsInt(m), avoid, random);
        shown = m;
    }

    private void emit() {
        state.setValue(new State(who, shown, shown != null ? line : -1, hops));
    }

    @Override
    protected void onCleared() {
        timer.cancel(endCheer);
    }

    // ---- app wiring ----

    private static final String PREFS = "study_buddy";
    private static final String KEY_WHO = "who";

    @NonNull
    public static ViewModelProvider.Factory factory(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                WhoStore store = new WhoStore() {
                    @NonNull
                    @Override
                    public StudyBuddy.Who load() {
                        return StudyBuddy.Who.parse(prefs.getString(KEY_WHO, null));
                    }

                    @Override
                    public void save(@NonNull StudyBuddy.Who who) {
                        prefs.edit().putString(KEY_WHO, who.name()).apply();
                    }
                };
                Handler handler = new Handler(Looper.getMainLooper());
                Timer timer = new Timer() {
                    @Override
                    public void schedule(@NonNull Runnable r, long delayMs) {
                        handler.postDelayed(r, delayMs);
                    }

                    @Override
                    public void cancel(@NonNull Runnable r) {
                        handler.removeCallbacks(r);
                    }
                };
                Resources res = app.getResources();
                return (T) new BuddyViewModel(store, timer,
                        m -> res.getStringArray(BuddyLines.forMood(m)).length, new Random());
            }
        };
    }
}
