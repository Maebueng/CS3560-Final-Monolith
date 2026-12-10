package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class PhysicalAttackStrategy implements CombatActionStrategy {
    @Override
    public String execute(Combatant actor, Combatant target, int rawDamage, BattleSubject events) {
        int effectiveAtk = actor.getEffectiveStat(StatType.ATK);
        int computedDamage = Math.max(1, Math.floorDiv(rawDamage * effectiveAtk, 10));
        int dealt = target.receiveDamage(computedDamage);
        return actor.getName() + " physically attacks " + target.getName() + " for " + dealt + " damage";
    }
}