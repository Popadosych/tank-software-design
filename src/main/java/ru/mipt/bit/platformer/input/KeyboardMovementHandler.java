package ru.mipt.bit.platformer.input;

import com.badlogic.gdx.Gdx;
import ru.mipt.bit.platformer.command.Command;

import java.util.Map;

public class KeyboardMovementHandler implements InputHandler {
    private final Map<Integer, Command> keyToCommandMap;

    public KeyboardMovementHandler(Map<Integer, Command> keyToCommandMap) {
        this.keyToCommandMap = keyToCommandMap;
    }

    @Override
    public void handleInput() {
        for (Map.Entry<Integer, Command> entry : keyToCommandMap.entrySet()) {
            if (Gdx.input.isKeyPressed(entry.getKey())) {
                entry.getValue().execute();
            }
        }
    }
}
