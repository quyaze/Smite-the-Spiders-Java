package quyaze.stsj.core.essential;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.OrderedSet;

import quyaze.stsj.SmiteTheSpiders;

/**
 * Represents a world or place, existing under the
 * {@link SmiteTheSpiders game}. Acts as a {@link Screen}.
*/
public abstract class World implements Screen
{
    /*  Fields  */
    private SmiteTheSpiders gameInstance;
    protected WorldTimer worldTimer         = new WorldTimer();
    protected OrderedSet<Signal> signalBus  = new OrderedSet<>(8);
    protected OrderedSet<Event<?>> eventBus = new OrderedSet<>(8);
    
    
    /*  Constructors  */
    
    /** New World. */
    protected World()
    {
        signalBus.orderedItems().ordered = false;
        eventBus.orderedItems().ordered = false;
    }
    
    
    /**
     * @return The owning {@link SmiteTheSpiders game} instance
    */
    public SmiteTheSpiders getGameInstance()
    {
        if (gameInstance == null)
        {
            throw new IllegalStateException("a World is not yet created and owned by game");
        }
        return gameInstance;
    };
    
    
    /**
     * Set the World's {@link SmiteTheSpiders game} instance.
     * @param gameInstance
    */
    public void setGameInstance(SmiteTheSpiders gameInstance)
    {
        if (this.gameInstance != null)
        {
            throw new IllegalStateException(
                "a World is already created and owned by game"
            );
        }
        this.gameInstance = gameInstance;
        create();
    }
    
    
    public WorldTimer getWorldTimer()
    {
        if (worldTimer == null)
        {
            throw new IllegalStateException("a World did not initialize the WorldTimer");
        }
        return worldTimer;
    }
    
    
    public void subscribe(Signal signal)
    {
        if (signalBus == null)
        {
            throw new IllegalStateException("a World did not initialize the Signal bus");
        }
        signalBus.add(signal);
    }
    
    
    public void subscribe(Event<?> event)
    {
        if (eventBus == null)
        {
            throw new IllegalStateException("a World did not initialize the Event bus");
        }
        eventBus.add(event);
    }
    
    
    public void unsubscribe(Signal signal)
    {
        if (signalBus == null)
        {
            throw new IllegalStateException("a World did not initialize the Signal bus");
        }
        signalBus.remove(signal);
    }
    
    
    public void unsubscribe(Event<?> event)
    {
        if (eventBus == null)
        {
            throw new IllegalStateException("a World did not initialize the Event bus");
        }
        eventBus.remove(event);
    }
    
    
    /**
     * Called internally once owned by the {@link SmiteTheSpiders game}
     * instance.
    */
    public abstract void create();
}
