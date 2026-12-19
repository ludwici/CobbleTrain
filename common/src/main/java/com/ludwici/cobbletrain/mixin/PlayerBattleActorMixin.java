package com.ludwici.cobbletrain.mixin;

import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.ludwici.cobbletrain.TrainingBattleAccess;
import com.ludwici.cobbletrain.TrainingSession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerBattleActor.class, remap = false)
public abstract class PlayerBattleActorMixin {
    @Inject(method = "awardExperience", at = @At("HEAD"), cancellable = true)
    private void cobbletrain$deferExperience(BattlePokemon pokemon, int experience, CallbackInfo ci) {
        PlayerBattleActor actor = (PlayerBattleActor) (Object) this;
        TrainingSession session = TrainingBattleAccess.get(actor.getBattle());
        if (session != null) {
            session.recordExperience(pokemon, experience);
            ci.cancel();
        }
    }
}
