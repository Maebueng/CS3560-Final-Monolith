package com.example.rpg.dice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class FixedDiceRoller implements DiceRoller {
    private final Deque<Integer> initiativeRolls;
    private final Deque<Integer> tieBreakerRolls;

    public FixedDiceRoller(List<Integer> initiativeRolls, List<Integer> tieBreakerRolls) {
        this.initiativeRolls = new ArrayDeque<>(initiativeRolls);
        this.tieBreakerRolls = new ArrayDeque<>(tieBreakerRolls);
    }

    @Override
    public int rollInitiative(String combatantName) {
        return initiativeRolls.isEmpty() ? 10 : initiativeRolls.removeFirst();
    }

    @Override
    public int pickTieBreaker(String combatantName) {
        return tieBreakerRolls.isEmpty() ? 50 : tieBreakerRolls.removeFirst();
    }
}