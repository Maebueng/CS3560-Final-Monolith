package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class MagicalAttackStrategy implements CombatActionStrategy {
    private final int mpCost;

    public MagicalAttackStrategy() {
        this(5);
    }

    public MagicalAttackStrategy(int mpCost) {
        this.mpCost = Math.max(0, mpCost);
    }

    @Override
    public String execute(Combatant actor, Combatant target, int rawDamage, BattleSubject events) {
        if (!actor.spendMp(mpCost)) {
            return actor.getName() + " tries to cast magic on " + target.getName()
                    + " but doesn't have enough MP (" + actor.getMp() + "/" + actor.getMaxMp() + ")";
        }

        int effectiveMag = actor.getEffectiveStat(StatType.MAG);
        int computedDamage = Math.max(1, Math.floorDiv(rawDamage * effectiveMag, 10));
        int dealt = target.receiveDamage(computedDamage);
        return actor.getName() + " casts magic on " + target.getName() + " for " + dealt + " damage";
    }
}