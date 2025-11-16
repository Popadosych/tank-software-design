package ru.mipt.bit.platformer.logic;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.entity.Bullet;
import ru.mipt.bit.platformer.entity.GameObject;
import ru.mipt.bit.platformer.entity.Tank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameLogic implements GameLogicObservable {

    private final List<GameLogicObserver> observers = new ArrayList<>();

    private final List<GameObject> gameObjects = new CopyOnWriteArrayList<>();

    private final int mapWidth;
    private final int mapHeight;

    private static final int DEFAULT_BULLET_DAMAGE = 25;

    public GameLogic(int mapWidth, int mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }


    public void update(float deltaTime) {
        for (GameObject obj : gameObjects) {
            obj.live(deltaTime);
        }
    }

    public void addGameObject(GameObject obj) {
        if (!gameObjects.contains(obj)) {
            gameObjects.add(obj);
            for (GameLogicObserver observer : observers) {
                observer.onGameObjectAdded(obj);
            }
        }
    }

    public void removeGameObject(GameObject obj) {
        if (gameObjects.remove(obj)) {
            for (GameLogicObserver observer : observers) {
                observer.onGameObjectRemoved(obj);
            }
        }
    }

    public GameObject findObjectAt(GridPoint2 coordinates) {
        for (GameObject obj : gameObjects) {
            if (obj.getCoordinates().equals(coordinates)) {
                return obj;
            }
        }
        return null;
    }


    public boolean isWithinBounds(GridPoint2 point) {
        return point.x >= 0 && point.x < mapWidth &&
                point.y >= 0 && point.y < mapHeight;
    }

    public void spawnBulletForTank(Tank tank) {
        if (tank.getCurrentDirection() == null) {
            return;
        }

        GridPoint2 startPos = new GridPoint2(tank.getCoordinates()).add(tank.getCurrentDirection().vector);

        if (!isWithinBounds(startPos)) {
            return;
        }

        GameObject objectAtStartPos = findObjectAt(startPos);
        if (objectAtStartPos != null) {
            if (objectAtStartPos instanceof Tank) {
                ((Tank) objectAtStartPos).takeDamage(DEFAULT_BULLET_DAMAGE);
            }
            return;
        }

        Bullet bullet = new Bullet(startPos, tank.getCurrentDirection(), tank.getMovementSpeed(), DEFAULT_BULLET_DAMAGE, this);
        addGameObject(bullet);
    }


    @Override
    public void addObserver(GameLogicObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public List<GameObject> getGameObjects() {
        return gameObjects;
    }
}