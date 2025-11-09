package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;

import java.util.Random;

public class Tank {
    private GridPoint2 coordinates;
    private GridPoint2 coordinatesDestination;
    private float rotation;
    private float movementProgress;
    private final float movementSpeed;

    private static final Random random = new Random();
    private final int maxHealth;
    private int health;

    public Tank(GridPoint2 startCoordinates, float movementSpeed) {
        this.coordinates = new GridPoint2(startCoordinates);
        this.coordinatesDestination = new GridPoint2(startCoordinates);
        this.rotation = 0f;
        this.movementProgress = 1f;
        this.movementSpeed = movementSpeed;

        this.maxHealth = random.nextInt(21) + 80;
        this.health = this.maxHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public GridPoint2 getCoordinates() {
        return coordinates;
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

    public void setCoordinates(GridPoint2 coordinates) {
        this.coordinates = coordinates;
    }

    public void setCoordinatesDestination(GridPoint2 coordinatesDestination) {
        this.coordinatesDestination = coordinatesDestination;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public void setMovementProgress(float movementProgress) {
        this.movementProgress = movementProgress;
    }
}