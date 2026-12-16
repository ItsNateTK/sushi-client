package dev.sushiclient;

import dev.sushiclient.ui.SushiParticles;
import dev.sushiclient.ui.SushiState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;

/**
 * Sushi Client - main menu only.
 *
 * Compatibility with Essential: we never replace the TitleScreen class and never touch its widget list.
 * We only restyle vanilla button *rendering* while the title screen is open, and draw a light overlay
 * after it. Essential's own sidebar / skin preview / buttons are untouched.
 */
public class SushiClient implements ClientModInitializer {
    public static final String MOD_ID = "sushiclient";

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen)) return;
            // AFTER_INIT also fires on window resize; only hook a screen once.
            if (!SushiState.onTitleInit(screen)) return;

            ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, tickDelta) -> {
                SushiState.tickChime();
                SushiParticles.renderTitleExtras(ctx, s.width, s.height);
            });
        });
    }
}
