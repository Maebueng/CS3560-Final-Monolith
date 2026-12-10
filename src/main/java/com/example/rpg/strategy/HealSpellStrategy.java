package com.example.rpg.strategy;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;

public class HealSpellStrategy implements CombatActionStrategy {
    private final int mpCost;

    public HealSpellStrategy() {
        this(5);
    }

    public HealSpellStrategy(int mpCost) {
        this.mpCost = Math.max(0, mpCost);
    }

    @Override
    public String execute(Combatant actor, Combatant target, int rawHealing, BattleSubject events) {
        if (!actor.spendMp(mpCost)) {
            return actor.getName() + " tries to heal " + target.getName()
                    + " but doesn't have enough MP (" + actor.getMp() + "/" + actor.getMaxMp() + ")";
        } else {
            int effectiveMag = actor.getEffectiveStat(StatType.MAG);
            int amount = Math.max(1, Math.floorDiv(rawHealing * effectiveMag, 10));
            int before = target.getHp();
            target.heal(amount);
            int restored = target.getHp() - before;
            return actor.getName() + " heals " + target.getName() + " for " + restored + " HP ("
                    + target.getHp() + "/" + target.getMaxHp() + ")";
        }
    }
}