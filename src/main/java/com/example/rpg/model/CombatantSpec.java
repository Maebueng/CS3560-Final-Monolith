package com.example.rpg.model;

public record CombatantSpec (
    String name,
    boolean partyMember,
    int maxHP,
    int maxMP,
    int baseATK,
    int baseMAG,
    int potions,
    boolean boss
){
    public CombatantSpec {
        if (maxHP <= 0) {
            throw new IllegalArgumentException("maxHP must be positive");
        }

        if (maxMP <= 0) {
            throw new IllegalArgumentException("maxMP must be positive");
        }
    }
}
