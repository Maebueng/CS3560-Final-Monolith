package com.example.rpg.observer;

import java.io.PrintStream;

public class ConsoleBattleLogger implements BattleObserver {
    private final PrintStream output;

    public ConsoleBattleLogger(PrintStream output) {
        this.output = output;
    }

    @Override
    public void onEvent(BattleEvent event) {
        output.println("[R" + event.round() + "][" + event.type() + "] " + event.message());
    }
}
