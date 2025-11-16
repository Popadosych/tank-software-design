package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.entity.Tank;

public class MovementService {

    private final CollisionChecker collisionChecker;

    public MovementService(CollisionChecker collisionChecker) {
        this.collisionChecker = collisionChecker;
    }

    public void move(Tank tank, Direction dir) {
        tank.setRotation(dir.rotation);
        tank.setCurrentDirection(dir);

        if (tank.isStationary()) {
            GridPoint2 nextPoint = getPredictedPoint(tank.getCoordinates(), dir);

            if (collisionChecker.isMoveAllowed(nextPoint)) {
                tank.setCoordinatesDestination(nextPoint);
                tank.setMovementProgress(0f);
            }
        }
    }

    private GridPoint2 getPredictedPoint(GridPoint2 point, Direction dir) {
        return new GridPoint2(point).add(dir.vector);
    }
}