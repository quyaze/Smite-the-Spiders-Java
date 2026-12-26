package quyaze.stsj.core.architecture;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.essential.World;

/**
 * Represents a spider.
 * <p></p>
 * Co-exists with its {@link Avatar} and {@link Mobility} components.
*/
public class Spider
{
    /*  Fields  */
    private Vector2 destination;
    
    /** Determines if the spider can throw webs */
    public boolean activeWebs;
    
    /* Misc */
    public boolean isGameplayHit;
    
    
    /** New spider, referencing the {@link World} and co-components. */
    public Spider(World world, Avatar avatar, Mobility mobility)
    {
        destination = new Vector2();
        newPath(world, avatar, mobility);
    }
    
    
    /**
     * @return Random cooldown before the spider can throw a web after spawning
    */
    public static float spawnWebCooldown()
    {
        return MathUtils.random(0.87f, 2.4f);
    }
    
    
    /**
     * @return Random cooldown before the spider can throw a web after respawning
    */
    public static float webCooldown()
    {
        return MathUtils.random(1.87f, 4.6f);
    }
    
    
    /**
     * @return A copy of the spider's destination
    */
    public Vector2 getDestination()
    {
        return destination.cpy();
    }
    
    
    /**
     * Set the spider's new path to follow.
     * <p></p>
     * Needs its {@link Avatar} and {@link Mobility} components that it
     * is being represented by.
    */
    public void newPath(World world, Avatar avatar, Mobility mobility)
    {
        ScreenViewport viewport = world.getGameInstance().getViewport();
        
        final float width = viewport.getWorldWidth();
        final float height = viewport.getWorldHeight();
        
        destination.set(
            MathUtils.random(
                0f,
                width - avatar.getWidth()
            ),
            MathUtils.random(
                height * 0.5f,
                height - avatar.getHeight()
            )
        );
        align(avatar, mobility);
    }
    
    
    /**
     * Ensures the spider is travelling to the destination.
     * @param avatar
     * @param mobility
    */
    public void align(Avatar avatar, Mobility mobility)
    {
        mobility.setDirection(destination.cpy().sub(avatar.position));
        mobility.setSpeed(MathUtils.random(180, 220));
        avatar.setFlippedX(mobility.getVelocityX() > 0f);
    }
}
