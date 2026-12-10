package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class HealSpellStrategy implements CombatActionStrategy {
    @Override
    public String execute(Combatant actor, Combatant target, int rawHealing, BattleSubject events) {
        int effectiveMag = actor.getEffectiveStat(StatType.MAG);
        int amount = Math.max(1, Math.floorDiv(rawHealing * effectiveMag, 10));
        int before = target.getHp();
        target.heal(amount);
        int restored = target.getHp() - before;
        return actor.getName() + " heals " + target.getName() + " for " + restored + " HP ("
                + target.getHp() + "/" + target.getMaxHp() + ")";
    }
}