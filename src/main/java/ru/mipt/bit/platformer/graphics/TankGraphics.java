package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class TankGraphics {
    private final Texture texture;
    private final TextureRegion region;

    public TankGraphics(String texturePath) {
        this.texture = new Texture(texturePath);
        this.region = new TextureRegion(texture);
    }

    public TextureRegion getRegion() {
        return region;
    }

    public void draw(Batch batch, Rectangle rectangle, float rotation) {
        drawTextureRegionUnscaled(batch, region, rectangle, rotation);
    }

    public void dispose() {
        texture.dispose();
    }
}