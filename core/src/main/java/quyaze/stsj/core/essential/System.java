package quyaze.stsj.core.essential;

import quyaze.stsj.gameplay.GameplayEngine.Entity;

/**
 * An interface representing a system for an
 * <a href="https://en.wikipedia.org/wiki/Entity_component_system">ECS framework</a>.
*/
public interface System
{
    /**
     * Process the {@code entity}.
     * @param entity
    */
    public void process(Entity entity);
    
    
    /** A pass that the System takes before processing entities. */
    public void preBatch();
    
    
    /** A pass that the System takes after processing entities. */
    public void postBatch();
}
