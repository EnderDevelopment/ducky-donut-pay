package com.example.paymod;

import java.nio.file.Path;

/** Resolves the config/paymod directory. Works on the client (Fabric Loader game dir). */
public final class PayPaths {
    private static Path configDir;

    private PayPaths() {
    }

    public static Path configDir() {
        if (configDir == null) {
            configDir = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("paymod");
        }
        return configDir;
    }
}
