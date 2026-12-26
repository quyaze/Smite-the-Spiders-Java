package quyaze.stsj.gameplay.systems;

import static quyaze.stsj.gameplay.GameplayCore.GAME_OVER_PHASE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayState;
import quyaze.stsj.gameplay.GameplayEngine.Entity;
import quyaze.stsj.gameplay.GameplayState.Phase;

/**
 * {@link System} for drawing and rendering.
*/
public class DrawSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private float gameOverOpacity;
    
    final private static float PAUSED_OPACITY = 0.2f;
    
    
    /** New DrawSystem.  */
    public DrawSystem() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        getWorld().getGState().eventNewPhase.connect(
            phase -> {
                if (phase == Phase.GAME_OVER) gameOverOpacity = 1f;
            }
        );
    }
    
    
    /*  Process  */
    @Override
    public void process(Entity entity)
    {
        GameplayCore core = getWorld().getGCore();
        GameplayState state = getWorld().getGState();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        
        SpriteBatch batch = getGameInstance().getBatch();
        Color color = avatar.color.cpy();
        
        if (Float.isFinite(color.a))
        {
            if (state.isPhase(Phase.GAME_OVER)) color.a = gameOverOpacity;
            else if (state.isPaused()) color.a *= PAUSED_OPACITY;
        }
        
        batch.setColor(color);
        avatar.draw(batch);
        batch.setColor(Color.WHITE);
    }
    
    
    /*  Post Batch  */
    @Override
    public void postBatch()
    {
        getGameInstance().getBatch().end();
    }
    
    
    /*  Pre Batch  */
    @Override
    public void preBatch()
    {
        ScreenViewport viewport = getGameInstance().getViewport();
        SpriteBatch batch = getGameInstance().getBatch();
        
        final float dS = Gdx.graphics.getDeltaTime();
        
        if (gameOverOpacity > 0f)
        {
            gameOverOpacity = Math.max(
                0f,
                gameOverOpacity - dS / GAME_OVER_PHASE
            );
        }
        
        ScreenUtils.clear(Color.BLACK);
        viewport.apply(true);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
    }
}
