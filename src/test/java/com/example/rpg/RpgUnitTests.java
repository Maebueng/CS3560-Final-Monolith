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
        Combatant slowTie = new Combatant("SlowTie", true, false, 30, 10, 10, 1);
        Combatant fastTie = new Combatant("FastTie", true, false, 30, 10, 10, 1);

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

}
