package com.example.paymod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Holds every player payment record and persists it to config/paymod/payments.json. */
public final class PayStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = PayPaths.configDir().resolve("payments.json");

    /** playerName -> record. */
    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();

    public static final class Entry {
        public double total;
        public int payments;
        public String lastPaid;
    }

    private PayStore() {
    }

    public static synchronized void record(String player, double amount, String currency) {
        Entry e = ENTRIES.computeIfAbsent(player, k -> new Entry());
        e.total += amount;
        e.payments++;
        e.lastPaid = currency + " " + amount;
        save();
    }

    public static synchronized Map<String, Entry> all() {
        return new LinkedHashMap<>(ENTRIES);
    }

    public static synchronized int size() {
        return ENTRIES.size();
    }

    public static synchronized void clear() {
        ENTRIES.clear();
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(ENTRIES));
        } catch (IOException e) {
            PaymodMod.LOGGER.warn("Could not save payments.json", e);
        }
    }

    public static synchronized void load() {
        ENTRIES.clear();
        try {
            if (Files.exists(FILE)) {
                Map<String, Entry> raw = GSON.fromJson(Files.readString(FILE),
                        new com.google.gson.reflect.TypeToken<Map<String, Entry>>() {}.getType());
                if (raw != null) {
                    ENTRIES.putAll(raw);
                }
            }
        } catch (IOException | RuntimeException e) {
            PaymodMod.LOGGER.warn("Could not read payments.json, starting empty", e);
        }
    }
}
