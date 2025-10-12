package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.entity.Tree;

public class TreeCollisionChecker implements CollisionChecker {
    private final Tree tree;

    public TreeCollisionChecker(Tree tree) {
        this.tree = tree;
    }

    @Override
    public boolean isMoveAllowed(GridPoint2 coordinates) {
        return !tree.getCoordinates().equals(coordinates);
    }
}
