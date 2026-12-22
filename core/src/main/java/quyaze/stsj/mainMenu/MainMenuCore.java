package quyaze.stsj.mainMenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import quyaze.stsj.SmiteTheSpiders;
import quyaze.stsj.core.architecture.Avatar;
import quyaze.stsj.core.essential.GameText;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.essential.WorldTimer.Timer;
import quyaze.stsj.core.worlds.MainMenuWorld;

public class MainMenuCore extends Service<MainMenuWorld>
{
    /*  Fields  */
    private GlyphLayout subtitle;
    private boolean enableInput;
    private Avatar backgroundAvatar;
    private Avatar titleAvatar;
    private Vector2 subtitlePosition = new Vector2();
    private Timer timerInput;
    
    
    public MainMenuCore() {}
    
    
    @Override
    public void create()
    {
        TextureAtlas atlas = getGameInstance().getAtlas();
        GameText gameText = getGameInstance().getGameText();
        TextureRegion textureBg = atlas.findRegion("bg");
        TextureRegion textureTitle = atlas.findRegion("title");
        
        subtitle = gameText.generateGlyphRegular("Click anywhere to play.");
        backgroundAvatar = new Avatar(textureBg);
        titleAvatar = new Avatar(textureTitle, 2f);
    }
    
    
    public void render(float dS)
    {
        if (!input()) return;
        logic(dS);
        draw();
    }
    
    
    public void show()
    {
        timerInput = getWorld().getWorldTimer().createTimer(1f, 0);
        
        timerInput.onCompleted.once(
            event -> {
                enableInput = true;
            }
        );
        enableInput = false;
        titleAvatar.opacity = 0f;
    }
    
    
    public void resize(int width, int height)
    {
        backgroundAvatar.setScale(
            Avatar.scaleToWorld(getWorld(), backgroundAvatar)
        );
        titleAvatar.setScale(2f);
        titleAvatar.position.set(
            width - titleAvatar.getWidth(),
            height - titleAvatar.getHeight()
        ).scl(0.5f);
        subtitlePosition.set(
            (width - subtitle.width) * 0.5f,
            height * 0.35f - subtitle.height * 0.5f
        );
    }
    
    
    private boolean input()
    {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
        {
            Gdx.app.exit();
            return false;
        }
        if (enableInput && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))
        {
            getGameInstance().goToGameplayWorld();
            return false;
        }
        return true;
    }
    
    
    private void logic(float dS)
    {
        //  "Smite the Spiders" fade-in
        final float opacity = titleAvatar.opacity;
        if (opacity < 1f)
        {
            titleAvatar.opacity = Math.min(
                opacity + dS * 1.25f,
                1f
            );
        }
    }
    
    
    private void draw()
    {
        SmiteTheSpiders gameInst = getGameInstance();
        SpriteBatch batch = gameInst.getBatch();
        ScreenViewport viewport = gameInst.getViewport();
        BitmapFont regularFont = gameInst.getGameText().regular;
        
        ScreenUtils.clear(Color.BLACK);
        viewport.apply(true);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        
        backgroundAvatar.draw(batch);
        batch.setColor(1f, 1f, 1f, titleAvatar.opacity);
        titleAvatar.draw(batch);
        batch.setColor(Color.WHITE);
        if (enableInput)
        {
            regularFont.draw(
                batch,
                subtitle,
                subtitlePosition.x,
                subtitlePosition.y
            );
        }
        
        batch.end();
    }
}
