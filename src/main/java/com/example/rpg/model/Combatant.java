package com.example.rpg.model;

import com.example.rpg.decorator.BaseStatProvider;
import com.example.rpg.decorator.BuffStackDecorator;
import com.example.rpg.decorator.StatProvider;
import com.example.rpg.state.CombatState;
import com.example.rpg.state.DefendingState;
import com.example.rpg.state.NormalState;

import java.util.EnumMap;
import java.util.Map;

public class Combatant {
    public static final int MAX_BUFF_STACKS = 6;

    private final String name;
    private final boolean partyMember;
    private final boolean boss;
    private final int maxHp;
    private final int maxMp;
    private int hp;
    private int mp;
    private int currentMp;
    private final Map<StatType, Integer> baseStats = new EnumMap<>(StatType.class);
    private final Map<StatType, Integer> buffStacks = new EnumMap<>(StatType.class);
    private int potions;
    private CombatState combatState = new NormalState();

    public Combatant(String name, boolean partyMember, boolean boss, int maxHp, int maxMp, int baseAtk, int baseMag, int potions) {
        this.name = name;
        this.partyMember = partyMember;
        this.boss = boss;
        this.maxHp = maxHp;
        this.maxMp = maxMp;
        this.hp = maxHp;
        this.mp = maxMp;
        this.baseStats.put(StatType.ATK, baseAtk);
        this.baseStats.put(StatType.MAG, baseMag);
        this.buffStacks.put(StatType.ATK, 0);
        this.buffStacks.put(StatType.MAG, 0);
        this.potions = potions;
    }

    public String getName() {
        return name;
    }

    public boolean isPartyMember() {
        return partyMember;
    }

    public boolean isBoss() {
        return boss;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxMp() {return maxMp; }

    public int getMp() {return mp; }

    public boolean isAlive() {
        return hp > 0;
    }

    public int getBaseStat(StatType stat) {
        return baseStats.getOrDefault(stat, 0);
    }

    public int getBuffStacks(StatType stat) {
        return buffStacks.getOrDefault(stat, 0);
    }

    /**
     * Increments buff stacks by 1 (up to MAX_BUFF_STACKS = 6) and returns the new stack count.
     */
    public int incrementBuffStack(StatType stat) {
        int current = getBuffStacks(stat);
        int updated = Math.min(MAX_BUFF_STACKS, current + 1);
        buffStacks.put(stat, updated);
        return updated;
    }

    /**
     * Clears all buff stacks on all stats when hit by a boss debuff action.
     */
    public void clearBuffs() {
        buffStacks.put(StatType.ATK, 0);
        buffStacks.put(StatType.MAG, 0);
    }

    public int getEffectiveStat(StatType stat) {
        StatProvider provider = new BaseStatProvider(this, stat);
        provider = new BuffStackDecorator(provider, this, stat);
        return provider.getValue();
    }

    public int getPotions() {
        return potions;
    }

    public boolean consumePotion() {
        if (potions <= 0) {
            return false;
        }
        potions--;
        return true;
    }

    public boolean hasMp(int cost) {
        return mp >= cost;
    }

    public boolean spendMp(int cost) {
        if (cost <= 0) {
            return true;
        }
        if (mp < cost) {
            return false;
        }
        mp -= cost;
        return true;
    }

    public void heal(int hpAmount) {
        if (hpAmount <= 0 || !isAlive()) {
            return;
        }
        hp = Math.min(maxHp, hp + hpAmount);
    }

    /**
     * Applies incoming damage through the current CombatState (NormalState or DefendingState).
     * Returns actual HP lost.
     */
    public int receiveDamage(int rawIncomingDamage) {
        if (rawIncomingDamage <= 0 || !isAlive()) {
            return 0;
        }
        int finalDamage = combatState.onIncomingDamage(rawIncomingDamage);
        int previousHp = hp;
        hp = Math.max(0, hp - finalDamage);
        return previousHp - hp;
    }



    public void startDefending() {
        this.combatState = new DefendingState();
    }

    public void resetRoundState() {
        this.combatState = new NormalState();
    }

    public boolean isDefending() {
        return combatState.isDefending();
    }
}