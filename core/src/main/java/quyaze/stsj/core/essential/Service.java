package quyaze.stsj.core.essential;

import quyaze.stsj.SmiteTheSpiders;

/**
 * Represents a sub-component existing under a {@link World}.
*/
public abstract class Service<T extends World>
{
    /*  Fields  */
    private T world;
    
    
    /*  Constructor  */
    protected Service() {}
    
    
    /**
     * @return The owning {@link World} instance
    */
    public T getWorld()
    {
        if (world == null)
        {
            throw new IllegalStateException(
                "Service not yet created and owned by a World"
            );
        }
        return world;
    }
    
    
    /**
     * Set the Service's {@link World} instancer to be the owner.
     * @param world
    */
    public void setWorld(T world)
    {
        if (this.world != null) throw new IllegalStateException(
            "Service already created and owned by a World (" + this.world.getClass().getSimpleName() + ")"
        );
        this.world = world;
        create();
    }
    
    
    /**
     * @return The {@link SmiteTheSpiders game} instance in Service context
    */
    public SmiteTheSpiders getGameInstance()
    {
        if (world == null)
        {
            throw new IllegalStateException(
                "Service not yet created and owned by a World"
            );
        }
        return world.getGameInstance();
    }
    
    
    /**
     * Called when the Service is created.
    */
    public abstract void create();
}
