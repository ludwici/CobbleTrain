package com.ludwici.cobbletrain.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.server.BattleChallengePacket;
import com.cobblemon.mod.common.net.serverhandling.ChallengeHandler;
import com.ludwici.cobbletrain.TrainingBattles;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChallengeHandler.class, remap = false)
public abstract class ChallengeHandlerMixin {
    @Inject(method = "handle(Lcom/cobblemon/mod/common/net/messages/server/BattleChallengePacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void cobbletrain$challengeOwnPokemon(BattleChallengePacket packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        if (player.level().getEntity(packet.getTargetedEntityId()) instanceof PokemonEntity target && player.getUUID().equals(target.getOwnerUUID())) {
            ci.cancel();
            TrainingBattles.start(player, target, packet.getSelectedPokemonId());
        }
    }
}
