package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.graphics.SimpleTankGraphics;
import ru.mipt.bit.platformer.graphics.TankGraphics;
import ru.mipt.bit.platformer.graphics.TankHealthBarDecorator;
import ru.mipt.bit.platformer.graphics.TreeGraphics;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.state.GameState;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class LevelService {

    private final TiledMap levelMap;
    private final MapRenderer levelRenderer;
    private final GameState gameState;

    private final List<Tank> allTanks;
    private final List<InputHandler> inputHandlers;
    private final List<Obstacle> obstacles;

    private final Map<Tank, TankGraphics> baseTankGraphicsMap;
    private final Map<Tank, TankGraphics> decoratedTankGraphicsMap;

    private final Map<Tank, Rectangle> tankRectanglesMap;
    private final TreeGraphics treeGraphics;
    private final List<Rectangle> obstacleRectangles;

    private final TileMovement tileMovement;

    public LevelService(List<Tank> allTanks,
                        List<Obstacle> obstacles,
                        TiledMap levelMap,
                        String pathToTankTexture,
                        String pathToTreeTexture,
                        Batch batch,
                        List<InputHandler> inputHandlers,
                        GameState gameState) {

        this.allTanks = allTanks;
        this.obstacles = obstacles;
        this.inputHandlers = inputHandlers;
        this.levelMap = levelMap;
        this.gameState = gameState;

        this.treeGraphics = new TreeGraphics(pathToTreeTexture);

        this.baseTankGraphicsMap = new HashMap<>();
        this.decoratedTankGraphicsMap = new HashMap<>();
        this.tankRectanglesMap = new HashMap<>();

        this.obstacleRectangles = new ArrayList<>();

        TiledMapTileLayer groundLayer = getSingleLayer(levelMap);
        this.levelRenderer = createSingleLayerMapRenderer(levelMap, batch);
        this.tileMovement = new TileMovement(groundLayer, Interpolation.smooth);

        initializeTankGraphicsAndRectangles(pathToTankTexture);
        initializeObstacleRectangles(groundLayer);
    }

    private void initializeTankGraphicsAndRectangles(String pathToTankTexture) {
        for (Tank tank : allTanks) {
            SimpleTankGraphics baseGraphics = new SimpleTankGraphics(pathToTankTexture);
            TankGraphics decoratedGraphics = new TankHealthBarDecorator(baseGraphics, tank);

            this.baseTankGraphicsMap.put(tank, baseGraphics);
            this.decoratedTankGraphicsMap.put(tank, decoratedGraphics);

            Rectangle rect = createBoundingRectangle(baseGraphics.getRegion());
            this.tankRectanglesMap.put(tank, rect);
        }
    }

    private void initializeObstacleRectangles(TiledMapTileLayer groundLayer) {
        for (Obstacle obstacle : this.obstacles) {
            Rectangle rect = treeGraphics.createRectangle();
            moveRectangleAtTileCenter(groundLayer, rect, obstacle.getCoordinates());
            this.obstacleRectangles.add(rect);
        }
    }

    public void processLevel() {
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        float deltaTime = Gdx.graphics.getDeltaTime();
        handleInput();
        updateTankStates(deltaTime);

        levelRenderer.render();
    }
    private void handleInput() {
        for (InputHandler handler : inputHandlers) {
            handler.handleInput();
        }
    }

    private void updateTankStates(float deltaTime) {
        for (Tank tank : allTanks) {
            Rectangle tankRectangle = tankRectanglesMap.get(tank);

            tileMovement.moveRectangleBetweenTileCenters(tankRectangle,
                    tank.getCoordinates(),
                    tank.getCoordinatesDestination(),
                    tank.getMovementProgress());

            tank.setMovementProgress(continueProgress(tank.getMovementProgress(), deltaTime, tank.getMovementSpeed()));
            if (isEqual(tank.getMovementProgress(), 1f)) {
                tank.setCoordinates(tank.getCoordinatesDestination());
            }
        }
    }

    public void drawTexture(Batch batch) {
        for (Tank tank : allTanks) {
            TankGraphics graphicsToDraw = gameState.isShowHealthBars()
                    ? decoratedTankGraphicsMap.get(tank)
                    : baseTankGraphicsMap.get(tank);

            graphicsToDraw.draw(
                    batch,
                    tankRectanglesMap.get(tank),
                    tank.getRotation()
            );
        }

        for (Rectangle rect : obstacleRectangles) {
            treeGraphics.draw(batch, rect);
        }
    }

    public void dispose() {
        for (TankGraphics graphics : baseTankGraphicsMap.values()) {
            graphics.dispose();
        }
        treeGraphics.dispose();
        TankHealthBarDecorator.disposeStaticTextures();
    }
}