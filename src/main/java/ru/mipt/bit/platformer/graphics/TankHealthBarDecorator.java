package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.entity.Tank;

public class TankHealthBarDecorator implements TankGraphics {

    private final TankGraphics wrappee;
    private final Tank tank;

    private static Texture healthBarBlack;
    private static Texture healthBarRed;
    private static Texture healthBarGreen;

    public TankHealthBarDecorator(TankGraphics wrappee, Tank tank) {
        this.wrappee = wrappee;
        this.tank = tank;

        if (healthBarBlack == null) {
            healthBarBlack = GraphicsUtils.createPixelTexture(Color.BLACK);
        }
        if (healthBarRed == null) {
            healthBarRed = GraphicsUtils.createPixelTexture(Color.RED);
        }
        if (healthBarGreen == null) {
            healthBarGreen = GraphicsUtils.createPixelTexture(Color.GREEN);
        }
    }

    @Override
    public void draw(Batch batch, Rectangle rectangle, float rotation) {
        wrappee.draw(batch, rectangle, rotation);
        drawHealthBar(batch, rectangle);
    }

    private void drawHealthBar(Batch batch, Rectangle tankRect) {
        final float barHeight = 5f;
        final float yOffset = 3f;
        final float border = 1f;

        final float barX = tankRect.x;
        final float barY = tankRect.y + tankRect.height + yOffset;
        final float barWidth = tankRect.width;

        float healthPercent = (float) tank.getHealth() / tank.getMaxHealth();

        batch.draw(healthBarBlack, barX, barY, barWidth, barHeight);

        float innerWidth = barWidth - (border * 2);
        float innerHeight = barHeight - (border * 2);
        float innerX = barX + border;
        float innerY = barY + border;

        batch.draw(healthBarRed, innerX, innerY, innerWidth, innerHeight);

        batch.draw(healthBarGreen, innerX, innerY, innerWidth * healthPercent, innerHeight);
    }

    @Override
    public void dispose() {}

    public static void disposeStaticTextures() {
        if (healthBarBlack != null) healthBarBlack.dispose();
        if (healthBarRed != null) healthBarRed.dispose();
        if (healthBarGreen != null) healthBarGreen.dispose();
        healthBarBlack = null;
        healthBarRed = null;
        healthBarGreen = null;
    }
}