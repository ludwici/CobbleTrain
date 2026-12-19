package com.ludwici.cobbletrain;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.SuccessfulBattleStart;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

public final class TrainingBattles {
    private TrainingBattles() {
    }

    public static void start(ServerPlayer player, PokemonEntity target, UUID selectedId) {
        if (!player.getUUID().equals(target.getOwnerUUID()) || player.isSpectator() || !player.isAlive()) {
            return;
        }
        if (BattleRegistry.INSTANCE.getBattleByParticipatingPlayer(player) != null || target.getBattleId() != null || target.isBusy()) {
            return;
        }
        double range = Cobblemon.config.getBattleWildMaxDistance();
        if (!target.isAlive() || player.distanceToSqr(target) > range * range || !player.hasLineOfSight(target)) {
            return;
        }

        Pokemon selected = null;
        Pokemon opponent = null;
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {
            if (pokemon.getUuid().equals(selectedId)) {
                selected = pokemon;
            }
            if (pokemon.getUuid().equals(target.getPokemon().getUuid())) {
                opponent = pokemon;
            }
        }

        if (selected == null || opponent == null || selected == opponent || opponent.getEntity() != target || selected.getCurrentHealth() <= 0 || opponent.getCurrentHealth() <= 0) {
            player.sendSystemMessage(Component.translatable("cobbletrain.battle.invalid_party"));
            return;
        }
        PokemonEntity selectedEntity = selected.getEntity();
        if (selectedEntity != null && (selectedEntity.getBattleId() != null || selectedEntity.isBusy())) {
            return;
        }

        TrainingSession session = new TrainingSession(player.getUUID(), selected, opponent);
        BattlePokemon selectedBattlePokemon = BattlePokemon.Companion.playerOwned(selected);
        BattlePokemon opponentBattlePokemon = BattlePokemon.Companion.playerOwned(opponent);
        PlayerBattleActor playerActor = new PlayerBattleActor(player.getUUID(), List.of(selectedBattlePokemon));
        PokemonBattleActor opponentActor = NativeActors.wild(opponentBattlePokemon);
        var result = BattleRegistry.INSTANCE.startBattle(BattleFormat.Companion.getGEN_9_SINGLES(), new BattleSide(playerActor), new BattleSide(opponentActor), false);
        if (result instanceof SuccessfulBattleStart success) {
            var battle = success.getBattle();
            ((TrainingBattleAccess) battle).cobbletrain$setSession(session);
            target.setBattleId(battle.getBattleId());
            battle.getOnEndHandlers().add(ended -> {
                session.restoreHealth();
                if (ended.getBattleId().equals(target.getBattleId())) {
                    target.setBattleId(null);
                }
                return kotlin.Unit.INSTANCE;
            });
        }
    }
}
