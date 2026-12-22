package quyaze.stsj;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.essential.GameText;
import quyaze.stsj.core.essential.World;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.core.worlds.MainMenuWorld;

/**
 * The class definition and game of Smite the Spiders.
*/
final public class SmiteTheSpiders implements ApplicationListener
{
    /*  Fields  */
    static private boolean lock;
    
    private SpriteBatch batch;
    private ScreenViewport viewport;
    private TextureAtlas atlas;
    private Music music;
    private GameText gameText;
    
    private MainMenuWorld mainMenuWorld;
    private GameplayWorld gameplayWorld;
    private World world;
    
    
    /*  Constructor  */
    
    /** New game instance. */
    public SmiteTheSpiders()
    {
        if (lock)
        {
            throw new IllegalStateException("attempt to create another game instance");
        }
        lock = true;
        
        mainMenuWorld = new MainMenuWorld();
        gameplayWorld = new GameplayWorld();
        world = mainMenuWorld;
    }
    
    
    /*  Create  */
    @Override
    public void create()
    {
        batch = new SpriteBatch();
        viewport = new ScreenViewport();
        atlas = new TextureAtlas(
            Gdx.files.internal("packed/packed.atlas"),
            Gdx.files.internal("packed")
        );
        music = Gdx.audio.newMusic(Gdx.files.internal("audio/Lord of the Land.mp3"));
        gameText = new GameText();
        
        mainMenuWorld.setGameInstance(this);
        gameplayWorld.setGameInstance(this);
        
        music.setLooping(true);
        music.play();
        
        world.show();
        world.resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }
    
    
    /*  Render  */
    @Override
    public void render()
    {
        final float dS = Gdx.graphics.getDeltaTime();
        
        world.render(dS);
    }
    
    
    /*  Resize  */
    @Override
    public void resize(int width, int height)
    {
        if (width * height == 0) return;
        
        world.resize(width, height);
    }
    
    
    /*  Pause  */
    @Override
    public void pause()
    {
        world.pause();
    }
    
    
    /*  Resume  */
    @Override
    public void resume()
    {
        world.resume();
    }
    
    
    /*  Dispose  */
    @Override
    public void dispose()
    {
        world.hide();
        batch.dispose();
        atlas.dispose();
        music.dispose();
        gameText.dispose();
        mainMenuWorld.dispose();
        gameplayWorld.dispose();
    }
    
    
    /**
     * @return Game's {@link SpriteBatch} for drawing
    */
    public SpriteBatch getBatch()
    {
        return batch;
    }
    
    
    /**
     * @return Game's viewport ({@link ScreenViewport})
    */
    public ScreenViewport getViewport()
    {
        return viewport;
    }
    
    
    /**
     * @return Game's {@link TextureAtlas} for texture lookup
    */
    public TextureAtlas getAtlas()
    {
        return atlas;
    }
    
    
    /**
     * @return Universally played {@link Music}
    */
    public Music getMusic()
    {
        return music;
    }
    
    
    /**
     * @return Game's {@link GameText} utility
    */
    public GameText getGameText()
    {
        return gameText;
    }
    
    
    /**
     * Switch the game to the {@link MainMenuWorld}.
     * @return Successful; was not already in the MainMenuWorld
    */
    public boolean goToMainMenuWorld()
    {
        return goToWorld(mainMenuWorld);
    }
    
    
    /**
     * Switch the game to the {@link GameplayWorld}.
     * @return Successful; was not already in the GameplayWorld
    */
    public boolean goToGameplayWorld()
    {
        return goToWorld(gameplayWorld);
    }
    
    
    /**
     * Switch to the {@code destination} World.
     * @param destination
     * @return Successful; was not already in {@code destination}
    */
    private boolean goToWorld(World destination)
    {
        if (destination == world) return false;
        world.hide();
        destination.show();
        destination.resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        world = destination;
        return true;
    }
}