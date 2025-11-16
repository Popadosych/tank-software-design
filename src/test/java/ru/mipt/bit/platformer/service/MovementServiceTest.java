package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.enums.Direction;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovementServiceTest {
    @Mock
    private CollisionChecker collisionChecker;
    @InjectMocks
    private MovementService movementService;
    @Mock
    private Tank tank;

    private final GridPoint2 START_POINT = new GridPoint2(2, 2);

    @BeforeEach
    void setUp() {
        when(tank.getCoordinates()).thenReturn(START_POINT);
    }

    @Test
    void move_shouldStartMovement_whenStationaryAndMoveIsAllowed() {
        when(tank.isStationary()).thenReturn(true);

        GridPoint2 expectedDestination = new GridPoint2(3, 2);
        when(collisionChecker.isMoveAllowed(expectedDestination)).thenReturn(true);

        movementService.move(tank, Direction.RIGHT);

        verify(tank).setRotation(Direction.RIGHT.rotation);
        verify(tank).setCurrentDirection(Direction.RIGHT);
        verify(tank).setCoordinatesDestination(expectedDestination);
        verify(tank).setMovementProgress(0f);
    }

    @Test
    void move_shouldUpdateRotationOnly_whenStationaryAndMoveIsNotAllowed() {
        when(tank.isStationary()).thenReturn(true);

        GridPoint2 expectedDestination = new GridPoint2(2, 3);
        when(collisionChecker.isMoveAllowed(expectedDestination)).thenReturn(false);

        movementService.move(tank, Direction.UP);

        verify(tank).setRotation(Direction.UP.rotation);
        verify(tank).setCurrentDirection(Direction.UP);
        verify(tank, never()).setCoordinatesDestination(any());
        verify(tank, never()).setMovementProgress(anyFloat());
    }

    @Test
    void move_shouldUpdateRotationOnly_whenMovementInProgress() {
        when(tank.isStationary()).thenReturn(false);

        movementService.move(tank, Direction.LEFT);
        verify(tank).setRotation(Direction.LEFT.rotation);
        verify(tank).setCurrentDirection(Direction.LEFT);
        verify(tank, never()).setCoordinatesDestination(any());
        verify(tank, never()).setMovementProgress(anyFloat());
        verify(collisionChecker, never()).isMoveAllowed(any());
    }
}