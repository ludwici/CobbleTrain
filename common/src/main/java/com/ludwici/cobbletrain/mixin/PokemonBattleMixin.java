package com.ludwici.cobbletrain.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.ludwici.cobbletrain.TrainingBattleAccess;
import com.ludwici.cobbletrain.TrainingSession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PokemonBattle.class, remap = false)
public abstract class PokemonBattleMixin implements TrainingBattleAccess {
    @Unique
    private TrainingSession cobbletrain$session;

    @Override
    public TrainingSession cobbletrain$getSession() {
        return cobbletrain$session;
    }

    @Override
    public void cobbletrain$setSession(TrainingSession session) {
        cobbletrain$session = session;
    }

    @Inject(method = "end", at = @At("TAIL"))
    private void cobbletrain$restoreAfterNativeCleanup(CallbackInfo ci) {
        if (cobbletrain$session != null) {
            cobbletrain$session.restoreHealth();
        }
    }

    @Redirect(method = "end", at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;heal()V"), require = 0)
    private void cobbletrain$avoidWildFullHeal(Pokemon pokemon) {
        if (cobbletrain$session == null || !cobbletrain$session.isOpponent(pokemon)) {
            pokemon.heal();
        }
    }
}
