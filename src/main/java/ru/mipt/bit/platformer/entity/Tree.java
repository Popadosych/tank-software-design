package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;

public class Tree implements Obstacle, GameObject {
    private GridPoint2 coordinates;

    public Tree(GridPoint2 coordinates) {
        this.coordinates = coordinates;
    }

    @Override
    public GridPoint2 getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(GridPoint2 coordinates) {
        this.coordinates = coordinates;
    }


    @Override
    public void live(float deltaTime) {}
}