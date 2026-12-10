package com.example.rpg.template;

import com.example.rpg.dice.DiceRoller;
import com.example.rpg.model.Combatant;
import com.example.rpg.observer.BattleEvent;
import com.example.rpg.observer.BattleSubject;

import java.util.ArrayList;
import java.util.List;

/**
 * Template Method pattern defining the skeleton of a turn-based battle.
 */
public abstract class BattleEngine {
    protected final List<Combatant> party;
    protected final List<Combatant> enemies;
    protected final DiceRoller diceRoller;
    protected final BattleSubject events = new BattleSubject();
    protected int roundNumber = 0;

    protected BattleEngine(List<Combatant> party, List<Combatant> enemies, DiceRoller diceRoller) {
        this.party = new ArrayList<>(party);
        this.enemies = new ArrayList<>(enemies);
        this.diceRoller = diceRoller;
    }

    public BattleSubject events() {
        return events;
    }

    public String runBattle() {
        onBattleStart();
        while (!isBattleOver()) {
            roundNumber++;
            executeRound(roundNumber);
            endOfRoundCleanup(roundNumber);
        }
        String outcome = determineOutcome();
        onBattleEnd(outcome);
        return outcome;
    }

    protected boolean isBattleOver() {
        boolean anyPartyAlive = party.stream().anyMatch(Combatant::isAlive);
        boolean anyEnemyAlive = enemies.stream().anyMatch(Combatant::isAlive);
        return !anyPartyAlive || !anyEnemyAlive;
    }

    protected String determineOutcome() {
        boolean anyPartyAlive = party.stream().anyMatch(Combatant::isAlive);
        return anyPartyAlive ? "VICTORY" : "DEFEAT";
    }

    protected void endOfRoundCleanup(int round) {
        for (Combatant c : allCombatants()) {
            c.resetRoundState();
        }
        events.publish(BattleEvent.of(round, "ROUND_END", "Round " + round + " ended; defending states reset."));
    }

    protected List<Combatant> allCombatants() {
        List<Combatant> all = new ArrayList<>(party.size() + enemies.size());
        all.addAll(party);
        all.addAll(enemies);
        return all;
    }

    protected abstract void onBattleStart();

    protected abstract void executeRound(int round);

    protected abstract void onBattleEnd(String outcome);
}