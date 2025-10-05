package ru.mipt.bit.platformer.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.service.MovementService;

public class KeyboardMovementHandler implements InputHandler {
    private final MovementService movementService;

    public KeyboardMovementHandler(MovementService movementService) {
        this.movementService = movementService;
    }

    @Override
    public void handleInput(Tank tank, Tree tree) {
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            movementService.move(tank, tree, Direction.UP);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            movementService.move(tank, tree, Direction.RIGHT);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            movementService.move(tank, tree, Direction.LEFT);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            movementService.move(tank, tree, Direction.DOWN);
        }
    }
}
