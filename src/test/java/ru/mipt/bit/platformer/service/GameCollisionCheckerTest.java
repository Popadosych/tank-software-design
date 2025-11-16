package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mipt.bit.platformer.entity.GameObject;
import ru.mipt.bit.platformer.logic.GameLogic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameCollisionCheckerTest {

    @Mock
    private GameLogic gameLogic;

    @Mock
    private GameObject obstacle;

    @InjectMocks
    private GameCollisionChecker checker;

    @Test
    void isMoveAllowed_shouldBeTrue_whenCellIsFreeAndInBounds() {
        GridPoint2 target = new GridPoint2(1, 1);
        when(gameLogic.isWithinBounds(target)).thenReturn(true);
        when(gameLogic.findObjectAt(target)).thenReturn(null);

        assertTrue(checker.isMoveAllowed(target));

        verify(gameLogic).isWithinBounds(target);
        verify(gameLogic).findObjectAt(target);
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenOutsideBoundaries() {
        GridPoint2 target = new GridPoint2(5, -1);
        when(gameLogic.isWithinBounds(target)).thenReturn(false);

        assertFalse(checker.isMoveAllowed(target));

        verify(gameLogic).isWithinBounds(target);
        verify(gameLogic, never()).findObjectAt(any());
    }

    @Test
    void isMoveAllowed_shouldBeFalse_whenCellIsOccupied() {
        GridPoint2 target = new GridPoint2(2, 2);
        when(gameLogic.isWithinBounds(target)).thenReturn(true);
        when(gameLogic.findObjectAt(target)).thenReturn(obstacle);

        assertFalse(checker.isMoveAllowed(target));

        verify(gameLogic).isWithinBounds(target);
        verify(gameLogic).findObjectAt(target);
    }
}