package quyaze.stsj.gameplay.systems;

import static quyaze.stsj.gameplay.GameplayCore.SPIDER_G_HIT_PHASE;

import com.badlogic.gdx.Gdx;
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
import quyaze.stsj.gameplay.GameplayState.Phase;

/**
 * {@link System} for {@link Spider Spiders}.
*/
public class SpiderSystem extends Service<GameplayWorld> implements System
{
    /*  Fields  */
    private boolean allowActiveWebs;
    private int spiderNo;
    
    final private static float CHANCE = 8f;
    
    
    /** New SpiderSystem */
    public SpiderSystem() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        getWorld().getGState().eventNewPhase.connect(
            phase -> allowActiveWebs = (phase == Phase.ROUND)
        );
    }
    
    
    /*  Process  */
    @Override
    public void process(Entity entity)
    {
        WorldTimer timers = getWorld().getWorldTimer();
        GameplayCore core = getWorld().getGCore();
        
        Avatar avatar = core.avatarDatamap.get(entity.getId());
        Mobility mobility = core.mobilityDatamap.get(entity.getId());
        Spider spider = core.spiderDatamap.get(entity.getId());
        
        final float dS = Gdx.graphics.getDeltaTime();
        
        if (spider.isGameplayHit)
        {
            avatar.color.a = Math.max(
                avatar.color.a - dS / SPIDER_G_HIT_PHASE,
                0f
            );
            avatar.setWidth(avatar.getWidth() - dS / SPIDER_G_HIT_PHASE * 0.75f * avatar.getWidth());
            avatar.setHeight(avatar.getHeight() + dS / SPIDER_G_HIT_PHASE * 0.75f * avatar.getHeight());
            return;
        }
        
        final float dist = avatar.position.dst2(spider.getDestination());
        
        if (dist < 16f)
        {
            spider.newPath(getWorld(), avatar, mobility);
        }
        else
        {
            spider.align(avatar, mobility);
        }
        
        if (spider.activeWebs && allowActiveWebs && MathUtils.randomBoolean(CHANCE * dS / spiderNo))
        {
            timers.new Timer(
                Spider.webCooldown() * spiderNo,
                0
            ).onCompleted.once(
                () -> {
                    if (spider.isGameplayHit) return;
                    spider.activeWebs = true;
                }
            );
            spider.activeWebs = false;
            core.spawnWeb(avatar);
        }
    }
    
    
    /*  Pre Batch  */
    @Override public void preBatch()
    {
        spiderNo = getWorld().getGCore().spiderDatamap.size;
    }
    
    
    /*  Post Batch  */
    @Override public void postBatch() {}
}
