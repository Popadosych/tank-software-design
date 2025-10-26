package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.graphics.TankGraphics;
import ru.mipt.bit.platformer.graphics.TreeGraphics;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class LevelService {

    private final TiledMap levelMap;
    private final MapRenderer levelRenderer;

    private final Tank tank;
    private final InputHandler inputHandler;
    private final List<Obstacle> obstacles;

    private final TankGraphics tankGraphics;
    private final TreeGraphics treeGraphics;
    private final Rectangle playerRectangle;
    private final TileMovement tileMovement;
    private final List<Rectangle> obstacleRectangles;

    public LevelService(Tank tank,
                        List<Obstacle> obstacles,
                        String pathToMap,
                        String pathToTankTexture,
                        String pathToTreeTexture,
                        Batch batch,
                        InputHandler inputHandler) {

        this.tank = tank;
        this.obstacles = obstacles;
        this.inputHandler = inputHandler;

        this.tankGraphics = new TankGraphics(pathToTankTexture);
        this.treeGraphics = new TreeGraphics(pathToTreeTexture);

        TextureRegion playerGraphics = new TextureRegion(new TextureRegion(new com.badlogic.gdx.graphics.Texture(pathToTankTexture)));
        this.playerRectangle = createBoundingRectangle(playerGraphics);

        this.levelMap = new TmxMapLoader().load(pathToMap);
        this.levelRenderer = createSingleLayerMapRenderer(levelMap, batch);
        TiledMapTileLayer groundLayer = getSingleLayer(levelMap);
        this.tileMovement = new TileMovement(groundLayer, Interpolation.smooth);

        this.obstacleRectangles = new ArrayList<>();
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

        inputHandler.handleInput();

        tileMovement.moveRectangleBetweenTileCenters(playerRectangle,
                tank.getCoordinates(),
                tank.getCoordinatesDestination(),
                tank.getMovementProgress());

        tank.setMovementProgress(continueProgress(tank.getMovementProgress(), deltaTime, tank.getMovementSpeed()));
        if (isEqual(tank.getMovementProgress(), 1f)) {
            tank.setCoordinates(tank.getCoordinatesDestination());
        }

        levelRenderer.render();
    }

    public void drawTexture(Batch batch) {
        tankGraphics.draw(batch, playerRectangle, tank.getRotation());

        for (Rectangle rect : obstacleRectangles) {
            treeGraphics.draw(batch, rect);
        }
    }

    public void dispose() {
        tankGraphics.dispose();
        treeGraphics.dispose();
        levelMap.dispose();
    }
}