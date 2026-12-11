package com.example.rpg.template;

import com.example.rpg.command.ActionCommand;
import com.example.rpg.command.AttackOrSpellCommand;
import com.example.rpg.command.DefendCommand;
import com.example.rpg.command.UseItemCommand;
import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.strategy.BuffSpellStrategy;
import com.example.rpg.strategy.HealSpellStrategy;
import com.example.rpg.strategy.MagicalAttackStrategy;
import com.example.rpg.strategy.PhysicalAttackStrategy;


import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

public class TerminalActionInput {
    private final BufferedReader input;

    public TerminalActionInput(BufferedReader input) {
        this.input = input;
    }

    // Inline input parsing kept in v1 for later extraction
    ActionCommand readAction(Combatant actor, List<Combatant> party, List<Combatant> enemies) {
        String line = readLineSafe();
        String choice = line == null ? "1" : line.trim();

        return switch (choice) {
            case "2", "magic" -> new AttackOrSpellCommand(
                    actor, firstLivingEnemy(enemies), 25, new MagicalAttackStrategy());
            case "3", "buff" -> new AttackOrSpellCommand(
                    actor, actor, 0, new BuffSpellStrategy(StatType.ATK));
            case "4", "heal" -> new AttackOrSpellCommand(
                    actor, lowestHpPartyMember(party), 25, new HealSpellStrategy());
            case "5", "item" -> new UseItemCommand(
                    actor, lowestHpPartyMember(party), 20);
            case "6", "defend" -> new DefendCommand(actor);
            default -> new AttackOrSpellCommand(
                    actor, firstLivingEnemy(enemies), 25, new PhysicalAttackStrategy());
        };
    }

    private Combatant firstLivingEnemy(List<Combatant> enemies) {
        return enemies.stream().filter(Combatant::isAlive).findFirst().orElse(enemies.getFirst());
    }

    private Combatant lowestHpPartyMember(List<Combatant> party) {
        return party.stream()
                .filter(Combatant::isAlive)
                .min((a, b) -> Integer.compare(a.getHp(), b.getHp()))
                .orElse(party.getFirst());
    }

    private String readLineSafe() {
        try {
            return input.readLine();
        } catch (IOException e) {
            throw new IllegalStateException("Error reading terminal input", e);
        }
    }
}
