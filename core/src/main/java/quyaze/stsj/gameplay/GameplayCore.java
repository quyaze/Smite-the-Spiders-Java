package quyaze.stsj.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.architecture.Collision;
import quyaze.stsj.core.architecture.Mobility;
import quyaze.stsj.core.architecture.Player;
import quyaze.stsj.core.architecture.Projectile;
import quyaze.stsj.core.architecture.Spider;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.WorldTimer;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayEngine.Entity;
import quyaze.stsj.gameplay.GameplayState.Phase;
import quyaze.stsj.gameplay.events.EventCollision;

/**
 * The core framework for gameplay.
*/
public class GameplayCore extends Service<GameplayWorld>
{
    /*  Fields  */
    private Entity playerEntity;
    private Player playerComp;
    private boolean respawnSpiders;
    
    private GlyphLayout subtitlePaused;
    private Vector2 subtitlePos = new Vector2();
    
    /** Datamap for {@link Player} components     */ public IntMap<Player> playerDatamap         = new IntMap<>(4);
    /** Datamap for {@link Avatar} components     */ public IntMap<Avatar> avatarDatamap         = new IntMap<>(32);
    /** Datamap for {@link Mobility} components   */ public IntMap<Mobility> mobilityDatamap     = new IntMap<>(32);
    /** Datamap for {@link Collision} components  */ public IntMap<Collision> collisionDatamap   = new IntMap<>(32);
    /** Datamap for {@link Spider} components     */ public IntMap<Spider> spiderDatamap         = new IntMap<>(4);
    /** Datamap for {@link Projectile} components */ public IntMap<Projectile> projectileDatamap = new IntMap<>(32);
    
    final static public char FLAGS_PLAYER       = 1;
    final static public char FLAGS_AVATAR       = 1 << 1;
    final static public char FLAGS_COLLISION    = 1 << 2;
    final static public char FLAGS_SPIDER       = 1 << 3;
    final static public char SYSFLAG_DRAW       = 1 <<  4;
    final static public char DMFLAG_MOBILITY    = 1 <<   4;
    final static public char DMFLAG_PROJECTILE  = 1 <<   5;
    
    final public static float GAME_OVER_PHASE = 1.8f;
    final public static float PLAYER_SPAWN_DELAY = 1.5f;
    final public static float PLAYER_SPAWN_PHASE = 4f;
    final public static float PLAYER_SPAWN_FADE  = 0.05f;
    final public static float PLAYER_SPAWN_STEP  = (
        (1f - PLAYER_SPAWN_FADE) / PLAYER_SPAWN_PHASE * 12
    );
    
    final public static float SPIDER_G_HIT_PHASE = 0.2f;
    final public static float PLAYER_G_HIT_PHASE = PLAYER_SPAWN_DELAY / 3;
    
    
    /** New GameplayCore. */
    public GameplayCore() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayCollisionSolver collSolver = getWorld().getGCollisionSolver();
        
        subtitlePaused = getGameInstance().getGameText().generateGlyphRegular(
            "Paused"
        );
        
        collSolver.eventCollision.connect(
            event -> onCollision(event)
        );
        
