package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;

public interface CollisionChecker {
    boolean isMoveAllowed(GridPoint2 coordinates);
}
