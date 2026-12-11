package com.example.paymod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Config: customizable currency letters + default amount, persisted to config/paymod/config.json. */
public final class PayConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = PayPaths.configDir().resolve("config.json");

    /** The letters shown after every amount ("$" by default). */
    public static String currency = "$";
    /** Amount used when //pay is called without an explicit amount. */
    public static double defaultAmount = 1.0;

    private PayConfig() {
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Json raw = GSON.fromJson(Files.readString(FILE), Json.class);
                if (raw != null) {
                    if (raw.currency != null && !raw.currency.isBlank()) {
                        currency = raw.currency;
                    }
                    if (raw.defaultAmount > 0) {
                        defaultAmount = raw.defaultAmount;
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            PaymodMod.LOGGER.warn("Could not read paymod config, using defaults", e);
        }
    }

    public static void save() {
        Json json = new Json();
        json.currency = currency;
        json.defaultAmount = defaultAmount;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException e) {
            PaymodMod.LOGGER.warn("Could not save paymod config", e);
        }
    }

    private static final class Json {
        public String currency;
        public double defaultAmount;
    }
}
