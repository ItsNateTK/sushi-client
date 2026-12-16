package dev.sushiclient.mixin;

import dev.sushiclient.ui.SushiLogo;
import dev.sushiclient.ui.SushiState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.LogoDrawer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the Minecraft logo on the title screen with the Sushi Client logo. */
@Mixin(LogoDrawer.class)
public abstract class LogoDrawerMixin {
    @Inject(method = "draw(Lnet/minecraft/client/gui/DrawContext;IF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void sushi$draw3(DrawContext context, int screenWidth, float alpha, CallbackInfo ci) {
        if (!SushiState.isTitle()) return;
        SushiLogo.drawTitle(context, screenWidth, alpha, 30);
        ci.cancel();
    }

    @Inject(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void sushi$draw4(DrawContext context, int screenWidth, float alpha, int y, CallbackInfo ci) {
        if (!SushiState.isTitle()) return;
        SushiLogo.drawTitle(context, screenWidth, alpha, y);
        ci.cancel();
    }
}
