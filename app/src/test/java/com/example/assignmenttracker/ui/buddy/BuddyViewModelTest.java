package com.example.assignmenttracker.ui.buddy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.assignmenttracker.data.entity.Assignment;
import com.example.assignmenttracker.ui.assignments.HomeItem;
import com.example.assignmenttracker.ui.assignments.HomeItems;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;

/** The buddy's state, moved out of the screen so it survives rotation. */
public class BuddyViewModelTest {

    @Rule
    public InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private final FakeStore store = new FakeStore();
    private final FakeTimer timer = new FakeTimer();
    private BuddyViewModel vm;

    /** Not a field initializer: it emits on creation, which needs the rule above in place. */
    @Before
    public void setUp() {
        vm = new BuddyViewModel(store, timer, m -> 4, new Random(7));
    }

    private BuddyViewModel.State state() {
        return vm.getState().getValue();
    }

    @Test
    public void startsAsTheStoredBuddyWithAnEmptyBubble() {
        assertEquals(StudyBuddy.Who.ABUELITA, state().who);
        assertNull("nothing to say until the list loads", state().mood);
        assertEquals(-1, state().line);
    }

    @Test
    public void followsTheHomeMood() {
        vm.onHomeItems(empty());
        assertEquals(StudyBuddy.Mood.EMPTY, state().mood);
        vm.onHomeItems(oneOpen());
        assertEquals(StudyBuddy.Mood.STEADY, state().mood);
    }

    @Test
    public void celebrateCheersHopsThenGoesBackToTheMood() {
        vm.onHomeItems(oneOpen());
        int hops = state().hops;
        vm.celebrate();
        assertEquals(StudyBuddy.Mood.CELEBRATE, state().mood);
        assertEquals(hops + 1, state().hops);
        assertEquals(BuddyViewModel.CHEER_MS, timer.delay);

        vm.onHomeItems(empty()); // a mood change mid-cheer waits for the cheer
        assertEquals(StudyBuddy.Mood.CELEBRATE, state().mood);

        timer.fire();
        assertEquals(StudyBuddy.Mood.EMPTY, state().mood);
    }

    @Test
    public void aNewSeedGetsTheSeedLineButTheFirstCountDoesNot() {
        vm.onHomeItems(oneOpen());
        vm.onSeeds(2);
        assertEquals("first count is a baseline", StudyBuddy.Mood.STEADY, state().mood);
        vm.onSeeds(1); // planted one
        assertEquals(StudyBuddy.Mood.STEADY, state().mood);
        vm.onSeeds(2); // earned one
        assertEquals(StudyBuddy.Mood.SEED, state().mood);
    }

    @Test
    public void nextLineNeverRepeats() {
        vm.onHomeItems(oneOpen());
        for (int i = 0; i < 20; i++) {
            int before = state().line;
            vm.nextLine();
            assertNotEquals(before, state().line);
            assertTrue(state().line >= 0 && state().line < 4);
        }
    }

    @Test
    public void switchWhoIsRememberedAndHops() {
        int hops = state().hops;
        vm.switchWho();
        assertEquals(StudyBuddy.Who.ABUELO, state().who);
        assertEquals(StudyBuddy.Who.ABUELO, store.saved);
        assertEquals(hops + 1, state().hops);
    }

    private static List<HomeItem> empty() {
        return HomeItems.build(Collections.emptyList(), false, 0L, UTC);
    }

    private static List<HomeItem> oneOpen() {
        return HomeItems.build(List.of(Assignment.newTodo("a", "A", 1L)), false, 0L, UTC);
    }

    static final class FakeStore implements BuddyViewModel.WhoStore {
        StudyBuddy.Who saved;

        @NonNull
        @Override
        public StudyBuddy.Who load() {
            return StudyBuddy.Who.ABUELITA;
        }

        @Override
        public void save(@NonNull StudyBuddy.Who who) {
            saved = who;
        }
    }

    static final class FakeTimer implements BuddyViewModel.Timer {
        Runnable pending;
        long delay;

        @Override
        public void schedule(@NonNull Runnable r, long delayMs) {
            pending = r;
            delay = delayMs;
        }

        @Override
        public void cancel(@NonNull Runnable r) {
            if (pending == r) pending = null;
        }

        void fire() {
            Runnable r = pending;
            pending = null;
            if (r != null) r.run();
        }
    }
}
