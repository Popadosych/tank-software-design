package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

public class TreeGraphics {
    private final Texture texture;
    private final TextureRegion region;

    public TreeGraphics(String texturePath) {
        this.texture = new Texture(texturePath);
        this.region = new TextureRegion(texture);
    }

    public Rectangle createRectangle() {
        return createBoundingRectangle(region);
    }

    public void draw(Batch batch, Rectangle rectangle) {
        drawTextureRegionUnscaled(batch, region, rectangle, 0f);
    }

    public void dispose() {
        texture.dispose();
    }
}