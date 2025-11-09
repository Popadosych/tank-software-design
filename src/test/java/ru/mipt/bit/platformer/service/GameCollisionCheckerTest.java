package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameCollisionCheckerTest {

    private static final int MAP_WIDTH = 10;
    private static final int MAP_HEIGHT = 10;

    @Mock
    private Obstacle obstacle;
    @Mock
    private Tank idleTank;
    @Mock
    private Tank movingTank;

    private GameCollisionChecker checker;

    @BeforeEach
    void setUp() {
        when(obstacle.getCoordinates()).thenReturn(new GridPoint2(2, 2));

        when(idleTank.getMovementProgress()).thenReturn(1f);
        when(idleTank.getCoordinates()).thenReturn(new GridPoint2(3, 3));

        when(movingTank.getMovementProgress()).thenReturn(0.5f);
        when(movingTank.getCoordinates()).thenReturn(new GridPoint2(4, 4));
        when(movingTank.getCoordinatesDestination()).thenReturn(new GridPoint2(5, 4));

        List<Obstacle> obstacles = List.of(obstacle);
        List<Tank> tanks = List.of(idleTank, movingTank);
        checker = new GameCollisionChecker(obstacles, tanks, MAP_WIDTH, MAP_HEIGHT);
    }

    @Test
    void isMoveAllowed_shouldBeTrue_whenCellIsFree() {
        assertTrue(checker.isMoveAllowed(new GridPoint2(1, 1)));
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenOutsideBottomBoundary() {
        assertFalse(checker.isMoveAllowed(new GridPoint2(5, -1)));
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenCellIsObstacle() {
        assertFalse(checker.isMoveAllowed(new GridPoint2(2, 2)));
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenCellIsIdleTank() {
        assertFalse(checker.isMoveAllowed(new GridPoint2(3, 3)));
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenCellIsMovingTankStart() {
        assertFalse(checker.isMoveAllowed(new GridPoint2(4, 4)));
    }
}