        getGameInstance().getAtlas().findRegion("spell").flip(false, true);
    }
    
    
    /**
     * Render pass.
     * @param dS
    */
    public void render(float dS)
    {
        if (respawnSpiders && spiderDatamap.size <= 1)
        {
            respawnSpiders = false;
            getWorld().getWorldTimer().new Timer(
                MathUtils.random(0.23f, 1.87f),
                0
            ).onCompleted.once(
                () -> {
                    if (getWorld().getGState().isPhase(Phase.GAME_OVER)) return;
                    respawnSpiders = true;
                    spawnSpiders();
                }
            );
        }
    }
    
    
    /** 'Show' pass. */
    public void show()
    {
        GameplayEngine engine              = getWorld().getGEngine();
        GameplayState state                = getWorld().getGState();
        GameplayCollisionSolver collSolver = getWorld().getGCollisionSolver();
        
        engine.clear();
        state.newGame();
        state.setGamePaused(false);
        state.setPhase(Phase.ROUND);
        collSolver.setSolverEnabled(true);
        spawnBackground();
        spawnPlayer();
        respawnSpiders = true;
    }
    
    
    /** 'Hide' pass. */
    public void hide()
    {
        GameplayState state = getWorld().getGState();
        
        state.newGame();
        state.setGamePaused(true);
        playerEntity = null;
        playerComp = null;
        respawnSpiders = false;
        playerDatamap.clear();
        avatarDatamap.clear();
        mobilityDatamap.clear();
        collisionDatamap.clear();
        spiderDatamap.clear();
        projectileDatamap.clear();
    }
    
    
    /**
     * 'Resize' pass
     * @param width
     * @param height
    */
    public void resize(int width, int height)
    {
        subtitlePos.set(200f, 400f);
    }
    
    
    /** Spawn the background entity. */
    private void spawnBackground()
    {
        Avatar avatar;
        
        GameplayEngine engine  = getWorld().getGEngine();
        AtlasRegion background = getGameInstance().getAtlas().findRegion("bg");
        
        final char SYSFLAGS = (
            FLAGS_AVATAR |
            SYSFLAG_DRAW
        );
        
        avatar = new Avatar(background);
        avatar.setScale(
            Avatar.scaleToWorld(getWorld(), avatar)
        );
        avatar.color.a = Float.POSITIVE_INFINITY;
        
        final int id = engine.spawnEntity(SYSFLAGS, FLAGS_AVATAR).getId();
        avatarDatamap.put(id, avatar);
    }
    
    
    /** Spawn a player entity. */
    private void spawnPlayer()
    {
        WorldTimer timer      = getWorld().getWorldTimer();
        GameplayEngine engine = getWorld().getGEngine();
        TextureRegion texture = getGameInstance().getAtlas().findRegion("wizard");
        
        final char SYSFLAGS = (
            FLAGS_PLAYER    |
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            SYSFLAG_DRAW
        );
        final char DMFLAGS = (
            FLAGS_PLAYER    |
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            DMFLAG_MOBILITY
        );
        
        // Player player;
        Avatar avatar;
        Mobility mobility;
        Collision collision;
        
        playerComp = new Player();
        playerComp.protection = PLAYER_SPAWN_PHASE;
        
        avatar = new Avatar(texture, 4f);
        avatar.position.set(
            Gdx.graphics.getWidth() * 0.5f,
            Gdx.graphics.getHeight() / 3
        ).sub(avatar.getSize().scl(0.5f));
        
        mobility = new Mobility();
        
        collision = new Collision();
        collision.skipSolving = true;
        collision.dynamic = true;
        collision.cBox.setPosition(avatar.position);
        collision.cBox.setSize(
            avatar.getWidth(),
            avatar.getHeight()
        );
        
        playerEntity = engine.spawnEntity(SYSFLAGS, DMFLAGS);
        final int id = playerEntity.getId();
        playerDatamap.put(id, playerComp);
        avatarDatamap.put(id, avatar);
        mobilityDatamap.put(id, mobility);
        collisionDatamap.put(id, collision);
        
        timer.new Timer(playerComp.protection, 0).onCompleted.once(
            () -> {
                collision.skipSolving = false;
                avatar.color.a = 1f;
            }
        );
    }
    
    
    /** Spawn multiple spider entities. */
    private void spawnSpiders()
    {
        if (spiderDatamap.size > 1) return;
        
        WorldTimer timer        = getWorld().getWorldTimer();
        GameplayEngine engine   = getWorld().getGEngine();
        ScreenViewport viewport = getGameInstance().getViewport();
        TextureRegion texture   = getGameInstance().getAtlas().findRegion("spider");
        
        final char SYSFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            FLAGS_SPIDER    |
            SYSFLAG_DRAW
        );
        final char DMFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            FLAGS_SPIDER    |
            DMFLAG_MOBILITY
        );
        
        int n = MathUtils.random(1, 3);
        for (; n > 0; n--)
        {
            Avatar avatar;
            Mobility mobility;
            Collision collision;
            Spider spider;
            
            avatar = new Avatar(
                new TextureRegion(texture),
                4f
            );
            
            final float posX = viewport.getWorldWidth() * switch(n)
            {
                case 3  -> 0.25f; //  Left spider
                case 2  -> 0.75f; //  Right spider
                default -> 0.50f; //  Center spider, 1
            } - avatar.getWidth() * 0.5f;
            avatar.position.set(
                posX,
                viewport.getWorldHeight() * 0.8f
            );
            
            mobility = new Mobility();
            
            collision = new Collision();
            collision.dynamic = true;
            collision.cBox.setPosition(avatar.position);
            collision.cBox.setSize(
                avatar.getWidth(),
                avatar.getHeight()
            );
            
            spider = new Spider(getWorld(), avatar, mobility);
            
            final int id = engine.spawnEntity(SYSFLAGS, DMFLAGS).getId();
            avatarDatamap.put(id, avatar);
            mobilityDatamap.put(id, mobility);
            collisionDatamap.put(id, collision);
            spiderDatamap.put(id, spider);
            
            timer.new Timer(
                Spider.spawnWebCooldown(),
                0
            ).onCompleted.once(
                () -> spider.activeWebs = true
            );
        }
    }
    
    
    /** Spawn a spell entity. */
    public void spawnSpell()
    {
        GameplayEngine engine       = getWorld().getGEngine();
        Avatar         playerAvatar = avatarDatamap.get(playerEntity.getId());
        TextureRegion  texture      = getGameInstance().getAtlas().findRegion("spell");
        final float    velY         = mobilityDatamap.get(playerEntity.getId()).getVelocityY();
        
        final char SYSFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            SYSFLAG_DRAW
        );
        final char DMFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            DMFLAG_MOBILITY |
            DMFLAG_PROJECTILE
        );
        
        Avatar avatar;
        Mobility mobility;
        Collision collision;
        Projectile projectile;
        
        avatar = new Avatar(texture, 2f);
        avatar.centerToAvatar(playerAvatar);
        
        mobility = new Mobility(
            1000f + Math.max(0f, velY * 0.5f),
            Vector2.Y
        );
        
        collision = new Collision();
        collision.dynamic = true;
        collision.cBox.setPosition(avatar.position);
        collision.cBox.setSize(
            avatar.getWidth(),
            avatar.getHeight()
        );
        
        projectile = new Projectile("spell");
        
        final int id = engine.spawnEntity(SYSFLAGS, DMFLAGS).getId();
        avatarDatamap.put(id, avatar);
        mobilityDatamap.put(id, mobility);
        collisionDatamap.put(id, collision);
        projectileDatamap.put(id, projectile);
    }
    
    
    /** Spawn a web entity. */
    public void spawnWeb(Avatar spiderAvatar)
    {
        GameplayEngine engine = getWorld().getGEngine();
        TextureRegion texture = getGameInstance().getAtlas().findRegion("web");
        Avatar playerAvatar   = avatarDatamap.get(playerEntity.getId());
        
        final char SYSFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            SYSFLAG_DRAW
        );
        final char DMFLAGS = (
            FLAGS_AVATAR    |
            FLAGS_COLLISION |
            DMFLAG_MOBILITY |
            DMFLAG_PROJECTILE
        );
        
        Avatar avatar;
        Mobility mobility;
        Collision collision;
        Projectile projectile;
        
        avatar = new Avatar(texture, 2f);
        avatar.position.set(
            spiderAvatar.getCenter().sub(
                avatar.getSize().scl(0.5f)
            )
        );
        
        mobility = new Mobility(
            MathUtils.random(400, 600),
            playerAvatar.getCenter().sub(avatar.getCenter())
        );
        
        collision = new Collision();
        collision.dynamic = true;
        collision.cBox.setPosition(avatar.position);
        collision.cBox.setSize(
            avatar.getWidth(),
            avatar.getHeight()
        );
        
        projectile = new Projectile("web");
        
        final int id = engine.spawnEntity(SYSFLAGS, DMFLAGS).getId();
        avatarDatamap.put(id, avatar);
        mobilityDatamap.put(id, mobility);
        collisionDatamap.put(id, collision);
        projectileDatamap.put(id, projectile);
    }
    
    
    /**
     * Gameplay logic for when objects hit each other, e.g. spell hit
     * a spider.
     * @param hit
     * @param entities
    */
    private void onGameplayHit(GameplayHit hit, Entity... entities)
    {
        WorldTimer timer = getWorld().getWorldTimer();
        GameplayState state = getWorld().getGState();
        
        boolean hitPlayer = false;
        
        switch (hit)
        {
            case SPIDER_HIT_PLAYER: {
                hitPlayer = true;
                break;
            }
            
            case WEB_HIT_PLAYER: {
                Projectile projectile = projectileDatamap.get(entities[0].getId());
                
                if (projectile.collateral < 1) return;
                projectile.collateral--;
                hitPlayer = true;
                entities[0].destroy();
                break;
            }
            
            case SPELL_HIT_SPIDER: {
                //  Spell
                Projectile projectile = projectileDatamap.get(entities[0].getId());
                
                //  Spider
                Mobility mobility = mobilityDatamap.get(entities[1].getId());
                Spider spider = spiderDatamap.get(entities[1].getId());
                
                if (spider.isGameplayHit || projectile.collateral < 1) return;
                projectile.collateral--;
                
                entities[0].destroy();
                mobility.setSpeed(0f);
                spider.isGameplayHit = true;
                timer.new Timer(SPIDER_G_HIT_PHASE, 0).onCompleted.once(
                    () -> entities[1].destroy()
                );
                break;
            }
        }
        
        if (hitPlayer && playerComp.protection > 0f) return;
        
        state.updateScore(hit.points);
        
        if (hitPlayer) onHitPlayer();
    }
    
    
    /** Logic upon the player being hit during gameplay. */
    private void onHitPlayer()
    {
        if (playerComp.isGameplayHit) return;
        
        playerComp.protection = PLAYER_SPAWN_PHASE;
        
        WorldTimer timer = getWorld().getWorldTimer();
        GameplayState state = getWorld().getGState();
        GameplayCollisionSolver collSolver = getWorld().getGCollisionSolver();
        
        //  Player components
        Mobility mobility = mobilityDatamap.get(playerEntity.getId());
        
        playerComp.isGameplayHit = true;
        mobility.setSpeed(0f);
        respawnSpiders = false;
        
        state.setPhase(Phase.IDLE);
        collSolver.setSolverEnabled(false);
        
        //  Game Over?
        if (state.loseLife() < 1)
        {
            timer.new Timer(PLAYER_G_HIT_PHASE, 0).onCompleted.once(
                () -> {
                    state.setPhase(Phase.GAME_OVER);
                    playerEntity.destroy();
                }
            );
            timer.new Timer(PLAYER_G_HIT_PHASE, 0).onCompleted.once(
                () -> {
                    timer.new Timer(
                        (spiderDatamap.size > 0) ? GAME_OVER_PHASE : 0.2f,
                        0
                    ).onCompleted.once(
                        () -> getGameInstance().goToMainMenuWorld()
                    );
                }
            );
        }
        else
        {
            timer.new Timer(PLAYER_SPAWN_DELAY, 0).onCompleted.once(
                () -> {
                    respawnSpiders = true;
                    state.setPhase(Phase.ROUND);
                    collSolver.setSolverEnabled(true);
                    playerEntity.destroy();
                    getWorld().getGEngine().eventEntityDestroyed.once(
                        _ -> spawnPlayer()
                    );
                }
            );
        }
    }
    
    
    /**
     * Listens to collision events for gameplay logic.
     * @param event
    */
    private void onCollision(EventCollision event)
    {
        Projectile projectile = projectileDatamap.get(event.entity.getId());
        
        final boolean hasWeb = (
            projectile != null && "web".equals(projectile.name)
        );
        
        final boolean hasSpell = (
            projectile != null && "spell".equals(projectile.name)
        );
        
        final boolean hasPlayer = (
            playerDatamap.containsKey(event.otherEntity.getId())
        );
        
        final boolean hasSpider = (
            spiderDatamap.containsKey(event.entity.getId())
            ||
            spiderDatamap.containsKey(event.otherEntity.getId())
        );
        
        if (hasWeb && hasPlayer)         onGameplayHit(GameplayHit.WEB_HIT_PLAYER, event.entity);
        else if (hasSpider && hasPlayer) onGameplayHit(GameplayHit.SPIDER_HIT_PLAYER);
        else if (hasSpell && hasSpider)  onGameplayHit(GameplayHit.SPELL_HIT_SPIDER, event.entity, event.otherEntity);
    }
    
    
    /** Manual drawing. */
    public void drawExternal()
    {
        if (!getWorld().getGState().isPaused()) return;
        
        BitmapFont regularFont = getGameInstance().getGameText().regular;
        
        regularFont.draw(
            getGameInstance().getBatch(),
            subtitlePaused,
            subtitlePos.x,
            subtitlePos.y
        );
    }
    
    
    /** Gameplay hit type. */
    private static enum GameplayHit
    {
        SPELL_HIT_SPIDER  (50),
        SPIDER_HIT_PLAYER (-5),
        WEB_HIT_PLAYER    (-20);
        
        public final int points;
        
        private GameplayHit(int points)
        {
            this.points = points;
        }
    }
}
