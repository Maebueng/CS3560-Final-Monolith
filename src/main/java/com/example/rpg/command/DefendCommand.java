package com.example.rpg.command;

import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleSubject;

public class DefendCommand implements ActionCommand {
    private final Combatant actor;

    public DefendCommand(Combatant actor) {
        this.actor = actor;
    }

    @Override
    public String execute(BattleSubject events) {
        if (!actor.isAlive()) {
            return actor.getName() + " is defeated and cannot defend";
        }
        actor.startDefending();
        return actor.getName() + " takes a defensive stance (incoming damage reduced by 2/3 this round)";
    }
}