package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class MagicalAttackStrategy implements CombatActionStrategy {
    @Override
    public String execute(Combatant actor, Combatant target, int rawDamage, BattleSubject events) {
        int effectiveMag = actor.getEffectiveStat(StatType.MAG);
        int computedDamage = Math.max(1, Math.floorDiv(rawDamage * effectiveMag, 10));
        int dealt = target.receiveDamage(computedDamage);
        return actor.getName() + " casts magic on " + target.getName() + " for " + dealt + " damage";
    }
}