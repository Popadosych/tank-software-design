package ru.mipt.bit.platformer.logic;

public interface GameLogicObservable {
    void addObserver(GameLogicObserver observer);
}