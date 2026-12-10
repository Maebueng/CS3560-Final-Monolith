package com.example.rpg.command;

import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleSubject;

public class UseItemCommand implements ActionCommand {
    private final Combatant actor;
    private final Combatant target;
    private final int flatHealAmount;

    public UseItemCommand(Combatant actor, Combatant target, int flatHealAmount) {
        this.actor = actor;
        this.target = target;
        this.flatHealAmount = flatHealAmount;
    }

    @Override
    public String execute(BattleSubject events) {
        if (!actor.isAlive()) {
            return actor.getName() + " is defeated and cannot use an item";
        }
        if (!actor.consumePotion()) {
            return actor.getName() + " has no potions left!";
        }
        int before = target.getHp();
        target.heal(flatHealAmount);
        int restored = target.getHp() - before;
        return actor.getName() + " uses a Potion on " + target.getName() + " for +" + restored + " HP ("
                + target.getHp() + "/" + target.getMaxHp() + ")";
    }
}