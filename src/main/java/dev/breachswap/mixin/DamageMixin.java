package dev.breachswap.mixin;

import dev.breachswap.Detector;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class DamageMixin {
    // TAIL is only reached on the client thread.
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void breachswap$damage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        Detector.onDamage(packet);
    }
}
