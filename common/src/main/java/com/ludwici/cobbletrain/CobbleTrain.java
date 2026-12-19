package com.ludwici.cobbletrain;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import kotlin.Unit;

public final class CobbleTrain {
    private CobbleTrain() {
    }

    public static void initialize() {
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, event -> {
            TrainingSession session = TrainingBattleAccess.get(event.getBattle());
            if (session != null && event.getWinners().stream().anyMatch(actor -> actor.getUuid().equals(session.playerId()))) {
                session.awardExperience(event.getBattle());
            }
            return Unit.INSTANCE;
        });
    }
}
