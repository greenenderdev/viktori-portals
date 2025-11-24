package pl.viktori.mixin;

import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.viktori.ViktoriPortalsMod;

import java.util.Arrays;

@Mixin(ServerPlayNetworkHandler.class)
public class SignUpdateMixin {

    @Inject(method = "onUpdateSign", at = @At("TAIL"))
    private void onSignUpdate(UpdateSignC2SPacket packet, CallbackInfo ci) {
        ViktoriPortalsMod.updatePotentialPortalExit(packet.getPos(), Arrays.asList(packet.getText()));
    }

}
