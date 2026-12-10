package com.example.rpg.decorator;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;

public class BaseStatProvider implements StatProvider {
    private final Combatant combatant;
    private final StatType statType;

    public BaseStatProvider(Combatant combatant, StatType statType) {
        this.combatant = combatant;
        this.statType = statType;
    }

    @Override
    public int getValue() {
        return combatant.getBaseStat(statType);
    }
}