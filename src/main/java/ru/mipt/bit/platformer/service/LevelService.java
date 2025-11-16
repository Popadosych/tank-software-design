package ru.mipt.bit.platformer.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.entity.Bullet;
import ru.mipt.bit.platformer.entity.GameObject;
import ru.mipt.bit.platformer.entity.Obstacle;
import ru.mipt.bit.platformer.entity.Tank;
import ru.mipt.bit.platformer.entity.Tree;
import ru.mipt.bit.platformer.graphics.SimpleTankGraphics;
import ru.mipt.bit.platformer.graphics.TankGraphics;
import ru.mipt.bit.platformer.graphics.TankHealthBarDecorator;
import ru.mipt.bit.platformer.graphics.TreeGraphics;
import ru.mipt.bit.platformer.logic.GameLogicObserver;
import ru.mipt.bit.platformer.state.GameState;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class LevelService implements GameLogicObserver {

    private final MapRenderer levelRenderer;
    private final GameState gameState;

    private final String pathToTankTexture;

    private final Texture bulletTexture;
    private final TextureRegion bulletRegion;
    private final Map<Bullet, Rectangle> bulletRectanglesMap = new ConcurrentHashMap<>();

    private final Map<Tank, TankGraphics> baseTankGraphicsMap = new ConcurrentHashMap<>();
    private final Map<Tank, TankGraphics> decoratedTankGraphicsMap = new ConcurrentHashMap<>();
    private final Map<Tank, Rectangle> tankRectanglesMap = new ConcurrentHashMap<>();

    private final TreeGraphics treeGraphics;
    private final Map<Obstacle, Rectangle> obstacleRectangles = new ConcurrentHashMap<>();

    private final TileMovement tileMovement;

    public LevelService(TiledMap levelMap,
                        String pathToTankTexture,
                        String pathToTreeTexture,
                        Batch batch,
                        GameState gameState) {

        this.gameState = gameState;
        this.pathToTankTexture = pathToTankTexture;

        this.treeGraphics = new TreeGraphics(pathToTreeTexture);

        String pathToBulletTexture = "images/bullet.png";
        this.bulletTexture = new Texture(pathToBulletTexture);
        this.bulletRegion = new TextureRegion(bulletTexture);

        TiledMapTileLayer groundLayer = getSingleLayer(levelMap);
        this.levelRenderer = createSingleLayerMapRenderer(levelMap, batch);
        this.tileMovement = new TileMovement(groundLayer, Interpolation.smooth);
    }


    public void render(Batch batch) {
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        levelRenderer.render();

        updateGraphicPositions();

        batch.begin();
        drawObstacles(batch);
        drawTanks(batch);
        drawBullets(batch);
        batch.end();
    }


    private void updateGraphicPositions() {
        for (Tank tank : tankRectanglesMap.keySet()) {
            Rectangle tankRectangle = tankRectanglesMap.get(tank);
            tileMovement.moveRectangleBetweenTileCenters(tankRectangle,
                    tank.getCoordinatesSource(),
                    tank.getCoordinatesDestination(),
                    tank.getMovementProgress());
        }

        for (Bullet bullet : bulletRectanglesMap.keySet()) {
            Rectangle bulletRectangle = bulletRectanglesMap.get(bullet);
            tileMovement.moveRectangleBetweenTileCenters(bulletRectangle,
                    bullet.getCoordinates(),
                    bullet.getCoordinatesDestination(),
                    bullet.getMovementProgress());
        }
    }

    private void drawTanks(Batch batch) {
        for (Tank tank : tankRectanglesMap.keySet()) {
            TankGraphics graphicsToDraw = gameState.isShowHealthBars()
                    ? decoratedTankGraphicsMap.get(tank)
                    : baseTankGraphicsMap.get(tank);

            if (graphicsToDraw != null) {
                graphicsToDraw.draw(
                        batch,
                        tankRectanglesMap.get(tank),
                        tank.getRotation()
                );
            }
        }
    }

    private void drawObstacles(Batch batch) {
        for (Rectangle rect : obstacleRectangles.values()) {
            treeGraphics.draw(batch, rect);
        }
    }

    private void drawBullets(Batch batch) {
        for (Bullet bullet : bulletRectanglesMap.keySet()) {
            drawTextureRegionUnscaled(batch,
                    bulletRegion,
                    bulletRectanglesMap.get(bullet),
                    bullet.getRotation());
        }
    }

    @Override
    public void onGameObjectAdded(GameObject obj) {
        if (obj instanceof Tank) {
            initializeTankGraphics((Tank) obj);
        } else if (obj instanceof Tree) {
            initializeTreeGraphics((Tree) obj);
        } else if (obj instanceof Bullet) {
            initializeBulletGraphics((Bullet) obj);
        }
    }

    @Override
    public void onGameObjectRemoved(GameObject obj) {
        if (obj instanceof Tank) {
            removeTankGraphics((Tank) obj);
        } else if (obj instanceof Tree) {
            removeTreeGraphics((Tree) obj);
        } else if (obj instanceof Bullet) {
            removeBulletGraphics((Bullet) obj);
        }
    }


    private void initializeTankGraphics(Tank tank) {
        SimpleTankGraphics baseGraphics = new SimpleTankGraphics(pathToTankTexture);
        TankGraphics decoratedGraphics = new TankHealthBarDecorator(baseGraphics, tank);

        this.baseTankGraphicsMap.put(tank, baseGraphics);
        this.decoratedTankGraphicsMap.put(tank, decoratedGraphics);

        Rectangle rect = createBoundingRectangle(baseGraphics.getRegion());
        tileMovement.moveRectangleBetweenTileCenters(rect, tank.getCoordinates(), tank.getCoordinates(), 1f);
        this.tankRectanglesMap.put(tank, rect);
    }

    private void initializeTreeGraphics(Tree tree) {
        Rectangle rect = treeGraphics.createRectangle();
        tileMovement.moveRectangleBetweenTileCenters(rect, tree.getCoordinates(), tree.getCoordinates(), 1f);
        this.obstacleRectangles.put(tree, rect);
    }

    private void initializeBulletGraphics(Bullet bullet) {
        Rectangle rect = createBoundingRectangle(bulletRegion);
        tileMovement.moveRectangleBetweenTileCenters(rect, bullet.getCoordinates(), bullet.getCoordinates(), 1f);
        this.bulletRectanglesMap.put(bullet, rect);
    }


    private void removeTankGraphics(Tank tank) {
        TankGraphics baseGraphics = baseTankGraphicsMap.remove(tank);
        if (baseGraphics != null) {
            baseGraphics.dispose();
        }
        decoratedTankGraphicsMap.remove(tank);
        tankRectanglesMap.remove(tank);
    }

    private void removeTreeGraphics(Tree tree) {
        obstacleRectangles.remove(tree);
    }

    private void removeBulletGraphics(Bullet bullet) {
        bulletRectanglesMap.remove(bullet);
    }

    public void dispose() {
        for (TankGraphics graphics : baseTankGraphicsMap.values()) {
            graphics.dispose();
        }
        treeGraphics.dispose();
        bulletTexture.dispose();
        TankHealthBarDecorator.disposeStaticTextures();
    }
}