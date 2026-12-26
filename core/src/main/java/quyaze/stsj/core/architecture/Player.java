package quyaze.stsj.core.architecture;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;

/** Represents a player character. */
public class Player
{
    /*  Fields  */
    private boolean[] keymap = new boolean[5];
    
    /** Movement input mapping */
    public Vector2 movementInput = new Vector2();
    
    /* Misc */
    public float protection, maxSpeed = 600f;
    public boolean isGameplayHit;
    
    
    /** New Player. */
    public Player() {}
    
    
    /**
     * Get move-up value.
     * @return
    */
    public float getMoveUp()
    {
        return keymap[0] ? 1f : 0f;
    }
    
    
    /**
     * Get move-right value.
     * @return
    */
    public float getMoveRight()
    {
        return keymap[1] ? 1f : 0f;
    }
    
    
    /**
     * Get move-down value.
     * @return
    */
    public float getMoveDown()
    {
        return keymap[2] ? 1f : 0f;
    }
    
    
    /**
     * Get move-left value.
     * @return
    */
    public float getMoveLeft()
    {
        return keymap[3] ? 1f : 0f;
    }
    
    
    /**
     * Get spacebar value.
     * @return
    */
    public float getSpace()
    {
        return keymap[4] ? 1f : 0f;
    }
    
    
    /** Update keymap input. */
    public void updateKeymap()
    {
        /*  Keymap:
            
            [0] Move up
            [1] Move right
            [2] Move down
            [3] Move left
            [4] Cast spell
        */
       
        
        keymap[0] = (
            Gdx.input.isKeyPressed(Input.Keys.W) ||
            Gdx.input.isKeyPressed(Input.Keys.UP) ||
            Gdx.input.isKeyPressed(Input.Keys.NUMPAD_8)
        );
        
        keymap[1] = (
            Gdx.input.isKeyPressed(Input.Keys.D) ||
            Gdx.input.isKeyPressed(Input.Keys.RIGHT) ||
            Gdx.input.isKeyPressed(Input.Keys.NUMPAD_6)
        );
        
        keymap[2] = (
            Gdx.input.isKeyPressed(Input.Keys.S) ||
            Gdx.input.isKeyPressed(Input.Keys.DOWN) ||
            Gdx.input.isKeyPressed(Input.Keys.NUMPAD_2)
        );
        
        keymap[3] = (
            Gdx.input.isKeyPressed(Input.Keys.A) ||
            Gdx.input.isKeyPressed(Input.Keys.LEFT) ||
            Gdx.input.isKeyPressed(Input.Keys.NUMPAD_4)
        );
        
        keymap[4] = Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
        
        movementInput.setZero();
        if (keymap[0]) movementInput.y += 1f;
        if (keymap[1]) movementInput.x += 1f;
        if (keymap[2]) movementInput.y -= 1f;
        if (keymap[3]) movementInput.x -= 1f;
    }
}
