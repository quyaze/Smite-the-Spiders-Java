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

public class GameplayCollisionSolver extends Service<GameplayWorld>
{
    /*  Fields  */
    private Array<Entity> entities = new Array<>(false, 32);
    private Timer solveTimer;
    
    final private static float SOLVE_INTERVAL = 1 / 48f;
    
    
    public Event<EventCollision> eventCollision = new Event<>();
    
    
    public Signal signalPostSolve = new Signal();
    
    
    
    /*  Constructor  */
    
    /** New collision solver. */
    public GameplayCollisionSolver() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayWorld world = getWorld();
        
        world.subscribe(eventCollision);
        world.subscribe(signalPostSolve);
        
        solveTimer = world.getWorldTimer().createTimer(SOLVE_INTERVAL);
        solveTimer.onCompleted.connect(event -> solve());
        solveTimer.pause();
        
        getWorld().getGState().eventNewPauseState.connect(
            event -> setSolverEnabled(!event)
        );
    }
    
    
    public void setSolverEnabled(boolean enabled)
    {
        if (enabled != solveTimer.isPaused()) return;
        if (enabled) solveTimer.unpause();
        else solveTimer.pause();
    }
    
    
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
    
    
    public void setTargetEntities(Array<Entity> entities)
    {
        this.entities = entities;
    }
}
