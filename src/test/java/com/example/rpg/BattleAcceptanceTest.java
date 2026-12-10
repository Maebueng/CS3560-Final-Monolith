package com.example.rpg;

import com.example.rpg.config.EncounterLoader;
import com.example.rpg.dice.FixedDiceRoller;
import com.example.rpg.factory.EasyEncounterFactory;
import com.example.rpg.factory.EncounterFactory;
import com.example.rpg.template.StandardRoundRunner;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BattleAcceptanceTest {

    @Test
    void fullTerminalBattleEasyVictoryEndToEnd() throws IOException {
        // Choose Easy ("1"), then repeatedly attack ("1") for each living party member until Slime falls
        String scriptedInput = String.join("\n",
                "1",
                "1", "1", "1", "1",
                "1", "1", "1", "1",
                "1", "1", "1", "1",
                "1", "1", "1", "1"
        ) + "\n";

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream teeOut = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                baos.write(b);
                System.out.write(b);
            }

            @Override
            public void write(byte[] b, int off, int len) {
                baos.write(b, off, len);
                System.out.write(b, off, len);
            }
        }, true);

        BufferedReader reader = new BufferedReader(new StringReader(scriptedInput));

        String outcome = Main.runWithIo(reader, teeOut);
        teeOut.flush();
        String transcript = baos.toString();

        assertEquals("VICTORY", outcome);
        assertTrue(transcript.contains("Move Order:"));
        assertTrue(transcript.contains("=== BATTLE END: VICTORY ==="));
    }
}