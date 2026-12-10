package com.example.rpg.state;

public interface CombatState {
    /**
     * Computes actual incoming damage after applying state rules (rounded down).
     */
    int onIncomingDamage(int incomingDamage);

    boolean isDefending();
}