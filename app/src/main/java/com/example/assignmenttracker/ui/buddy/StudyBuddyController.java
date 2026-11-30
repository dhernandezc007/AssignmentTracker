package com.example.assignmenttracker.ui.buddy;

import android.content.res.Resources;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.lifecycle.LifecycleOwner;

import com.example.assignmenttracker.R;
import com.example.assignmenttracker.ui.fiesta.Motion;

/**
 * Draws the study buddy strip from {@link BuddyViewModel}: the avatar, the line in the bubble,
 * and the hop. Tap the avatar to switch abuelita ⇄ abuelo, tap the bubble to hear something else.
 * The bubble is not a live region: the Undo snackbar stays the only thing spoken on mark done
 * (DES-3-3).
 */
public final class StudyBuddyController {

    private final ImageView avatar;
    private final TextView bubble;
    /** Hops seen so far; -1 until the first state, so a rotation doesn't replay a hop. */
    private int seenHops = -1;

    public StudyBuddyController(@NonNull ImageView avatar, @NonNull TextView bubble,
                                @NonNull LifecycleOwner owner, @NonNull BuddyViewModel vm) {
        this.avatar = avatar;
        this.bubble = bubble;
        avatar.setOnClickListener(v -> vm.switchWho());
        bubble.setOnClickListener(v -> vm.nextLine());
        // TalkBack: "Double-tap to hear something else".
        ViewCompat.replaceAccessibilityAction(bubble, AccessibilityActionCompat.ACTION_CLICK,
                res().getString(R.string.buddy_action_next), null);
        vm.getState().observe(owner, this::render);
    }

    /** Call from onDestroy. */
    public void release() {
        avatar.animate().cancel();
    }

    private void render(@NonNull BuddyViewModel.State s) {
        boolean abuelita = s.who == StudyBuddy.Who.ABUELITA;
        avatar.setImageResource(abuelita ? R.drawable.buddy_abuelita : R.drawable.buddy_abuelo);
        avatar.setContentDescription(res().getString(abuelita ? R.string.buddy_cd_abuelita : R.string.buddy_cd_abuelo));
        // TalkBack: "Double-tap to switch to Abuelo".
        ViewCompat.replaceAccessibilityAction(avatar, AccessibilityActionCompat.ACTION_CLICK,
                res().getString(abuelita ? R.string.buddy_action_switch_to_abuelo
                        : R.string.buddy_action_switch_to_abuelita), null);

        if (s.mood != null && s.line >= 0) {
            String[] lines = res().getStringArray(BuddyLines.forMood(s.mood));
            bubble.setText(lines[Math.min(s.line, lines.length - 1)]);
        }

        if (seenHops >= 0 && s.hops > seenHops) hop();
        seenHops = s.hops;
    }

    /** A happy little hop. Skipped when animations are off. */
    private void hop() {
        if (!Motion.enabled(avatar.getContext())) return;
        float lift = -10 * res().getDisplayMetrics().density;
        avatar.animate().cancel();
        avatar.setPivotY(avatar.getHeight());
        avatar.animate()
                .scaleX(1.12f).scaleY(1.12f).translationY(lift).rotation(-8)
                .setDuration(160)
                .withEndAction(() -> avatar.animate()
                        .scaleX(1f).scaleY(1f).translationY(0).rotation(0)
                        .setInterpolator(new OvershootInterpolator(3f))
                        .setDuration(420)
                        .start())
                .start();
    }

    @NonNull
    private Resources res() {
        return avatar.getResources();
    }
}
