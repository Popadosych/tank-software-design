package ru.mipt.bit.platformer.enums;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionTest {

    @ParameterizedTest
    @EnumSource(Direction.class)
    void allDirectionsShouldHaveCorrectVectorAndRotation(Direction direction) {
        GridPoint2 expectedVector;
        float expectedRotation;

        switch (direction) {
            case UP:
                expectedVector = new GridPoint2(0, 1);
                expectedRotation = 90f;
                break;
            case DOWN:
                expectedVector = new GridPoint2(0, -1);
                expectedRotation = -90f;
                break;
            case LEFT:
                expectedVector = new GridPoint2(-1, 0);
                expectedRotation = 180f;
                break;
            case RIGHT:
                expectedVector = new GridPoint2(1, 0);
                expectedRotation = 0f;
                break;
            default:
                throw new IllegalArgumentException("Unknown direction: " + direction);
        }

        assertEquals(expectedVector, direction.vector);
        assertEquals(expectedRotation, direction.rotation);
    }
}