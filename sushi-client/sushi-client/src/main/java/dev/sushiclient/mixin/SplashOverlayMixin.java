package dev.sushiclient.mixin;

import java.util.Optional;
import java.util.function.Consumer;

import dev.sushiclient.ui.SushiLoading;
import dev.sushiclient.ui.SushiState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the Sushi Client start-up screen over the Mojang one (game launch only - the F3+T
 * resource reload overlay is left alone). The vanilla overlay still runs underneath, so loading,
 * fading and removal behave exactly as before.
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Unique private ResourceReload sushi$reload;
    @Unique private boolean sushi$reloading;
    @Unique private long sushi$start = -1L;
    @Unique private long sushi$done = -1L;

    @Inject(method = "<init>", at = @At("TAIL"), require = 0)
    private void sushi$init(MinecraftClient client, ResourceReload monitor, Consumer<Optional<Throwable>> handler,
                            boolean reloading, CallbackInfo ci) {
        this.sushi$reload = monitor;
        this.sushi$reloading = reloading;
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void sushi$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (sushi$reload == null || sushi$reloading) return;

        long now = Util.getMeasuringTimeMs();
        if (sushi$start < 0) sushi$start = now;
        if (sushi$done < 0 && sushi$reload.isComplete()) sushi$done = now;

        float f = sushi$done >= 0 ? (now - sushi$done) / 1000f : -1f;
        float alpha = f >= 1f ? 1f - Math.min(1f, f - 1f) : 1f;

        // let the menu start animating in underneath while we fade out
        if (alpha < 0.55f) SushiState.releaseIntro();
        if (alpha <= 0.002f) return;

        SushiLoading.draw(context, context.getScaledWindowWidth(), context.getScaledWindowHeight(),
                alpha, sushi$reload.getProgress(), (now - sushi$start) / 1000f);
    }
}
