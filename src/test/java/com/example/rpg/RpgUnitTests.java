package com.example.rpg;

import com.example.rpg.command.AttackOrSpellCommand;
import com.example.rpg.command.BossDebuffCommand;
import com.example.rpg.command.DefendCommand;
import com.example.rpg.config.EncounterLoader;
import com.example.rpg.dice.FixedDiceRoller;
import com.example.rpg.factory.EasyEncounterFactory;
import com.example.rpg.factory.HardEncounterFactory;
import com.example.rpg.factory.MediumEncounterFactory;
import com.example.rpg.initiative.InitiativeSorter;
import com.example.rpg.model.Combatant;
import com.example.rpg.model.EncounterPreset;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleSubject;
import com.example.rpg.strategy.BuffSpellStrategy;
import com.example.rpg.strategy.HealSpellStrategy;
import com.example.rpg.strategy.MagicalAttackStrategy;
import com.example.rpg.strategy.PhysicalAttackStrategy;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RpgUnitTests {

    @Test
    void loadsPresetsFromEncountersJson() {
        EncounterLoader loader = new EncounterLoader();
        EncounterPreset easy = loader.loadDifficulty("EASY");
        EncounterPreset medium = loader.loadDifficulty("MEDIUM");
        EncounterPreset hard = loader.loadDifficulty("HARD");

        assertEquals(4, easy.party().size());
        assertEquals("Slime", easy.enemies().getFirst().name());

        assertEquals(2, medium.party().size());
        assertEquals("Orc", medium.enemies().getFirst().name());

        assertEquals(1, hard.party().size());
        assertEquals("Dragon", hard.enemies().getFirst().name());
        assertTrue(hard.enemies().getFirst().boss());
    }

    @Test
    void initiativeTieBreakerOrdersHigherTieBreakerFIrst() {
        Combatant slowTie = new Combatant("SlowTie", true, false, 30, 10, 10, 10, 1);
        Combatant fastTie = new Combatant("FastTie", true, false, 30, 10, 10, 10, 1);

        // Both rolls 15; SlowTie gets 12, FastTie gets 88 on second roll
        FixedDiceRoller roller = new FixedDiceRoller(
                List.of(15, 15),
                List.of(12, 88)
        );

        InitiativeSorter sorter = new InitiativeSorter();
        List<InitiativeSorter.InitiativeEntry> sorted = sorter.rollAndSort(List.of(slowTie, fastTie), roller);

        assertEquals(2, sorted.size());
        assertEquals("FastTie", sorted.get(0).combatant().getName());
        assertEquals("SlowTie", sorted.get(1).combatant().getName());
    }

    @Test
    void buffStacksCapAtSixAndPersistAcrossRounds() {
        Combatant mage = new Combatant("Mage", true, false, 40, 50, 5, 10, 1);
        BattleSubject events = new BattleSubject();
        AttackOrSpellCommand buffCmd = new AttackOrSpellCommand(
                mage, mage, 0, new BuffSpellStrategy(StatType.MAG)
        );

        // loops 8 times, but should only buff 6 times as 6 is the cap
        for (int i = 0; i < 8; i++) {
            buffCmd.execute(events);
        }

        assertEquals(6, mage.getBuffStacks(StatType.MAG)); // max buff 6
        assertEquals(16, mage.getEffectiveStat(StatType.MAG)); // base 10 + max buff 6
    }

    @Test
    void bossDebuffClearsAllBuffStacks() {
        Combatant hero = new Combatant("Hero", true, false, 60, 50, 10, 10, 1);
        Combatant boss = new Combatant("Dragon", false, true, 120, 50, 20, 15, 0);
        BattleSubject events = new BattleSubject();

        hero.incrementBuffStack(StatType.ATK);
        hero.incrementBuffStack(StatType.ATK);
        hero.incrementBuffStack(StatType.MAG);
        assertEquals(2, hero.getBuffStacks(StatType.ATK));
        assertEquals(1, hero.getBuffStacks(StatType.MAG));

        BossDebuffCommand debuff = new BossDebuffCommand(boss, hero);
        debuff.execute(events);

        assertEquals(0, hero.getBuffStacks(StatType.ATK));
        assertEquals(0, hero.getBuffStacks(StatType.MAG));
        assertEquals(10, hero.getEffectiveStat(StatType.ATK));
    }

    @Test
    void defendReducesIncomingDamageByTwoThirdsRoundedDown() {
        Combatant defender = new Combatant("Knight", true, false, 100, 50, 10, 10, 1);
        BattleSubject events = new BattleSubject();

        new DefendCommand(defender).execute(events);
        assertTrue(defender.isDefending());

        // Incoming 10 -> 1/3 rounded down = 3 damage taken (7 reduced)
        int taken = defender.receiveDamage(10);
        assertEquals(3, taken);
        assertEquals(97, defender.getHp());

        defender.resetRoundState();
        assertFalse(defender.isDefending());
    }

    @Test
    void strategyMathPhysicalMagicAndHeal() {
        Combatant attacker = new Combatant("Attacker", true, false, 50, 50, 15, 20, 1);
        Combatant target = new Combatant("Target", false, false, 100, 50, 10, 10, 0);
        target.heal(-5); // no-op guard check
        BattleSubject events = new BattleSubject();

        // Physical: floorDiv(20 * 15, 10) = floorDiv(300, 10) = 30
        new AttackOrSpellCommand(attacker, target, 20, new PhysicalAttackStrategy()).execute(events);
        assertEquals(70, target.getHp());

        // Magic: floorDiv(15 * 20, 10) = floorDiv(300, 10) = 30
        new AttackOrSpellCommand(attacker, target, 15, new MagicalAttackStrategy()).execute(events);
        assertEquals(40, target.getHp());

        // Heal: floorDiv(10 * 20, 10) = 20 HP restored up to 100
        new AttackOrSpellCommand(attacker, target, 10, new HealSpellStrategy()).execute(events);
        assertEquals(60, target.getHp());
    }

    @Test
    void factoriesBuildExpectedParties() {
        EncounterLoader loader = new EncounterLoader();
        assertEquals(4, new EasyEncounterFactory(loader).createParty().size());
        assertEquals(2, new MediumEncounterFactory(loader).createParty().size());
        assertEquals(1, new HardEncounterFactory(loader).createParty().size());
    }

    @Test
    void spellDeductsFlatMpCost() {
        Combatant mage = new Combatant("Mage", true, false, 40, 20, 5, 10, 1);
        Combatant slime = new Combatant("Slime", false, false, 50, 0, 8, 5, 0);
        BattleSubject events = new BattleSubject();

        new AttackOrSpellCommand(mage, slime, 20, new MagicalAttackStrategy(5)).execute(events);

        assertEquals(15, mage.getMp());
        assertEquals(30, slime.getHp()); // floorDiv(20 * 5, 10) = 10
    }

    @Test
    void insufficientMpPreventsSpellEffectAndLeavesMpUnchanged() {
        Combatant cleric = new Combatant("Cleric", true, false, 40, 3, 5, 15, 2);
        Combatant injured = new Combatant("Knight", true, false, 50, 0, 10, 5, 1);
        injured.receiveDamage(20); // HP -> 30
        BattleSubject events = new BattleSubject();

        String result = new AttackOrSpellCommand(cleric, injured, 25, new HealSpellStrategy(6)).execute(events);

        assertTrue(result.contains("doesn't have enough MP"));
        assertEquals(3, cleric.getMp());
        assertEquals(30, injured.getHp()); // no healing applied when out of MP
    }
}
