package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class BuffSpellStrategy implements CombatActionStrategy {
    private final StatType targetStat;

    public BuffSpellStrategy(StatType targetStat) {
        this.targetStat = targetStat;
    }

    @Override
    public String execute(Combatant actor, Combatant target, int ignoredPower, BattleSubject events) {
        int stacks = target.incrementBuffStack(targetStat);
        return actor.getName() + " buffs " + target.getName() + "'s " + targetStat
                + " (stacks: " + stacks + "/" + Combatant.MAX_BUFF_STACKS
                + ", effective " + targetStat + ": " + target.getEffectiveStat(targetStat) + ")";
    }
}