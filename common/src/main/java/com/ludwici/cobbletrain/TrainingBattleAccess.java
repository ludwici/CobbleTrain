package com.ludwici.cobbletrain;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;

public interface TrainingBattleAccess {
    TrainingSession cobbletrain$getSession();

    void cobbletrain$setSession(TrainingSession session);

    static TrainingSession get(PokemonBattle battle) {
        return ((TrainingBattleAccess) battle).cobbletrain$getSession();
    }
}
