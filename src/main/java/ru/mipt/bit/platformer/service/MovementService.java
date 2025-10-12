package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.entity.Tank;

import static com.badlogic.gdx.math.MathUtils.isEqual;

public class MovementService {

    private final CollisionChecker collisionChecker;

    public MovementService(CollisionChecker collisionChecker) {
        this.collisionChecker = collisionChecker;
    }

    public void move(Tank tank, Direction dir) {
        if (isEqual(tank.getMovementProgress(), 1f)) {
            GridPoint2 nextPoint = getPredictedPoint(tank.getCoordinates(), dir);

            if (collisionChecker.isMoveAllowed(nextPoint)) {
                tank.setCoordinatesDestination(nextPoint);
                tank.setMovementProgress(0f);
            }
            tank.setRotation(dir.rotation);
        }
    }

    private GridPoint2 getPredictedPoint(GridPoint2 point, Direction dir) {
        return new GridPoint2(point).add(dir.vector);
    }
}
