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
import ru.mipt.bit.platformer.graphics.TankGraphics;
import ru.mipt.bit.platformer.graphics.TreeGraphics;
import ru.mipt.bit.platformer.input.InputHandler;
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

    private final List<Tank> allTanks;
    private final List<InputHandler> inputHandlers;
    private final List<Obstacle> obstacles;

    private final Map<Tank, TankGraphics> tankGraphicsMap;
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
                        List<InputHandler> inputHandlers) {

        this.allTanks = allTanks;
        this.obstacles = obstacles;
        this.inputHandlers = inputHandlers;
        this.levelMap = levelMap;

        this.treeGraphics = new TreeGraphics(pathToTreeTexture);
        this.tankGraphicsMap = new HashMap<>();
        this.tankRectanglesMap = new HashMap<>();
        this.obstacleRectangles = new ArrayList<>();

        TiledMapTileLayer groundLayer = getSingleLayer(levelMap);
        this.levelRenderer = createSingleLayerMapRenderer(levelMap, batch);
        this.tileMovement = new TileMovement(groundLayer, Interpolation.smooth);

        initializeTankGraphics(pathToTankTexture);
        initializeObstacleRectangles(groundLayer);
    }

    private void initializeTankGraphics(String pathToTankTexture) {
        for (Tank tank : allTanks) {
            TankGraphics graphics = new TankGraphics(pathToTankTexture);
            Rectangle rect = createBoundingRectangle(graphics.getRegion());
            this.tankGraphicsMap.put(tank, graphics);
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

        for (InputHandler handler : inputHandlers) {
            handler.handleInput();
        }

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

        levelRenderer.render();
    }

    public void drawTexture(Batch batch) {
        for (Tank tank : allTanks) {
            tankGraphicsMap.get(tank).draw(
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
        for (TankGraphics graphics : tankGraphicsMap.values()) {
            graphics.dispose();
        }
        treeGraphics.dispose();
    }
}