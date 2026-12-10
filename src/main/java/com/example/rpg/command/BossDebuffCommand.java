package com.example.rpg.command;

import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleSubject;

public class BossDebuffCommand implements ActionCommand {
    private final Combatant boss;
    private final Combatant target;

    public BossDebuffCommand(Combatant boss, Combatant target) {
        this.boss = boss;
        this.target = target;
    }

    @Override
    public String execute(BattleSubject events) {
        if (!boss.isAlive()) {
            return boss.getName() + " is defeated and cannot debuff";
        }
        target.clearBuffs();
        return boss.getName() + " unleashes Debuff Roar on " + target.getName() + " — all buff stacks cleared!";
    }
}