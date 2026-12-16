package dev.sushiclient.mixin;

import dev.sushiclient.ui.SushiButtons;
import dev.sushiclient.ui.SushiState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restyles vanilla buttons, but only while the title screen is open. In-game menus are untouched. */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void sushi$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Object self = this;
        if (!(self instanceof ButtonWidget) || !SushiState.isTitle()) return;
        SushiButtons.render((ClickableWidget) self, context);
        ci.cancel();
    }
}
