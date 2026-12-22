package quyaze.stsj.gameplay.events;

import quyaze.stsj.gameplay.GameplayEngine.Entity;

/** Event definition for when an entity is changed. */
final public class EventEntityChanged
{
    final public Entity entity;
    final public int oldId;
    public EventEntityChanged(Entity entity, int oldId)
    {
        this.entity = entity;
        this.oldId = oldId;
    }
}
