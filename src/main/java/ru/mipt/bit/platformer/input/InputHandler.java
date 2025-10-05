package ru.mipt.bit.platformer.input;

import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;

public interface InputHandler {
    void handleInput(Tank tank, Tree tree);
}
