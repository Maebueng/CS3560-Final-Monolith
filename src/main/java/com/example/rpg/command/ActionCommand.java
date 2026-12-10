package com.example.rpg.command;

import com.example.rpg.observer.BattleSubject;

public interface ActionCommand {
    String execute(BattleSubject events);
}