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
    
    
    /**
     * @return {@link WorldTimer} utility
    */
    public WorldTimer getWorldTimer()
    {
        return worldTimer;
    }
    
    
    /**
     * Subscribe to the {@link #signalBus signal} bus.
     * @param signal
    */
    public void subscribe(Signal signal)
    {
        signalBus.add(signal);
    }
    
    
    /**
     * Subscribe to the {@link #eventBus event} bus.
     * @param event
    */
    public void subscribe(Event<?> event)
    {
        eventBus.add(event);
    }
    
    
    /**
     * Unsubcribe from the {@link #signalBus signal} bus.
     * @param signal
    */
    public void unsubscribe(Signal signal)
    {
        signalBus.remove(signal);
    }
    
    
    /**
     * Unsubscribe from the {@link #eventBus event} bus.
     * @param event
    */
    public void unsubscribe(Event<?> event)
    {
        eventBus.remove(event);
    }
    
    
    /**
     * Called internally once owned by the {@link SmiteTheSpiders game}
     * instance.
    */
    public abstract void create();
}
