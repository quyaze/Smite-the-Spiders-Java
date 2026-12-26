package quyaze.stsj.gameplay.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.architecture.Mobility;
import quyaze.stsj.core.architecture.Player;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine.Entity;

/**
 * {@link System} for {@link Avatar Avatars}.
*/
public class AvatarSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private Vector2 screen = new Vector2();
    
    
    /** New AvatarSystem. */
    public AvatarSystem() {}
    
    
    /*  Process  */
    @Override
    public void process(Entity entity)
    {
        GameplayCore core = getWorld().getGCore();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        Mobility mobility = core.mobilityDatamap.get(entity.getId());
        Player player = core.playerDatamap.get(entity.getId());
        
        final float dS = Gdx.graphics.getDeltaTime();
        Vector2 pos = avatar.position;
        
        if (mobility == null) return;
        
        pos.add(mobility.getVelocity().scl(dS));
        
        //  Prevent player from going out of the world
        if (player != null)
        {
            Vector2 bnd = screen.cpy().sub(avatar.getSize());
            pos.x = Math.clamp(avatar.getX(), 0f, bnd.x);
            pos.y = Math.clamp(avatar.getY(), 0f, bnd.y);
        }
    }
    
    
    /**
     * For
     * {@link quyaze.stsj.gameplay.GameplayEngine#resize(int, int) GEngine.resize(...)}.
     * @param width
     * @param height
    */
    public void resize(int width, int height)
    {
        screen.set(width, height);
    }
    
    
    /*  Create  */
    @Override public void create() {}
    
    
    /*  Post Batch  */
    @Override public void postBatch() {}
    
    
    /*  Pre Batch  */
    @Override public void preBatch() {}
}
