package dev.sushiclient.mixin;

import dev.sushiclient.ui.SushiState;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the vanilla click sound for the Sushi chime on the title screen only. */
@Mixin(ClickableWidget.class)
public abstract class ClickableWidgetMixin {
    @Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true, require = 0)
    private void sushi$click(SoundManager soundManager, CallbackInfo ci) {
        Object self = this;
        if (!(self instanceof ButtonWidget) || !SushiState.isTitle()) return;
        SushiState.clickSound();
        ci.cancel();
    }
}
