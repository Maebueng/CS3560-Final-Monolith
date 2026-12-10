package com.example.rpg.observer;

import java.time.Instant;

public record BattleEvent(int round, String type, String message, Instant timestamp) {
    public static BattleEvent of(int round, String type, String message) {
        return new BattleEvent(round, type, message, Instant.now());
    }
}