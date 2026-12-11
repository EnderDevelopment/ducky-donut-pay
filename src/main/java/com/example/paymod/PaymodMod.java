package com.example.paymod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PaymodMod implements ModInitializer {
    public static final String MOD_ID = "paymod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayStore.load();
        PayConfig.load();
        LOGGER.info("PayMod initialized (client-side //pay ready)");
    }
}
