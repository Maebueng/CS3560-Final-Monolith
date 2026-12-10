package com.example.rpg.observer;

import java.util.ArrayList;
import java.util.List;

public class BattleSubject {
    private final List<BattleObserver> observers = new ArrayList<>();

    public void addObserver(BattleObserver observer) {
        observers.add(observer);
    }

    public void publish(BattleEvent event) {
        for (BattleObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}