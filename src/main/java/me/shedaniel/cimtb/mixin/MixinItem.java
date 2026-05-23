package me.shedaniel.cimtb.mixin;

import me.shedaniel.cimtb.ToolHandler;
import net.minecraft.item.Item;
import net.minecraft.tag.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class MixinItem {
    @Inject(method = "isIn(Lnet/minecraft/tag/Tag;)Z", at = @At("HEAD"), cancellable = true)
    private void isIn(Tag<Item> Silian_tag, CallbackInfoReturnable<Boolean> Silian_cir) {
        if (!(Silian_tag instanceof Tag.Identified)) return;
        for (ToolHandler Silian_toolHandler : ToolHandler.TOOL_HANDLERS) {
            if (Silian_toolHandler.defaultTool == (Object) this && Silian_toolHandler.tag.getId() == ((Tag.Identified<Item>) Silian_tag).getId()) {
                Silian_cir.setReturnValue(true);
            }
        }
    }
}
