package quyaze.stsj.core.architecture;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.essential.World;

/**
 * Represents visible characters, beings, objects, etc.
*/
public class Avatar
{
    /*  Fields  */
    private TextureRegion texture;
    private Vector2 size = new Vector2();
    
    /** Avatar's {@link Color} */
    public Color color = new Color(Color.WHITE);
    
    /** Avatar's positional transform */
    public Vector2 position = new Vector2();
    
    
    /** Base avatar with texture. */
    public Avatar(TextureRegion texture)
    {
        this.texture = texture;
        setScale(1f);
    }
    
    /** Base avatar with texture and start position. */
    public Avatar(TextureRegion texture, Vector2 position)
    {
        this.texture = texture;
        this.position.set(position);
        setScale(1f);
    }
    
    /** Base avatar with texture and start position. */
    public Avatar(TextureRegion texture, float x, float y)
    {
        this.texture = texture;
        position.set(x, y);
        setScale(1f);
    }
    
    /** Base avatar with texture and scale. */
    public Avatar(TextureRegion texture, float scale)
    {
        this.texture = texture;
        setScale(scale);
    }
    
    /** Base avatar with texture, scale, and start position. */
    public Avatar(TextureRegion texture, float scale, Vector2 position)
    {
        this.texture = texture;
        this.position.set(position);
        setScale(scale);
    }
    
    /** Base avatar with texture, scale, and start position. */
    public Avatar(TextureRegion texture, float scale, float x, float y)
    {
        this.texture = texture;
        position.set(x, y);
        setScale(scale);
    }
    
    
    /**
     * @return The avatar's x-position
    */
    public float getX()
    {
        return position.x;
    }
    
    
    /**
     * @return The avatar's y-position
    */
    public float getY()
    {
        return position.y;
    }
    
    
    /**
     * @return A copy of avatar's world size
    */
    public Vector2 getSize()
    {
        return size.cpy();
    }
    
    
    /**
     * @return Avatar's world width
    */
    public float getWidth()
    {
        return size.x;
    }
    
    
    /**
     * Set the world width of the Avatar.
     * @param width
    */
    public void setWidth(float width)
    {
        position.x += (size.x - width) * 0.5f;
        size.x = width;
    }
    
    
    /**
     * @return Avatar's world height
    */
    public float getHeight()
    {
        return size.y;
    }
    
    
    /**
     * Set the world height of the Avatar.
     * @param height
    */
    public void setHeight(float height)
    {
        position.y += (size.y - height) * 0.5f;
        size.y = height;
    }
    
    
    /**
     * Set the Avatar's scale with a {@code scalar}. Uniform and
     * preserves aspect ratio.
     * @param scale - scalar
    */
    public void setScale(float scale)
    {
        size.set(texture.getRegionWidth(), texture.getRegionHeight()).scl(scale);
    }
    
    
    /**
     * Set the Avatar's scale with a Vector2 scalar.
     * <br>
     * {@code width * vecScl.x}
     * <br>
     * {@code height * vecScl.y}
     * @param vecScl - scalar by component
    */
    public void setScale(Vector2 vecScl)
    {
        size.set(texture.getRegionWidth(), texture.getRegionHeight()).scl(vecScl);
    }
    
    
    /**
     * Set the Avatar's scale with scalars.
     * <br>
     * {@code width * sclX}
     * <br>
     * {@code height * sclY}
     * @param sclX - scalar for width
     * @param sclY - scalar for height
    */
    public void setScale(float sclX, float sclY)
    {
        size.set(texture.getRegionWidth(), texture.getRegionHeight()).scl(sclX, sclY);
    }
    
    
    /**
     * Set the Avatar's horizontal scale.
     * <br>
     * {@code width * scale}
     * @param scale - scalar
    */
    public void setScaleX(float scale)
    {
        size.x = scale * texture.getRegionWidth();
    }
    
    
    /**
     * Set the Avatar's vertical scale.
     * <br>
     * {@code height * scale}
     * @param scale - scalar
    */
    public void setScaleY(float scale)
    {
        size.y = scale * texture.getRegionHeight();
    }
    
    
    /**
     * Draw the Avatar's texture.
     * @param batch - use {@link quyaze.stsj.SmiteTheSpiders#getBatch() game's batch}
    */
    public void draw(SpriteBatch batch)
    {
        batch.draw(texture, getX(), getY(), size.x, size.y);
    }
    
    
    /**
     * Set the Avatar to be horizontally flipped.
     * @param flipped
    */
    public void setFlippedX(boolean flipped)
    {
        texture.flip(flipped != texture.isFlipX(), false);
    }
    
    
    /**
     * Set the Avatar to be vertically flipped.
     * @param flipped
    */
    public void setFlippedY(boolean flipped)
    {
        texture.flip(false, flipped != texture.isFlipY());
    }
    
    
    /**
     * @return Avatar's center coordinate
    */
    public Vector2 getCenter()
    {
        return getSize().scl(0.5f).add(position);
    }
    
    
    /**
     * Center this Avatar to the given {@code avatar}.
     * @param avatar
    */
    public void centerToAvatar(Avatar avatar)
    {
        position.add(avatar.getCenter().sub(getCenter()));
    }
    
    
    /**
     * Scale the {@code avatar} to fill the {@code world} on-screen.
     * @param world
     * @param avatar
     * @return
    */
    public static float scaleToWorld(World world, Avatar avatar)
    {
        ScreenViewport viewport = world.getGameInstance().getViewport();
        return Math.max(
            viewport.getWorldWidth() / avatar.texture.getRegionWidth(),
            viewport.getWorldHeight() / avatar.texture.getRegionHeight()
        );
    }
}
