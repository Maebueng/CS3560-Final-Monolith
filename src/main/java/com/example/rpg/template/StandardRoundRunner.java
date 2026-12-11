package com.example.rpg.template;

import com.example.rpg.command.ActionCommand;
import com.example.rpg.command.AttackOrSpellCommand;
import com.example.rpg.command.BossDebuffCommand;
import com.example.rpg.command.DefendCommand;
import com.example.rpg.dice.DiceRoller;
import com.example.rpg.initiative.InitiativeSorter;
import com.example.rpg.model.Combatant;
import com.example.rpg.model.StatType;
import com.example.rpg.observer.BattleEvent;
import com.example.rpg.strategy.MagicalAttackStrategy;
import com.example.rpg.strategy.PhysicalAttackStrategy;

import java.io.PrintStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StandardRoundRunner extends BattleEngine {
    private final PrintStream output;
    private final TerminalActionInput actionInput;
    private final InitiativeSorter initiativeSorter = new InitiativeSorter();

    public StandardRoundRunner(
            List<Combatant> party,
            List<Combatant> enemies,
            DiceRoller diceRoller,
            TerminalActionInput actionInput,
            PrintStream output
    ) {
        super(party, enemies, diceRoller);
        this.actionInput = actionInput;
        this.output = output;
        this.events.addObserver(this::logEventToTerminal);
    }

    private void logEventToTerminal(BattleEvent event) {
        output.println("[R" + event.round() + "][" + event.type() + "] " + event.message());
    }

    @Override
    protected void onBattleStart() {
        output.println("=== BATTLE START ===");
        printStatus();
    }

    @Override
    protected void executeRound(int round) {
        output.println("--- Round " + round + " ---");
        List<InitiativeSorter.InitiativeEntry> turnOrder = initiativeSorter.rollAndSort(allCombatants(), diceRoller);

        // Print sorted move order (highest roll first) before asking for player actions
        output.println("Move Order:");
        for (int i = 0; i < turnOrder.size(); i++) {
            InitiativeSorter.InitiativeEntry entry = turnOrder.get(i);
            output.println("  " + (i + 1) + ". " + entry.combatant().getName()
                    + " (init=" + entry.roll() + ", tie=" + entry.tieBreaker() + ")");
        }

        // Collect actions for each living party member upfront
        Map<Combatant, ActionCommand> plannedPartyActions = new HashMap<>();
        for (Combatant member : party) {
            if (member.isAlive()) {
                ActionCommand cmd = promptPartyAction(member);
                plannedPartyActions.put(member, cmd);
            }
        }

        // Execute turns in sorted initiative order
        for (InitiativeSorter.InitiativeEntry entry : turnOrder) {
            if (isBattleOver()) {
                break;
            }
            Combatant actor = entry.combatant();
            if (!actor.isAlive()) {
                continue;
            }

            ActionCommand cmd = actor.isPartyMember()
                    ? plannedPartyActions.get(actor)
                    : chooseEnemyAction(actor, round);

            if (cmd != null) {
                String summary = cmd.execute(events);
                events.publish(BattleEvent.of(round, "ACTION", summary));
            }
        }

        printStatus();
    }

    @Override
    protected void onBattleEnd(String outcome) {
        output.println("=== BATTLE END: " + outcome + " ===");
    }

    private void printStatus() {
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

    // Inline input parsing kept in v1 for later extraction
    private ActionCommand promptPartyAction(Combatant actor) {
        output.println("Choose action for " + actor.getName() + ": [1] Attack  [2] Magic  [3] Buff ATK  [4] Heal  [5] Item  [6] Defend");
        return actionInput.readAction(actor, party, enemies);
    }

    private ActionCommand chooseEnemyAction(Combatant enemy, int round) {
        Combatant target = firstLivingPartyMember();
        if (target == null) {
            return new DefendCommand(enemy);
        }
        // Boss periodically uses a debuff action that clears all buff stacks on target
        if (enemy.isBoss() && round % 2 == 0) {
            return new BossDebuffCommand(enemy, target);
        }
        if (round % 3 == 0) {
            return new AttackOrSpellCommand(enemy, target, 20, new MagicalAttackStrategy());
        }
        return new AttackOrSpellCommand(enemy, target, 20, new PhysicalAttackStrategy());
    }



    private Combatant firstLivingPartyMember() {
        return party.stream().filter(Combatant::isAlive).findFirst().orElse(null);
    }


}