package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import ru.mipt.bit.platformer.command.Command;
import ru.mipt.bit.platformer.command.MoveCommand;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.input.AIInputHandler;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardMovementHandler;
import ru.mipt.bit.platformer.level.FileLevelLoader;
import ru.mipt.bit.platformer.level.LevelData;
import ru.mipt.bit.platformer.service.CollisionChecker;
import ru.mipt.bit.platformer.service.GameCollisionChecker;
import ru.mipt.bit.platformer.service.LevelService;
import ru.mipt.bit.platformer.service.MovementService;
import ru.mipt.bit.platformer.util.GdxGameUtils;

import java.util.*;
import java.util.stream.Collectors;

public class GameDesktopListener implements ApplicationListener {
    private Batch batch;
    private LevelService levelService;
    private TiledMap levelMap;

    private static final int AI_TANK_COUNT = 3;
    private static final float TANK_SPEED = 0.4f;

    @Override
    public void create() {
        batch = new SpriteBatch();

        levelMap = new TmxMapLoader().load("level.tmx");
        TiledMapTileLayer groundLayer = GdxGameUtils.getSingleLayer(levelMap);
        final int mapWidth = groundLayer.getWidth();
        final int mapHeight = groundLayer.getHeight();

        LevelData levelData = new FileLevelLoader("level.txt").load();
        List<Obstacle> obstacles = createObstacles(levelData);

        Set<GridPoint2> occupiedCells = new HashSet<>(levelData.getObstaclePositions());
        List<Tank> allTanks = new ArrayList<>();
        List<Tank> aiTanks = new ArrayList<>();
        Tank playerTank = createPlayerTank(levelData, allTanks, occupiedCells);
        createAiTanks(mapWidth, mapHeight, allTanks, aiTanks, occupiedCells);

        CollisionChecker collisionChecker = new GameCollisionChecker(obstacles, allTanks, mapWidth, mapHeight);
        MovementService movementService = new MovementService(collisionChecker);

        List<InputHandler> inputHandlers = createInputHandlers(playerTank, aiTanks, movementService);

        levelService = new LevelService(
                allTanks,
                obstacles,
                levelMap,
                "images/tank_blue.png",
                "images/greenTree.png",
                batch,
                inputHandlers
        );
    }

    private List<Obstacle> createObstacles(LevelData levelData) {
        return levelData.getObstaclePositions().stream()
                .map(Tree::new)
                .collect(Collectors.toList());
    }

    private Tank createPlayerTank(LevelData levelData, List<Tank> allTanks, Set<GridPoint2> occupiedCells) {
        Tank playerTank = new Tank(levelData.getPlayerStartPosition(), TANK_SPEED);
        allTanks.add(playerTank);
        occupiedCells.add(playerTank.getCoordinates());
        return playerTank;
    }

    private void createAiTanks(int mapWidth, int mapHeight, List<Tank> allTanks, List<Tank> aiTanks, Set<GridPoint2> occupiedCells) {
        for (int i = 0; i < AI_TANK_COUNT; i++) {
            GridPoint2 aiStartPos;
            do {
                aiStartPos = new GridPoint2(
                        MathUtils.random(0, mapWidth - 1),
                        MathUtils.random(0, mapHeight - 1)
                );
            } while (occupiedCells.contains(aiStartPos));

            Tank aiTank = new Tank(aiStartPos, TANK_SPEED);
            aiTanks.add(aiTank);
            allTanks.add(aiTank);
            occupiedCells.add(aiStartPos);
        }
    }

    private List<InputHandler> createInputHandlers(Tank playerTank, List<Tank> aiTanks, MovementService movementService) {
        List<InputHandler> inputHandlers = new ArrayList<>();

        Map<Integer, Command> keyToCommandMap = Map.of(
                Input.Keys.UP, new MoveCommand(playerTank, movementService, Direction.UP),
                Input.Keys.W, new MoveCommand(playerTank, movementService, Direction.UP),
                Input.Keys.DOWN, new MoveCommand(playerTank, movementService, Direction.DOWN),
                Input.Keys.S, new MoveCommand(playerTank, movementService, Direction.DOWN),
                Input.Keys.LEFT, new MoveCommand(playerTank, movementService, Direction.LEFT),
                Input.Keys.A, new MoveCommand(playerTank, movementService, Direction.LEFT),
                Input.Keys.RIGHT, new MoveCommand(playerTank, movementService, Direction.RIGHT),
                Input.Keys.D, new MoveCommand(playerTank, movementService, Direction.RIGHT)
        );
        inputHandlers.add(new KeyboardMovementHandler(keyToCommandMap));

        inputHandlers.add(new AIInputHandler(aiTanks, movementService));

        return inputHandlers;
    }

    @Override
    public void render() {
        levelService.processLevel();
        batch.begin();
        levelService.drawTexture(batch);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void dispose() {
        levelService.dispose();
        levelMap.dispose();
        batch.dispose();
    }
}