package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;

import static com.badlogic.gdx.math.MathUtils.isEqual;

public class MovementService {

    public void move(Tank tank, Tree tree, Direction dir) {
        if (isEqual(tank.getMovementProgress(), 1f)) {
            GridPoint2 nextPoint = getPredictedPoint(tank.getCoordinates(), dir);
            if (!tree.getCoordinates().equals(nextPoint)) {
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
