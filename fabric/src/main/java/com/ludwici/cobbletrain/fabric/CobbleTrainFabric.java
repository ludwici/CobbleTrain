package com.ludwici.cobbletrain.fabric;

import com.ludwici.cobbletrain.CobbleTrain;
import net.fabricmc.api.ModInitializer;

public final class CobbleTrainFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CobbleTrain.initialize();
    }
}
