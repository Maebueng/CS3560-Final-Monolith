package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class BuffSpellStrategy implements CombatActionStrategy {
    public static final int DEFAULT_MP_COST = 4;

    private final StatType targetStat;
    private final int mpCost;

    public BuffSpellStrategy(StatType targetStat) {
        this(targetStat, DEFAULT_MP_COST);
    }

    public BuffSpellStrategy(StatType targetStat, int mpCost) {
        this.targetStat = targetStat;
        this.mpCost = Math.max(0, mpCost);
    }

    @Override
    public String execute(Combatant actor, Combatant target, int ignoredPower, BattleSubject events) {
        if (!actor.spendMp(mpCost)) {
            return actor.getName() + " tries to buff " + target.getName() + "'s " + targetStat
                    + " but doesn't have enough MP (" + actor.getMp() + "/" + actor.getMaxMp() + ")";
        }

        int stacks = target.incrementBuffStack(targetStat);
        return actor.getName() + " buffs " + target.getName() + "'s " + targetStat
                + " (stacks: " + stacks + "/" + Combatant.MAX_BUFF_STACKS
                + ", effective " + targetStat + ": " + target.getEffectiveStat(targetStat)
                + ", MP left: " + actor.getMp() + "/" + actor.getMaxMp() + ")";
    }
}