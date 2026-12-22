package quyaze.stsj.gameplay.systems;

import static quyaze.stsj.gameplay.GameplayCore.GAME_OVER_PHASE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.essential.WorldTimer.Timer;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine.Entity;
import quyaze.stsj.gameplay.GameplayState.Phase;

public class DrawSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private boolean isGameOver;
    private float opacityOverride;
    
    
    /*  Constructor  */
    
    /**  */
    public DrawSystem() {}
    
    
    @Override
    public void create()
    {
        getWorld().getGState().eventNewPhase.connect(
            phase -> {
                if (phase != Phase.GAME_OVER) return;
                
                Timer timer = getWorld().getWorldTimer().createTimer(
                    GAME_OVER_PHASE,
                    0
                );
                timer.onCompleted.once(
                    _ -> {
                        isGameOver = false;
                    }
                );
                isGameOver = true;
                opacityOverride = 1f;
            }
        );
    }
    
    
    @Override
    public void process(Entity entity)
    {
        GameplayCore core = getWorld().getGCore();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        
        SpriteBatch batch = getGameInstance().getBatch();
        float opacity = avatar.opacity;
        
        if (!Float.isInfinite(opacity))
        {
            if (getWorld().getGState().isPaused())
            {
                opacity *= 0.2f;
            }
            else if (isGameOver)
            {
                opacity = opacityOverride;
            }
        }
        
        opacity = MathUtils.clamp(opacity, 0f, 1f);
        
        batch.setColor(1f, 1f, 1f, opacity);
        avatar.draw(batch);
        batch.setColor(Color.WHITE);
    }
    
    
    @Override
    public void postBatch()
    {
        getGameInstance().getBatch().end();
    }
    
    
    @Override
    public void preBatch()
    {
        ScreenViewport viewport = getGameInstance().getViewport();
        SpriteBatch batch = getGameInstance().getBatch();
        final float dS = Gdx.graphics.getDeltaTime();
        
        ScreenUtils.clear(Color.BLACK);
        viewport.apply(true);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        
        //  Game over fade-out
        if (isGameOver && opacityOverride > 0f)
        {
            opacityOverride = Math.max(
                opacityOverride - dS / GAME_OVER_PHASE,
                0f
            );
        }
    }
}
