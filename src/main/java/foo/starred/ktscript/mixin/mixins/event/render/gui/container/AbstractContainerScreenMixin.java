package foo.starred.ktscript.mixin.mixins.event.render.gui.container;

import foo.starred.ktscript.api.event.impl.GuiEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @Inject(method = "extractSlots", at = @At("HEAD"), cancellable = true)
    private void ktscript$extractSlots$pre(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (new GuiEvent.Slots.Render.Menu.Start(graphics).post()) ci.cancel();
    }

    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void ktscript$extractSlots$post(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        new GuiEvent.Slots.Render.Menu.End(graphics).post();
    }

    @Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
    private void ktscript$extractSlot$pre(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (new GuiEvent.Slots.Render.Any.Pre(graphics, slot).post()) ci.cancel();
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void ktscript$extractSlot$post(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        new GuiEvent.Slots.Render.Any.Post(graphics, slot).post();
    }
}
