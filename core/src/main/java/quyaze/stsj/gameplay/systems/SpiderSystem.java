package quyaze.stsj.gameplay.systems;

import com.badlogic.gdx.math.MathUtils;

import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.architecture.Mobility;
import quyaze.stsj.core.architecture.Spider;
import quyaze.stsj.core.essential.WorldTimer;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.System;
import quyaze.stsj.core.worlds.GameplayWorld;
import quyaze.stsj.gameplay.GameplayCore;
import quyaze.stsj.gameplay.GameplayEngine.Entity;

public class SpiderSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private boolean allowActiveWebs;
    private int spiderNo;
    
    final private static float CHANCE = 8 * 1 / 60f;
    
    
    /*  Constructor  */
    
    public SpiderSystem() {}
    
    
    @Override public void create()
    {
        getWorld().getGState().eventNewPhase.connect(
            phase -> {
                switch (phase)
                {
                    case ROUND: {
                        allowActiveWebs = true;
                        break;
                    }
                    case GAME_OVER: {
                        allowActiveWebs = false;
                        break;
                    }
                    default: break;
                }
            }
        );
    }
    
    
    @Override
    public void process(Entity entity)
    {
        WorldTimer timers = getWorld().getWorldTimer();
        GameplayCore core = getWorld().getGCore();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        Mobility mobility = core.mobilityDatamap.get(entity.getId());
        Spider spider = core.spiderDatamap.get(entity.getId());
        
        final float dist = avatar.position.dst2(spider.getDestination());
        
        if (dist < 16f)
        {
            spider.newPath(getWorld(), avatar, mobility);
        }
        
        spider.align(avatar, mobility);
        
        if (spider.activeWebs && allowActiveWebs && MathUtils.randomBoolean(CHANCE / spiderNo))
        {
            timers.createTimer(
                Spider.webCooldown() * spiderNo,
                0
            ).onCompleted.once(
                event -> spider.activeWebs = true
            );
            spider.activeWebs = false;
            core.spawnWeb(avatar);
        }
    }
    
    
    @Override public void preBatch()
    {
        spiderNo = getWorld().getGCore().spiderDatamap.size;
    }
    
    
    @Override public void postBatch() {}
}
