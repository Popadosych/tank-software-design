package ru.mipt.bit.platformer.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RandomLevelLoader implements LevelLoader {

    private final int mapWidth;
    private final int mapHeight;
    private final int treeCount;
    private final int borderPadding;

    public RandomLevelLoader(int mapWidth, int mapHeight, int treeCount, int borderPadding) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.treeCount = treeCount;
        this.borderPadding = borderPadding;
    }

    @Override
    public LevelData load() {
        int playerX = MathUtils.random(borderPadding, mapWidth - 1 - borderPadding);
        int playerY = MathUtils.random(borderPadding, mapHeight - 1 - borderPadding);
        GridPoint2 playerStart = new GridPoint2(playerX, playerY);

        List<GridPoint2> obstacles = new ArrayList<>();

        Set<GridPoint2> occupiedCells = new HashSet<>();
        occupiedCells.add(playerStart);

        int treesPlaced = 0;
        while (treesPlaced < treeCount) {
            int x = MathUtils.random(0, mapWidth - 1);
            int y = MathUtils.random(0, mapHeight - 1);
            GridPoint2 newTreePos = new GridPoint2(x, y);

            if (occupiedCells.contains(newTreePos)) {
                continue;
            }

            obstacles.add(newTreePos);
            occupiedCells.add(newTreePos);
            treesPlaced++;
        }

        return new LevelData(playerStart, obstacles);
    }
}