package ru.mipt.bit.platformer.command;

import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.logic.GameLogic;

public class FireCommand implements Command {
    private final Tank tank;
    private final GameLogic gameLogic;

    public FireCommand(Tank tank, GameLogic gameLogic) {
        this.tank = tank;
        this.gameLogic = gameLogic;
    }

    @Override
    public void execute() {
        if (tank.isStationary()) {
            gameLogic.spawnBulletForTank(tank);
        }
    }
}