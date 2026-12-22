package quyaze.stsj.core.worlds;

import quyaze.stsj.core.essential.World;
import quyaze.stsj.core.essential.WorldTimer;
import quyaze.stsj.mainMenu.MainMenuCore;

public class MainMenuWorld extends World
{
    /*  Fields  */
    private MainMenuCore core;
    
    
    /*  Constructor  */
    
    /** New GameplayWorld. */
    public MainMenuWorld()
    {
        worldTimer = new WorldTimer();
        
        core = new MainMenuCore();
    }
    
    
    @Override
    public void create()
    {
        core.setWorld(this);
    }
    
    
    @Override
    public void render(float dS)
    {
        worldTimer.tick(dS);
        core.render(dS);
    }
    
    
    @Override
    public void resize(int width, int height)
    {
        getGameInstance().getViewport().update(width, height, true);
        core.resize(width, height);
    }
    
    
    @Override
    public void show()
    {
        core.show();
    }
    
    
    @Override
    public void hide() {}
    
    
    @Override
    public void resume() {}
    
    
    @Override
    public void pause() {}
    
    
    @Override
    public void dispose() {}
}
