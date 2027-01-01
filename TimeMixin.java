package com.example.tpsmod.mixin;

import com.example.tpsmod.TpsMod;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TimeMixin {
    @Inject(method = "handleSetTime", at = @At("TAIL"))
    private void onTime(ClientboundSetTimePacket packet, CallbackInfo ci) {
        TpsMod.update(packet.gameTime());
    }
}
