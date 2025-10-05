package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;

public class Tank {
    private GridPoint2 coordinates;
    private GridPoint2 coordinatesDestination;
    private float rotation;
    private float movementProgress;

    public Tank(GridPoint2 startCoordinates) {
        this.coordinates = new GridPoint2(startCoordinates);
        this.coordinatesDestination = new GridPoint2(startCoordinates);
        this.rotation = 0f;
        this.movementProgress = 1f;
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
