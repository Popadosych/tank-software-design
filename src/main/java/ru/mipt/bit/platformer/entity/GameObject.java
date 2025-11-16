package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;

public interface GameObject {
    void live(float deltaTime);

    GridPoint2 getCoordinates();
}