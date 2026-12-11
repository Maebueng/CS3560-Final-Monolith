package com.example.rpg;

import com.example.rpg.config.EncounterLoader;
import com.example.rpg.dice.RandomDiceRoller;
import com.example.rpg.factory.EasyEncounterFactory;
import com.example.rpg.factory.EncounterFactory;
import com.example.rpg.factory.HardEncounterFactory;
import com.example.rpg.factory.MediumEncounterFactory;
import com.example.rpg.observer.ConsoleBattleLogger;
import com.example.rpg.template.BattleConsoleRenderer;
import com.example.rpg.template.StandardRoundRunner;
import com.example.rpg.template.TerminalActionInput;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

public class Main {
    public static void main(String[] args) throws IOException {
        runWithIo(new BufferedReader(new InputStreamReader(System.in)), System.out);
    }

    public static String runWithIo(BufferedReader reader, PrintStream out) throws IOException {
        out.println("Select difficulty: [1] Easy (Party of 4 vs. Slime)  [2] Medium (Party of 2 vs. Orc)  [3] Hard (Party of 1 vs. Dragon)");
        String choice = reader.readLine();
        EncounterFactory factory = selectFactory(choice);

        StandardRoundRunner runner = new StandardRoundRunner(
                factory.createParty(),
                factory.createEnemies(),
                new RandomDiceRoller(),
                new TerminalActionInput(reader),
                new BattleConsoleRenderer(out),
                out
        );
        runner.events().addObserver(new ConsoleBattleLogger(out));
        return runner.runBattle();
    }

    static EncounterFactory selectFactory(String rawChoice) {
        EncounterLoader loader = new EncounterLoader();
        String normalized = rawChoice == null ? "1" : rawChoice.trim().toUpperCase();
        return switch (normalized) {
            case "2", "MEDIUM", "M" -> new MediumEncounterFactory(loader);
            case "3", "HARD", "H" -> new HardEncounterFactory(loader);
            default -> new EasyEncounterFactory(loader);
        };
    }
}
