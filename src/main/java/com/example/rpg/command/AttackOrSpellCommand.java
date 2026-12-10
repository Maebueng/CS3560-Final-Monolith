package com.example.rpg.command;

import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleSubject;
import com.example.rpg.strategy.CombatActionStrategy;

public class AttackOrSpellCommand implements ActionCommand {
    private final Combatant actor;
    private final Combatant target;
    private final int power;
    private final CombatActionStrategy strategy;

    public AttackOrSpellCommand(Combatant actor, Combatant target, int power, CombatActionStrategy strategy) {
        this.actor = actor;
        this.target = target;
        this.power = power;
        this.strategy = strategy;
    }

    @Override
    public String execute(BattleSubject events) {
        if (!actor.isAlive()) {
            return actor.getName() + " is defeated and cannot act";
        }
        return strategy.execute(actor, target, power, events);
    }
}