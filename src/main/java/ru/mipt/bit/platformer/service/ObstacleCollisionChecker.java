package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.entity.Obstacle;

import java.util.List;


public class ObstacleCollisionChecker implements CollisionChecker {
    private final List<Obstacle> obstacles;

    public ObstacleCollisionChecker(List<Obstacle> obstacles) {
        this.obstacles = obstacles;
    }

    @Override
    public boolean isMoveAllowed(GridPoint2 coordinates) {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.getCoordinates().equals(coordinates)) {
                return false;
            }
        }
        return true;
    }
}