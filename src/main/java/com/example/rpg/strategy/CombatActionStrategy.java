package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleSubject;

public interface CombatActionStrategy {
    String execute(Combatant actor, Combatant target, int power, BattleSubject events);
}