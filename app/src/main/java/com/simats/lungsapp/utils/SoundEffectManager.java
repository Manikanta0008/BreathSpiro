package com.simats.lungsapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.simats.lungsapp.R;

/**
 * Manages sound effects for breathing phases (inhale, hold, exhale).
 * Uses SoundPool for low-latency audio playback.
 */
public class SoundEffectManager {

    private static final String PREF_KEY = "sound_effects_enabled";

    private SoundPool soundPool;
    private int soundInhale;
    private int soundHold;
    private int soundExhale;
    private int soundComplete;
    private boolean loaded = false;
    private boolean enabled;

    public SoundEffectManager(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        enabled = prefs.getBoolean(PREF_KEY, true); // default ON

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(attrs)
                .build();

        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            loaded = true;
        });

        // Load sound resources
        soundInhale = soundPool.load(context, R.raw.inhale_chime, 1);
        soundHold = soundPool.load(context, R.raw.hold_tone, 1);
        soundExhale = soundPool.load(context, R.raw.exhale_chime, 1);
        soundComplete = soundPool.load(context, R.raw.session_complete, 1);
    }

    public void playInhale() {
        if (enabled && loaded) {
            soundPool.play(soundInhale, 0.7f, 0.7f, 1, 0, 1.0f);
        }
    }

    public void playHold() {
        if (enabled && loaded) {
            soundPool.play(soundHold, 0.5f, 0.5f, 1, 0, 1.0f);
        }
    }

    public void playExhale() {
        if (enabled && loaded) {
            soundPool.play(soundExhale, 0.7f, 0.7f, 1, 0, 1.0f);
        }
    }

    public void playComplete() {
        if (enabled && loaded) {
            soundPool.play(soundComplete, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Save the sound preference.
     */
    public static void savePreference(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean(PREF_KEY, enabled).apply();
    }

    /**
     * Check if sound is enabled.
     */
    public static boolean isEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return prefs.getBoolean(PREF_KEY, true);
    }

    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}
