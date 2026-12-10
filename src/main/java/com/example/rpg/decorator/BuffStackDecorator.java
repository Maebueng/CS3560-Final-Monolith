package com.example.rpg.decorator;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;

public class BuffStackDecorator implements StatProvider {
    private final StatProvider wrapped;
    private final Combatant combatant;
    private final StatType statType;

    public BuffStackDecorator(StatProvider wrapped, Combatant combatant, StatType statType) {
        this.wrapped = wrapped;
        this.combatant = combatant;
        this.statType = statType;
    }

    @Override
    public int getValue() {
        // Buff stack count n (capped at 6) adds +n to the target stat
        int stacks = Math.min(Combatant.MAX_BUFF_STACKS, combatant.getBuffStacks(statType));
        return wrapped.getValue() + stacks;
    }
}