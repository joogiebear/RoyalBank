package com.mystipixel.royalmayors.api;

import java.util.UUID;

// Test stand-in for the RoyalMayors API class, same name and signatures.
public final class RoyalModifiers {

    public static volatile double value = 1.0;
    public static volatile String lastKey;

    private RoyalModifiers() {
    }

    public static double multiplier(UUID player, String key) {
        lastKey = key;
        return value;
    }

    public static double serverMultiplier(String key) {
        lastKey = key;
        return value;
    }

    public static int version() {
        return 1;
    }
}
