package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.input.KeyboardMovementHandler;
import ru.mipt.bit.platformer.service.LevelService;
import ru.mipt.bit.platformer.service.MovementService;

public class GameDesktopListener implements ApplicationListener {
    private Batch batch;
    private LevelService levelService;

    @Override
    public void create() {
        batch = new SpriteBatch();
        MovementService movementService = new MovementService();
        levelService = new LevelService(
                new GridPoint2(1, 3),
                new GridPoint2(1, 1),
                "level.tmx",
                "images/tank_blue.png",
                "images/greenTree.png",
                batch,
                new KeyboardMovementHandler(movementService)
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
