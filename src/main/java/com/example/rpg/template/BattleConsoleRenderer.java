package com.example.rpg.template;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;

import java.io.PrintStream;
import java.util.List;

public class BattleConsoleRenderer {
    private final PrintStream output;

    public BattleConsoleRenderer(PrintStream output) {
        this.output = output;
    }

    public void printStatus(List<Combatant> party, List<Combatant> enemies) {
        output.println("Party:");
        for (Combatant p : party) {
            output.println("  - " + p.getName() + ": HP " + p.getHp() + "/" + p.getMaxHp()
                    + ", MP " + p.getMp() + "/" + p.getMaxMp()
                    + ", ATK=" + p.getEffectiveStat(StatType.ATK) + " (+" + p.getBuffStacks(StatType.ATK) + ")"
                    + ", MAG=" + p.getEffectiveStat(StatType.MAG) + " (+" + p.getBuffStacks(StatType.MAG) + ")"
                    + ", Potions=" + p.getPotions()
                    + (p.isDefending() ? " [DEFENDING]" : "")
                    + (!p.isAlive() ? " [DOWN]" : ""));
        }
        output.println("Enemies:");
        for (Combatant e : enemies) {
            output.println("  - " + e.getName() + ": HP " + e.getHp() + "/" + e.getMaxHp()
                    + ", MP " + e.getMp() + "/" + e.getMaxMp()
                    + ", ATK=" + e.getEffectiveStat(StatType.ATK)
                    + ", MAG=" + e.getEffectiveStat(StatType.MAG)
                    + (!e.isAlive() ? " [DOWN]" : ""));
        }
    }
}
