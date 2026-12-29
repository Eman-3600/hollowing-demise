package net.eman3600.hdemise.mixin.server;

import net.eman3600.hdemise.cardinal_components.SoulComponent;
import net.eman3600.hdemise.cardinal_components.TutorialComponent;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {
    @Shadow public ServerPlayerEntity player;

    @Inject(method = "onUpdatePlayerAbilities", at = @At("TAIL"))
    private void hdemise$onUpdatePlayerAbilities(UpdatePlayerAbilitiesC2SPacket packet, CallbackInfo ci) {
        SoulComponent sc = SoulComponent.of(this.player);

        if (sc.isGhost() && packet.isFlying() && !player.isCreative() && !player.isSpectator()) {
            TutorialComponent.completeTutorial(player, TutorialComponent.FLIGHT_TUTORIAL);
        }
    }
}
