package ru.mipt.bit.platformer.command;

import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.service.MovementService;

public class MoveCommand implements Command {
    private final Tank tank;
    private final MovementService movementService;
    private final Direction direction;

    public MoveCommand(Tank tank, MovementService movementService, Direction direction) {
        this.tank = tank;
        this.movementService = movementService;
        this.direction = direction;
    }

    @Override
    public void execute() {
        movementService.move(tank, direction);
    }
}
