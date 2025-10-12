package ru.mipt.bit.platformer.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.service.MovementService;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MoveCommandTest {

    @Mock
    private MovementService movementService;

    @Mock
    private Tank tank;

    @Test
    void execute_shouldCallMoveOnMovementServiceWithCorrectParameters() {
        Direction direction = Direction.UP;
        MoveCommand command = new MoveCommand(tank, movementService, direction);
        command.execute();
        verify(movementService).move(tank, direction);
    }
}