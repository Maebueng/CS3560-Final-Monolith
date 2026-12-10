package com.example.rpg.state;

public class DefendingState implements CombatState {
    @Override
    public int onIncomingDamage(int incomingDamage) {
        if (incomingDamage <= 0) {
            return 0;
        }
        // Incoming damage reduced by 2/3 -> combatant takes 1/3 rounded down
        return Math.floorDiv(incomingDamage, 3);
    }

    @Override
    public boolean isDefending() {
        return true;
    }
}