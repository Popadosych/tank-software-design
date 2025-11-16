package ru.mipt.bit.platformer.input;

import ru.mipt.bit.platformer.command.Command;
import ru.mipt.bit.platformer.command.FireCommand;
import ru.mipt.bit.platformer.command.MoveCommand;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.logic.GameLogic;
import ru.mipt.bit.platformer.service.MovementService;

import java.util.Collection;
import java.util.Random;

public class AIInputHandler implements InputHandler {

    private final Collection<Tank> aiTanks;
    private final MovementService movementService;
    private final GameLogic gameLogic;
    private final Random random;
    private final Direction[] allDirections = Direction.values();

    public AIInputHandler(Collection<Tank> aiTanks, MovementService movementService, GameLogic gameLogic) {
        this.aiTanks = aiTanks;
        this.movementService = movementService;
        this.gameLogic = gameLogic;
        this.random = new Random();
    }

    @Override
    public void handleInput() {
        for (Tank tank : aiTanks) {
            if (tank.isStationary()) {

                if (random.nextInt(10) < 5) {
                    Direction randomDirection = allDirections[random.nextInt(allDirections.length)];
                    Command moveCommand = new MoveCommand(tank, movementService, randomDirection);
                    moveCommand.execute();
                } else {
                    Direction randomDirection = allDirections[random.nextInt(allDirections.length)];
                    new MoveCommand(tank, movementService, randomDirection).execute();

                    Command fireCommand = new FireCommand(tank, gameLogic);
                    fireCommand.execute();
                }
            }
        }
    }
}