package ru.mipt.bit.platformer.enums;

import com.badlogic.gdx.math.GridPoint2;

public enum Direction {
    UP(0, 1, 90f),
    LEFT(-1, 0, 180f),
    DOWN(0, -1, -90f),
    RIGHT(1, 0, 0f);

    public final GridPoint2 vector;
    public final float rotation;

    Direction(int dx, int dy, float rotation) {
        this.vector = new GridPoint2(dx, dy);
        this.rotation = rotation;
    }
}
