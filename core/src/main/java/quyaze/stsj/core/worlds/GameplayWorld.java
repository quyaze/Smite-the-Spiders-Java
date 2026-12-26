package quyaze.stsj.core.worlds;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.OrderedSet;

import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Signal;
import quyaze.stsj.core.essential.World;
import quyaze.stsj.core.essential.WorldTimer;
import quyaze.stsj.gameplay.GameplayCollisionSolver;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine;
import quyaze.stsj.gameplay.GameplayState;

/**
 * {@link World} for the gameplay.
*/
public class GameplayWorld extends World
{
    /*  Fields  */
    private GameplayEngine engine;
    private GameplayCore core;
    private GameplayState state;
    private GameplayCollisionSolver collSolver;
    
    
    /** New GameplayWorld. */
    public GameplayWorld()
    {
        super();
        
        engine = new GameplayEngine();
        core = new GameplayCore();
        state = new GameplayState();
        collSolver = new GameplayCollisionSolver();
        
        worldTimer = new WorldTimer();
        signalBus = new OrderedSet<>(8);
        eventBus = new OrderedSet<>(8);
    }
    
    
    /*  Create  */
    @Override
    public void create()
    {
        core.setWorld(this);
        engine.setWorld(this);
        state.setWorld(this);
        collSolver.setWorld(this);
    }
    
    
    /*  Render  */
    @Override
    public void render(float dS)
    {
        core.render(dS);
        engine.render(dS);
        
        if (!state.isPaused()) worldTimer.render(dS);
        Array<Signal> signals = signalBus.orderedItems();
        Array<Event<?>> events = eventBus.orderedItems();
        for (int i = 0; i < signals.size; i++) signals.get(i).release();
        for (int i = 0; i < events.size; i++) events.get(i).release();
    }
    
    
    /*  Resize  */
    @Override
    public void resize(int width, int height)
    {
        getGameInstance().getViewport().update(width, height, true);
        core.resize(width, height);
        engine.resize(width, height);
    }
    
    
    /*  Show  */
    @Override
    public void show()
    {
        core.show();
    }
    
    
    /*  Hide  */
    @Override
    public void hide()
    {
        core.hide();
    }
    
    
    /*  Pause  */
    @Override
    public void pause()
    {
        state.setGamePaused(true);
    }
    
    
    /*  Resume  */
    @Override public void resume() {}
    
    
    /*  Dispose  */
    @Override public void dispose() {}
    
    
    /**
     * @return Dedicate {@link GameplayEngine}
    */
    public GameplayEngine getGEngine()
    {
        return engine;
    }
    
    
    /**
     * @return Dedicate {@link GameplayCore}
    */
    public GameplayCore getGCore()
    {
        return core;
    }
    
    
    /**
     * @return Dedicate {@link GameplayState}
    */
    public GameplayState getGState()
    {
        return state;
    }
    
    
    /**
     * @return Dedicate {@link GameplayCollisionSolver}
    */
    public GameplayCollisionSolver getGCollisionSolver()
    {
        return collSolver;
    }
}
