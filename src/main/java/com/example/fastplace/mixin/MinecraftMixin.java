package com.example.fastplace.mixin;

import com.example.fastplace.FastPlaceLogic;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A "mixin" lets us add a small piece of code inside a vanilla class.
 *
 * In Minecraft.startUseItem() (what runs when you right-click) vanilla does
 *     this.rightClickDelay = 4;
 * We run right AFTER that line and replace the 4 with the player's chosen delay.
 * We hook the line itself (not the end of the method) because the method has several
 * early "return"s that would skip the end.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    // Gives us access to vanilla's private field of the same name.
    @Shadow
    private int rightClickDelay;

    @Inject(
            method = "startUseItem",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Minecraft;rightClickDelay:I",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER))
    private void fastplace$shortenDelay(CallbackInfo ci) {
        int delay = FastPlaceLogic.delayFor((Minecraft) (Object) this);
        if (delay >= 0) {
            this.rightClickDelay = delay;
        }
    }
}
