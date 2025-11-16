package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.entity.GameObject;
import ru.mipt.bit.platformer.logic.GameLogic;

public class GameCollisionChecker implements CollisionChecker {

    private final GameLogic gameLogic;

    public GameCollisionChecker(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
    }

    @Override
    public boolean isMoveAllowed(GridPoint2 targetCoordinates) {
        if (!gameLogic.isWithinBounds(targetCoordinates)) {
            return false;
        }

        GameObject objectAtTarget = gameLogic.findObjectAt(targetCoordinates);
        return objectAtTarget == null;
    }
}