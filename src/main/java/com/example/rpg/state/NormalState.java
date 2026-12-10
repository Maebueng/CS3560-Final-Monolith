package com.example.rpg.state;

public class NormalState implements CombatState {
    @Override
    public int onIncomingDamage(int incomingDamage) {
        return Math.max(0, incomingDamage);
    }

    @Override
    public boolean isDefending() {
        return false;
    }
}