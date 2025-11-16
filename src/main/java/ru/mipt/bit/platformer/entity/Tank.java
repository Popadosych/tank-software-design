package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.logic.GameLogic;

import java.util.Random;

import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.continueProgress;

public class Tank implements GameObject {

    private GameLogic gameLogic;

    private GridPoint2 coordinates;
    private GridPoint2 coordinatesDestination;
    private Direction currentDirection;
    private float rotation;
    private float movementProgress;
    private final float movementSpeed;

    private static final Random random = new Random();
    private final int maxHealth;
    private int health;

    public Tank(GridPoint2 startCoordinates, float movementSpeed, GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.coordinates = new GridPoint2(startCoordinates);
        this.coordinatesDestination = new GridPoint2(startCoordinates);
        this.rotation = Direction.UP.rotation;
        this.currentDirection = Direction.UP;
        this.movementProgress = 1f;
        this.movementSpeed = movementSpeed;

        this.maxHealth = random.nextInt(21) + 80;
        this.health = this.maxHealth;
    }

    @Override
    public void live(float deltaTime) {
        movementProgress = continueProgress(movementProgress, deltaTime, movementSpeed);

        if (isEqual(movementProgress, 1f)) {
            coordinates = coordinatesDestination;
        }
    }


    public void takeDamage(int amount) {
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            gameLogic.removeGameObject(this);
        }
    }

    public boolean isStationary() {
        return isEqual(movementProgress, 1f);
    }

    @Override
    public GridPoint2 getCoordinates() {
        if (isStationary()) {
            return coordinates;
        }
        return coordinatesDestination;
    }

    public GridPoint2 getCoordinatesSource() {
        return coordinates;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public GridPoint2 getCoordinatesDestination() {
        return coordinatesDestination;
    }

    public float getRotation() {
        return rotation;
    }

    public float getMovementSpeed() {
        return movementSpeed;
    }

    public float getMovementProgress() {
        return movementProgress;
    }

    public void setCoordinatesDestination(GridPoint2 coordinatesDestination) {
        this.coordinatesDestination = coordinatesDestination;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public void setCurrentDirection(Direction currentDirection) {
        this.currentDirection = currentDirection;
    }

    public void setMovementProgress(float movementProgress) {
        this.movementProgress = movementProgress;
    }
}