package quyaze.stsj.core.worlds;

import com.badlogic.gdx.utils.Array;

import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Signal;
import quyaze.stsj.core.essential.World;
import quyaze.stsj.core.essential.WorldTimer;
import quyaze.stsj.mainMenu.MainMenuCore;

/**
 * {@link World} for the main menu.
*/
public class MainMenuWorld extends World
{
    /*  Fields  */
    private MainMenuCore core;
    
    
    /** New GameplayWorld. */
    public MainMenuWorld()
    {
        worldTimer = new WorldTimer();
        
        core = new MainMenuCore();
    }
    
    
    /*  Create  */
    @Override
    public void create()
    {
        core.setWorld(this);
    }
    
    
    /*  Render  */
    @Override
    public void render(float dS)
    {
        core.render(dS);
        
        worldTimer.render(dS);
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
    }
    
    
    /*  CrShoweate  */
    @Override
    public void show()
    {
        core.show();
    }
    
    
    /*  Hide  */
    @Override public void hide() {}
    
    
    /*  Create  */
    @Override public void resume() {}
    
    
    /*  Pause  */
    @Override public void pause() {}
    
    
    /*  Dispose  */
    @Override public void dispose() {}
}
