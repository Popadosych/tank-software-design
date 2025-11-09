package ru.mipt.bit.platformer.input;

import ru.mipt.bit.platformer.command.Command;
import ru.mipt.bit.platformer.command.MoveCommand;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.service.MovementService;

import java.util.Collection;
import java.util.Random;

public class AIInputHandler implements InputHandler {

    private final Collection<Tank> aiTanks;
    private final MovementService movementService;
    private final Random random;
    private final Direction[] allDirections = Direction.values();

    public AIInputHandler(Collection<Tank> aiTanks, MovementService movementService) {
        this.aiTanks = aiTanks;
        this.movementService = movementService;
        this.random = new Random();
    }

    @Override
    public void handleInput() {
        for (Tank tank : aiTanks) {
            if (tank.getMovementProgress() >= 1f) {
                Direction randomDirection = allDirections[random.nextInt(allDirections.length)];
                Command moveCommand = new MoveCommand(tank, movementService, randomDirection);
                moveCommand.execute();
            }
        }
    }
}