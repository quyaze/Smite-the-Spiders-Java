package quyaze.stsj.gameplay.events;

import quyaze.stsj.core.architecture.Collision;
import quyaze.stsj.gameplay.GameplayEngine.Entity;

/** Event definition for the colliding of two Collision objects. */
final public class EventCollision
{
    final public Entity entity, otherEntity;
    final public Collision coll, otherColl;
    public EventCollision(Entity entity, Entity otherEntity, Collision coll, Collision otherColl)
    {
        this.entity = entity;
        this.otherEntity = otherEntity;
        this.coll = coll;
        this.otherColl = otherColl;
    }
}