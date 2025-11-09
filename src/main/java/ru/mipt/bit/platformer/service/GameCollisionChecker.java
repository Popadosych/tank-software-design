package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;

import java.util.Collection;

public class GameCollisionChecker implements CollisionChecker {

    private final Collection<Obstacle> obstacles;
    private final Collection<Tank> allTanks;
    private final int mapWidth;
    private final int mapHeight;

    public GameCollisionChecker(Collection<Obstacle> obstacles, Collection<Tank> allTanks, int mapWidth, int mapHeight) {
        this.obstacles = obstacles;
        this.allTanks = allTanks;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    @Override
    public boolean isMoveAllowed(GridPoint2 targetCoordinates) {
        if (targetCoordinates.x < 0 || targetCoordinates.x >= mapWidth ||
                targetCoordinates.y < 0 || targetCoordinates.y >= mapHeight) {
            return false;
        }

        for (Obstacle obstacle : obstacles) {
            if (obstacle.getCoordinates().equals(targetCoordinates)) {
                return false;
            }
        }

        for (Tank tank : allTanks) {
            if (tank.getMovementProgress() >= 1f) {
                if (tank.getCoordinates().equals(targetCoordinates)) {
                    return false;
                }
            } else {
                if (tank.getCoordinates().equals(targetCoordinates) ||
                        tank.getCoordinatesDestination().equals(targetCoordinates)) {
                    return false;
                }
            }
        }
        return true;
    }
}