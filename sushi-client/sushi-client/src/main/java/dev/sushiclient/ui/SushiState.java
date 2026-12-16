package dev.sushiclient.ui;

import java.lang.ref.WeakReference;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;

/** Timing + sound state for the title screen. Only ever used while the title screen is open. */
public final class SushiState {
    private SushiState() {}

    private static WeakReference<Screen> lastTitle = new WeakReference<>(null);
    private static long introStart = -1;
    private static int chimeIdx = 0;
    /** Set by the loading overlay once it starts fading so the menu can animate in underneath it. */
    private static boolean released = false;

    /** @return true if this is a new title screen instance (not just a window resize). */
    public static boolean onTitleInit(Screen screen) {
        if (lastTitle.get() == screen) return false;
        lastTitle = new WeakReference<>(screen);
        introStart = -1;
        chimeIdx = 0;
        return true;
    }

    public static void releaseIntro() {
        released = true;
    }

    public static boolean isTitle() {
        return MinecraftClient.getInstance().currentScreen instanceof TitleScreen;
    }

    public static float time() {
        return Util.getMeasuringTimeMs() / 1000f;
    }

    /** Milliseconds since the menu intro began, or -1 while the loading screen is still covering it. */
    public static float introMs() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getOverlay() != null && !released) {
            introStart = -1;
            return -1f;
        }
        if (introStart < 0) introStart = Util.getMeasuringTimeMs();
        return Util.getMeasuringTimeMs() - introStart;
    }

    // ---------------------------------------------------------------- sounds

    public static void play(SoundEvent e, float pitch, float volume) {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(e, pitch, volume));
    }

    public static void play(RegistryEntry<SoundEvent> e, float pitch, float volume) {
        play(e.value(), pitch, volume);
    }

    public static void hoverSound() {
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.9f, 0.18f);
    }

    public static void clickSound() {
        play(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.25f, 0.45f);
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.35f);
    }

    /** Little rising arpeggio when the menu first appears. */
    public static void tickChime() {
        float ms = introMs();
        if (ms < 0) return;
        float[] at = {0f, 110f, 230f, 360f};
        float[] pitch = {0.9f, 1.12f, 1.34f, 1.68f};
        while (chimeIdx < at.length && ms >= at[chimeIdx]) {
            play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, pitch[chimeIdx], 0.5f);
            chimeIdx++;
        }
    }
}
