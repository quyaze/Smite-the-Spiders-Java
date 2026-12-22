package quyaze.stsj.gameplay.systems;

import static quyaze.stsj.gameplay.GameplayCore.PLAYER_SPAWN_FADE;
import static quyaze.stsj.gameplay.GameplayCore.PLAYER_SPAWN_STEP;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.architecture.Mobility;
import quyaze.stsj.core.architecture.Player;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine.Entity;

public class PlayerSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private float opacityOverride = 1f;
    private int opacityDirection = -1;
    
    
    /*  Constructor  */
    
    /**  */
    public PlayerSystem() {}
    
    
    @Override
    public void process(Entity entity)
    {
        GameplayCore core = getWorld().getGCore();
        
        Player player = core.playerDatamap.get(entity.getId());
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        Mobility mobility = core.mobilityDatamap.get(entity.getId());
        
        final float dS = Gdx.graphics.getDeltaTime();
        Vector2 movInp = player.movementInput;
        
        player.updateKeymap();
        
        if (player.getSpace() >= 0.2f)
        {
            core.spawnSpell();
        }
        
        //  Gamepad controllers coming soon
        final float inputStrength = movInp.len2();
        float speed = 0f;
        if (inputStrength >= 0.04f) // Deadzone 0.2^2
        {
            float magnitude = (float) Math.sqrt(inputStrength);
            speed = player.maxSpeed * Math.min(magnitude, 1f);
        }
        mobility.setSpeed(speed);
        mobility.setDirection(movInp);
        
        if (player.protection > 0f)
        {
            avatar.opacity = opacityOverride;
            player.protection = Math.max(0f, player.protection - dS);
        }
    }
    
    
    @Override public void preBatch()
    {
        //  Player spawn FX
        final float dS = Gdx.graphics.getDeltaTime();
        
        if (opacityOverride <= PLAYER_SPAWN_FADE) opacityDirection = 1;
        else if (opacityOverride >= 1f) opacityDirection = -1;
        
        opacityOverride = MathUtils.clamp(
            opacityOverride + dS * PLAYER_SPAWN_STEP * opacityDirection,
            PLAYER_SPAWN_FADE,
            1f
        );
    }
    
    
    @Override public void create() {}
    
    
    @Override public void postBatch() {}
}
