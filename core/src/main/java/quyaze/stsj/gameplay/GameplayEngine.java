package quyaze.stsj.gameplay;

import static quyaze.stsj.gameplay.GameplayCore.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;

import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.Signal;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayState.Phase;
import quyaze.stsj.gameplay.events.EventEntityChanged;
import quyaze.stsj.gameplay.systems.AvatarSystem;
import quyaze.stsj.gameplay.systems.CollisionSystem;
import quyaze.stsj.gameplay.systems.DrawSystem;
import quyaze.stsj.gameplay.systems.PlayerSystem;
import quyaze.stsj.gameplay.systems.SpiderSystem;

/**
 * Gameplay engine. Manages and delegates {@link Entity Entities}
 * to {@link System} for input, logic, rendering, and gameplay.
*/
public class GameplayEngine extends Service<GameplayWorld>
{
    /*  Fields  */
    private Array<Entity> entities = new Array<>(false, 32);
    
    private PlayerSystem playerSystem       = new PlayerSystem();
    private AvatarSystem avatarSystem       = new AvatarSystem();
    private CollisionSystem collisionSystem = new CollisionSystem();
    private SpiderSystem spiderSystem       = new SpiderSystem();
    private DrawSystem drawSystem           = new DrawSystem();
    
    /** Event for entity ID reassignment */
    public Event<EventEntityChanged> eventEntityChanged = new Event<>();
    
    /** Event for when an entity is removed from the engine */
    public Event<Integer> eventEntityDestroyed = new Event<>();
    
    /**
     * Signal for when the engine finishes its logic and iteration over all entities
     * @see {@link #render(float)}
    */
    public Signal signalPostEngine = new Signal();
    
    
    /** New GameplayEngine. */
    public GameplayEngine() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayWorld world = getWorld();
        
        playerSystem.setWorld(world);
        avatarSystem.setWorld(world);
        collisionSystem.setWorld(world);
        spiderSystem.setWorld(world);
        drawSystem.setWorld(world);
        
        world.subscribe(eventEntityChanged);
        world.subscribe(eventEntityDestroyed);
        world.subscribe(signalPostEngine);
    }
    
    
    /*  Render  */
    @SuppressWarnings("unchecked")
    public void render(float dS)
    {
        /*  First see if pausing or exiting to the main menu.
            
            Every call to this function, EWSystems each perform a pass in
            order. These systems can interact or manipulate entities for
            gameplay aspects.
            
            Each system pass, all entities are iterated. If they subscribe
            to a system, they are sent through. Subscription is determined
            within the entity's bitmask flag.
            
            Entitiy removal is deferred. Systems can mark enities as
            "debris" and are then removed at the very end of render().
        */
        
        if (!input()) return;
        
        GameplayCore core = getWorld().getGCore();
        GameplayState state = getWorld().getGState();
        System iter;
        
        for (char flag = 1; flag <= SYSFLAG_DRAW; flag <<= 1)
        {
            if (state.isPaused() && flag != SYSFLAG_DRAW) continue;
            
            iter = switch(flag)
            {
                case FLAGS_PLAYER    -> playerSystem;
                case FLAGS_AVATAR    -> avatarSystem;
                case FLAGS_COLLISION -> collisionSystem;
                case FLAGS_SPIDER    -> spiderSystem;
                case SYSFLAG_DRAW    -> drawSystem;
                default              -> throw new IllegalStateException("missing system of flag: " + flag);
            };
            
            iter.preBatch();
            
            for (int i = 0; i < entities.size; i++)
            {
                Entity entity = entities.get(i);
                
                if ((entity.sysflags & flag) != 0) iter.process(entity);
            }
            
            if (flag == SYSFLAG_DRAW) getWorld().getGCore().drawExternal();
            
            iter.postBatch();
        }
        
        //  Deferred entity removal
        for (int i = entities.size - 1; i >= 0; i--)
        {
            Entity entity = entities.get(i);
            
            if (!entity.debris) continue;
            
            eventEntityDestroyed.fire(entity.id);
            Entity last = entities.peek();
            IntMap<Object> datamap;
            
            for (char flag = 1; flag <= DMFLAG_PROJECTILE; flag <<= 1)
            {
                datamap = (IntMap<Object>) switch(flag)
                {
                    case FLAGS_PLAYER      -> core.playerDatamap;
                    case FLAGS_AVATAR      -> core.avatarDatamap;
                    case FLAGS_COLLISION   -> core.collisionDatamap;
                    case FLAGS_SPIDER      -> core.spiderDatamap;
                    case DMFLAG_MOBILITY   -> core.mobilityDatamap;
                    case DMFLAG_PROJECTILE -> core.projectileDatamap;
                    default                -> throw new IllegalStateException("missing datamap of flag: " + flag + " (" + (int) flag + ")");
                };
                
                final boolean entityF = (entity.dmflags & flag) != 0;
                final boolean lastF = (last.dmflags & flag) != 0;
                
                if ((entityF && !lastF) || entity.id == last.id) datamap.remove(entity.id);
                else if (lastF) datamap.put(entity.id, datamap.remove(last.id));
            }
            
            final int oldId = last.id;
            entities.removeIndex(entity.id);
            last.id = entity.id;
            if (entity.id != oldId) eventEntityChanged.fire(
                new EventEntityChanged(last, oldId)
            );
        }
        
        signalPostEngine.fire();
    }
    
    
    /** Clear the engine of all entities. */
    public void clear()
    {
        entities.clear();
    }
    
    
    /**
     * Resize pass.
     * @param width
     * @param height
    */
    public void resize(int width, int height)
    {
        avatarSystem.resize(width, height);
        collisionSystem.resize(width, height);
    }
    
    
    /**
     * Spawn a new entity in the engine.
     * <p></p>
     * The flags represent the subscription of the entity to different
     * {@link System Systems}.
     * @param sysflags
     * @param dmflags
     * @return The created {@link Entity}
    */
    public Entity spawnEntity(char sysflags, char dmflags)
    {
        Entity newEntity = new Entity(entities.size, sysflags, dmflags);
        entities.add(newEntity);
        return newEntity;
    }
    
    
    /*  Input  */
    private boolean input()
    {
        GameplayState state = getWorld().getGState();
        
        if (state.isPhase(Phase.GAME_OVER)) return true;
        
        final boolean paused = (
            Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) ?
            state.toggleGamePaused() : state.isPaused()
        );
        
        if (paused && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))
        {
            getGameInstance().goToMainMenuWorld();
            return false;
        }
        
        return true;
    }
    
    
    /** Represents an entity within {@link GameplayEngine}. */
    public static class Entity
    {
        private int id;
        private char sysflags, dmflags;
        private boolean debris;
        private Entity(int id, char sysflags, char dmflags)
        { this.id = id; this.sysflags = sysflags; this.dmflags = dmflags; }
        /** Request that the entity should be destroyed. */
        public void destroy() { debris = true; }
        /** @return Entity's Id */
        public int getId() { return id; }
    }
}
