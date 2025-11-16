package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import ru.mipt.bit.platformer.command.Command;
import ru.mipt.bit.platformer.command.FireCommand;
import ru.mipt.bit.platformer.command.MoveCommand;
import ru.mipt.bit.platformer.command.ToggleHealthBarCommand;
import ru.mipt.bit.platformer.entity.GameObject;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.graphics.TankHealthBarDecorator;
import ru.mipt.bit.platformer.input.AIInputHandler;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardMovementHandler;
import ru.mipt.bit.platformer.level.FileLevelLoader;
import ru.mipt.bit.platformer.level.LevelData;
import ru.mipt.bit.platformer.logic.GameLogic;
import ru.mipt.bit.platformer.service.CollisionChecker;
import ru.mipt.bit.platformer.service.GameCollisionChecker;
import ru.mipt.bit.platformer.service.LevelService;
import ru.mipt.bit.platformer.service.MovementService;
import ru.mipt.bit.platformer.state.GameState;
import ru.mipt.bit.platformer.util.GdxGameUtils;

import java.util.*;
import java.util.stream.Collectors;

public class GameDesktopListener implements ApplicationListener {
    private Batch batch;
    private LevelService levelService;
    private TiledMap levelMap;
    private GameState gameState;

    private GameLogic gameLogic;
    private List<InputHandler> inputHandlers;

    private static final int AI_TANK_COUNT = 3;
    private static final float TANK_SPEED = 0.4f;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.gameState = new GameState();
        this.levelMap = new TmxMapLoader().load("level.tmx");

        TiledMapTileLayer groundLayer = GdxGameUtils.getSingleLayer(levelMap);
        final int mapWidth = groundLayer.getWidth();
        final int mapHeight = groundLayer.getHeight();

        LevelData levelData = new FileLevelLoader("level.txt").load();

        this.gameLogic = new GameLogic(mapWidth, mapHeight);

        this.levelService = new LevelService(
                levelMap,
                "images/tank_blue.png",
                "images/greenTree.png",
                batch,
                gameState
        );
        this.gameLogic.addObserver(levelService);

        CollisionChecker collisionChecker = new GameCollisionChecker(gameLogic);
        MovementService movementService = new MovementService(collisionChecker);

        List<Tank> aiTanks = new ArrayList<>();
        Tank playerTank = createEntitiesAndAddToLogic(levelData, mapWidth, mapHeight, aiTanks);

        this.inputHandlers = createInputHandlers(playerTank, aiTanks, movementService, this.gameState, this.gameLogic);
    }

    private Tank createEntitiesAndAddToLogic(LevelData levelData, int mapWidth, int mapHeight, List<Tank> aiTanks) {

        levelData.getObstaclePositions().stream()
                .map(Tree::new)
                .forEach(gameLogic::addGameObject);

        Set<GridPoint2> occupiedCells = gameLogic.getGameObjects().stream()
                .map(GameObject::getCoordinates)
                .collect(Collectors.toSet());

        Tank playerTank = new Tank(levelData.getPlayerStartPosition(), TANK_SPEED, gameLogic);
        gameLogic.addGameObject(playerTank);
        occupiedCells.add(playerTank.getCoordinates());

        createAiTanks(mapWidth, mapHeight, aiTanks, occupiedCells);

        return playerTank;
    }

    private void createAiTanks(int mapWidth, int mapHeight, List<Tank> aiTanks, Set<GridPoint2> occupiedCells) {
        for (int i = 0; i < AI_TANK_COUNT; i++) {
            GridPoint2 aiStartPos;
            do {
                aiStartPos = new GridPoint2(
                        MathUtils.random(0, mapWidth - 1),
                        MathUtils.random(0, mapHeight - 1)
                );
            } while (occupiedCells.contains(aiStartPos));

            Tank aiTank = new Tank(aiStartPos, TANK_SPEED, gameLogic);
            aiTanks.add(aiTank);
            gameLogic.addGameObject(aiTank);
            occupiedCells.add(aiStartPos);
        }
    }

    private List<InputHandler> createInputHandlers(Tank playerTank, List<Tank> aiTanks, MovementService movementService, GameState gameState, GameLogic gameLogic) {
        List<InputHandler> handlers = new ArrayList<>();

        Map<Integer, Command> keyToCommandMap = new HashMap<>(Map.of(
                Input.Keys.UP, new MoveCommand(playerTank, movementService, Direction.UP),
                Input.Keys.W, new MoveCommand(playerTank, movementService, Direction.UP),
                Input.Keys.DOWN, new MoveCommand(playerTank, movementService, Direction.DOWN),
                Input.Keys.S, new MoveCommand(playerTank, movementService, Direction.DOWN),
                Input.Keys.LEFT, new MoveCommand(playerTank, movementService, Direction.LEFT),
                Input.Keys.A, new MoveCommand(playerTank, movementService, Direction.LEFT),
                Input.Keys.RIGHT, new MoveCommand(playerTank, movementService, Direction.RIGHT),
                Input.Keys.D, new MoveCommand(playerTank, movementService, Direction.RIGHT)
        ));
        keyToCommandMap.put(Input.Keys.L, new ToggleHealthBarCommand(gameState));
        keyToCommandMap.put(Input.Keys.SPACE, new FireCommand(playerTank, gameLogic));

        handlers.add(new KeyboardMovementHandler(keyToCommandMap));
        handlers.add(new AIInputHandler(aiTanks, movementService, gameLogic));
        return handlers;
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();

        for (InputHandler handler : inputHandlers) {
            handler.handleInput();
        }
        gameLogic.update(deltaTime);
        levelService.render(batch);
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        levelService.dispose();
        levelMap.dispose();
        batch.dispose();
        TankHealthBarDecorator.disposeStaticTextures();
    }
}