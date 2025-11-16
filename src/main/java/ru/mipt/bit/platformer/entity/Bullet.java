package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.logic.GameLogic;

import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.continueProgress;

public class Bullet implements GameObject {

    private final GameLogic gameLogic;
    private final Direction direction;
    private final float movementSpeed;
    private final int damage;

    private GridPoint2 coordinates;
    private GridPoint2 coordinatesDestination;
    private float movementProgress;

    private static final float BULLET_SPEED_MULTIPLIER = 5f;

    public Bullet(GridPoint2 startCoordinates, Direction direction, float tankSpeed, int damage, GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.direction = direction;
        this.damage = damage;
        this.movementSpeed = tankSpeed * BULLET_SPEED_MULTIPLIER;

        this.coordinates = new GridPoint2(startCoordinates);
        this.coordinatesDestination = new GridPoint2(startCoordinates);
        this.movementProgress = 1f;

        move();
    }

    private void move() {
        if (isEqual(movementProgress, 1f)) {
            GridPoint2 nextPoint = new GridPoint2(coordinates).add(direction.vector);

            if (!gameLogic.isWithinBounds(nextPoint)) {
                gameLogic.removeGameObject(this);
                return;
            }

            GameObject target = gameLogic.findObjectAt(nextPoint);
            if (target != null) {
                if (target instanceof Tank) {
                    ((Tank) target).takeDamage(damage);
                }
                gameLogic.removeGameObject(this);
            } else {
                this.coordinatesDestination = nextPoint;
                this.movementProgress = 0f;
            }
        }
    }

    @Override
    public void live(float deltaTime) {
        movementProgress = continueProgress(movementProgress, deltaTime, movementSpeed);

        if (isEqual(movementProgress, 1f)) {
            coordinates = coordinatesDestination;
            move();
        }
    }

    @Override
    public GridPoint2 getCoordinates() {
        return coordinates;
    }

    public GridPoint2 getCoordinatesDestination() {
        return coordinatesDestination;
    }

    public float getMovementProgress() {
        return movementProgress;
    }

    public float getRotation() {
        return direction.rotation;
    }
}