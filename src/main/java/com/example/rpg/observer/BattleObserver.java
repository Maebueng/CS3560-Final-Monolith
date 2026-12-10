package com.example.rpg.observer;

@FunctionalInterface
public interface BattleObserver {
    void onEvent(BattleEvent event);
}