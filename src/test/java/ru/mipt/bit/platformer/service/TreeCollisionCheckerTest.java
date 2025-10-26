package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.entity.Tree;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeCollisionCheckerTest {

    private final GridPoint2 TREE_COORDS = new GridPoint2(5, 5);
    private final GridPoint2 FREE_COORDS = new GridPoint2(5, 6);
    private final Tree tree = new Tree(TREE_COORDS);
    private final ObstacleCollisionChecker checker = new ObstacleCollisionChecker(List.of(tree));

    @Test
    void isMoveAllowed_shouldBeFalse_whenCoordinatesMatchTree() {
        assertFalse(checker.isMoveAllowed(new GridPoint2(5, 5)));
    }

    @Test
    void isMoveAllowed_shouldBeTrue_whenCoordinatesDoNotMatchTree() {
        assertTrue(checker.isMoveAllowed(FREE_COORDS));
    }
}