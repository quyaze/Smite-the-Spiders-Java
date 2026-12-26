package quyaze.stsj.gameplay.systems;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.architecture.Collision;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCollisionSolver;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine.Entity;

/**
 * {@link System} for {@link Collision Collision}.
*/
public class CollisionSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private ObjectSet<Entity> collidableEntitiesSet = new ObjectSet<>(36);
    private Array<Entity> collidableEntities        = new Array<>(false, 36);
    private Rectangle screen                        = new Rectangle();
    
    
    /** New CollisionSystem. */
    public CollisionSystem() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayCollisionSolver collSolver = getWorld().getGCollisionSolver();
        
        collSolver.setTargetEntities(collidableEntities);
        collSolver.signalPostSolve.connect(
            () -> {
                collidableEntitiesSet.clear();
                collidableEntities.clear();
            }
        );
    }
    
    
    /*  Process  */
    @Override
    public void process(Entity entity)
    {
        GameplayCore core = getWorld().getGCore();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        Collision collision = core.collisionDatamap.get(entity.getId());
        
        final boolean projectile = core.projectileDatamap.containsKey(entity.getId());
        
        if (collision.dynamic)
        {
            collision.cBox.setPosition(avatar.position);
        }
        
        if (collision.resizable)
        {
            collision.cBox.setSize(avatar.getWidth(), avatar.getHeight());
        }
        
        //  Cull projectiles when they are outside of the world.
        if (projectile && !collision.cBox.overlaps(screen))
        {
            entity.destroy();
            return;
        }
        
        if (collidableEntitiesSet.add(entity))
        {
            collidableEntities.add(entity);
        }
    }
    
    
    /**
     * Resize pass.
     * @param width
     * @param height
    */
    public void resize(int width, int height)
    {
        ScreenViewport viewport = getGameInstance().getViewport();
        screen.setSize(
            viewport.getWorldWidth(),
            viewport.getWorldHeight()
        );
    }
    
    
    /*  Post Batch  */
    @Override public void postBatch() {}
    
    
    /*  Pre Batch  */
    @Override public void preBatch() {}
}
