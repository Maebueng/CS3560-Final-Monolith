package com.example.rpg.dice;

import java.util.concurrent.ThreadLocalRandom;

public class RandomDiceRoller implements DiceRoller {
    @Override
    public int rollInitiative(String combatantName) {
        return ThreadLocalRandom.current().nextInt(1, 21);
    }

    @Override
    public int pickTieBreaker(String combatantName) {
        return ThreadLocalRandom.current().nextInt(1, 101);
    }
}