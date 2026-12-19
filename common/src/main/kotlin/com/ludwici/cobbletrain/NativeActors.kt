package com.ludwici.cobbletrain

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon

object NativeActors {
    @JvmStatic
    fun wild(pokemon: BattlePokemon): PokemonBattleActor {
        return PokemonBattleActor(pokemon.uuid, pokemon, Cobblemon.config.defaultFleeDistance)
    }
}
