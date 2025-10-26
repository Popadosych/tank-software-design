package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.mipt.bit.platformer.command.Command;
import ru.mipt.bit.platformer.command.MoveCommand;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;
import ru.mipt.bit.platformer.enums.Direction;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardMovementHandler;
import ru.mipt.bit.platformer.level.FileLevelLoader;
import ru.mipt.bit.platformer.level.LevelData;
import ru.mipt.bit.platformer.level.LevelLoader;
import ru.mipt.bit.platformer.level.RandomLevelLoader;
import ru.mipt.bit.platformer.service.CollisionChecker;
import ru.mipt.bit.platformer.service.LevelService;
import ru.mipt.bit.platformer.service.MovementService;
import ru.mipt.bit.platformer.service.ObstacleCollisionChecker;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameDesktopListener implements ApplicationListener {
    private Batch batch;
    private LevelService levelService;

    @Override
    public void create() {
        batch = new SpriteBatch();
        final float TANK_SPEED = 0.4f;
        LevelLoader levelLoader = new FileLevelLoader("level.txt");

        LevelData levelData = levelLoader.load();
        Tank tank = new Tank(levelData.getPlayerStartPosition(), TANK_SPEED);

        List<Obstacle> obstacles = levelData.getObstaclePositions().stream()
                .map(Tree::new)
                .collect(Collectors.toList());

        CollisionChecker collisionChecker = new ObstacleCollisionChecker(obstacles);
        MovementService movementService = new MovementService(collisionChecker);

        Command moveUp = new MoveCommand(tank, movementService, Direction.UP);
        Command moveDown = new MoveCommand(tank, movementService, Direction.DOWN);
        Command moveLeft = new MoveCommand(tank, movementService, Direction.LEFT);
        Command moveRight = new MoveCommand(tank, movementService, Direction.RIGHT);

        Map<Integer, Command> keyToCommandMap = Map.of(
                Input.Keys.UP, moveUp,
                Input.Keys.W, moveUp,
                Input.Keys.DOWN, moveDown,
                Input.Keys.S, moveDown,
                Input.Keys.LEFT, moveLeft,
                Input.Keys.A, moveLeft,
                Input.Keys.RIGHT, moveRight,
                Input.Keys.D, moveRight
        );

        InputHandler inputHandler = new KeyboardMovementHandler(keyToCommandMap);

        levelService = new LevelService(
                tank,
                obstacles,
                "level.tmx",
                "images/tank_blue.png",
                "images/greenTree.png",
                batch,
                inputHandler
        );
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
        batch.dispose();
    }
}