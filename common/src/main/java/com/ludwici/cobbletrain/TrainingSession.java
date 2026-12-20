package com.ludwici.cobbletrain;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.pokemon.experience.BattleExperienceSource;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;

import java.util.List;
import java.util.UUID;

public final class TrainingSession {
    private final UUID playerId;
    private final Pokemon challenger;
    private final Pokemon opponent;
    private final int challengerHealth;
    private final int opponentHealth;
    private final int challengerFaintTimer;
    private final int opponentFaintTimer;
    private int experience;
    private boolean rewarded;

    public TrainingSession(UUID playerId, Pokemon challenger, Pokemon opponent) {
        this.playerId = playerId;
        this.challenger = challenger;
        this.opponent = opponent;
        challengerHealth = challenger.getCurrentHealth();
        opponentHealth = opponent.getCurrentHealth();
        challengerFaintTimer = challenger.getFaintedTimer();
        opponentFaintTimer = opponent.getFaintedTimer();
    }

    public UUID playerId() {
        return playerId;
    }

    public void restoreHealth() {
        restoreHealth(challenger, challengerHealth, challengerFaintTimer);
        restoreHealth(opponent, opponentHealth, opponentFaintTimer);
    }

    private static void restoreHealth(Pokemon pokemon, int health, int faintTimer) {
        PokemonEntity entity = pokemon.getEntity();
        if (entity != null && (pokemon.getCurrentHealth() <= 0 || entity.isDeadOrDying() || entity.isRemoved() || entity.deathTime > 0)) {
            pokemon.recall();
            if (!entity.isRemoved()) {
                entity.discard();
            }
        }
        pokemon.setCurrentHealth(Math.min(health, pokemon.getMaxHealth()));
        pokemon.setFaintedTimer(faintTimer);
    }

    public boolean isOpponent(Pokemon pokemon) {
        return pokemon == opponent;
    }

    public void recordExperience(BattlePokemon pokemon, int amount) {
        if (pokemon.getOriginalPokemon() == challenger && amount > 0) {
            experience = amount;
        }
    }

    public void awardExperience(PokemonBattle battle) {
        if (rewarded || experience <= 0) {
            return;
        }
        rewarded = true;
        BattlePokemon challengerBattlePokemon = battle.getSide1().getActors()[0].getPokemonList().getFirst();
        BattlePokemon opponentBattlePokemon = battle.getSide2().getActors()[0].getPokemonList().getFirst();
        try {
            grant(challenger, new BattleExperienceSource(battle, List.of(opponentBattlePokemon)), experience / 2 + experience % 2);
            grant(opponent, new BattleExperienceSource(battle, List.of(challengerBattlePokemon)), experience / 2);
        } finally {
            restoreHealth();
        }
    }

    private static void grant(Pokemon pokemon, BattleExperienceSource source, int amount) {
        if (amount <= 0) {
            return;
        }
        var player = pokemon.getOwnerPlayer();
        if (player == null) {
            pokemon.addExperience(source, amount);
        } else {
            pokemon.addExperienceWithPlayer(player, source, amount);
        }
    }
}
