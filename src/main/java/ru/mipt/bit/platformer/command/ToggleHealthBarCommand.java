package ru.mipt.bit.platformer.command;

import ru.mipt.bit.platformer.state.GameState;

public class ToggleHealthBarCommand implements Command {
    private final GameState gameState;

    public ToggleHealthBarCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public void execute() {
        gameState.toggleHealthBars();
    }
}