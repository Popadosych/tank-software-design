package ru.mipt.bit.platformer.logic;

import ru.mipt.bit.platformer.entity.GameObject;

public interface GameLogicObserver {
    void onGameObjectAdded(GameObject obj);
    void onGameObjectRemoved(GameObject obj);
}