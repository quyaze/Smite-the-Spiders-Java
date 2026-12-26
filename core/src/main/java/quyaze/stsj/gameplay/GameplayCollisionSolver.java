package quyaze.stsj.gameplay;

import com.badlogic.gdx.utils.Array;

import quyaze.stsj.core.architecture.Collision;
import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.Signal;
import quyaze.stsj.core.essential.WorldTimer.Timer;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayEngine.Entity;
import quyaze.stsj.gameplay.events.EventCollision;

/**
 * Gameplay collision solver to handle collisions.
*/
public class GameplayCollisionSolver extends Service<GameplayWorld>
{
    /*  Fields  */
    private Array<Entity> entities = new Array<>(false, 32);
    private Timer solveTimer;
    
    final private static float SOLVE_INTERVAL = 1 / 48f;
    
    /** Event for a collision occurrence */
    public Event<EventCollision> eventCollision = new Event<>();
    
    /** Signal for solving completion in {@link #solve()} */
    public Signal signalPostSolve = new Signal();
    
    
    /** New collision solver. */
    public GameplayCollisionSolver() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayWorld world = getWorld();
        
        world.subscribe(eventCollision);
        world.subscribe(signalPostSolve);
        
        solveTimer = world.getWorldTimer().new Timer(SOLVE_INTERVAL);
        solveTimer.onCompleted.connect(() -> solve());
        solveTimer.pause();
        
        getWorld().getGState().eventNewPauseState.connect(
            event -> setSolverEnabled(!event)
        );
    }
    
    
    /**
     * Enable or disable the collision solver.
     * @param enabled
    */
    public void setSolverEnabled(boolean enabled)
    {
        if (enabled != solveTimer.isPaused()) return;
        if (enabled) solveTimer.unpause();
        else solveTimer.pause();
    }
    
    
    /*  Solve  */
    private void solve()
    {
        if (entities == null)
        {
            throw new IllegalStateException("cannot solve with a null reference to collidable entities");
        }
        
        GameplayCore core = getWorld().getGCore();
        Collision collA, collB;
        Entity entA, entB;
        
        /*  Null guards exist because collidableEntities is not yet designed
            to be fully in sync with World entities. This allows the solver
            to receive deleted entities and deleted Collision data.
        */
        
        for (int i = 0; i < entities.size; i++)
        {
            entA = entities.get(i);
            collA = core.collisionDatamap.get(entA.getId());
            if (collA == null || collA.skipSolving) continue;
            
            for (int j = i + 1; j < entities.size; j++)
            {
                entB = entities.get(j);
                collB = core.collisionDatamap.get(entB.getId());
                if (collB == null || collB.skipSolving) continue;
                
                //  Collision detection is done here
                if (collA.cBox.overlaps(collB.cBox))
                {
                    eventCollision.fire(
                        new EventCollision(entA, entB, collA, collB)
                    );
                    eventCollision.fire(
                        new EventCollision(entB, entA, collB, collA)
                    );
                }
            }
        }
        signalPostSolve.fire();
    }
    
    
    /**
     * Reference the entities to iterate over during collision solving.
     * <p></p>
     * @see {@link quyaze.stsj.gameplay.systems.CollisionSystem#create() CollisionSystem.create()}
     * @param entities
    */
    public void setTargetEntities(Array<Entity> entities)
    {
        this.entities = entities;
    }
}
