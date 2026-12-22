package quyaze.stsj.core.architecture;

import com.badlogic.gdx.math.Rectangle;

/**
 * Represents basic collision.
*/
public class Collision
{
    /** Collision box */
    public Rectangle cBox = new Rectangle();
    
    /** Describes the Collision to be moveable  */
    public boolean dynamic;
    
    /** Describes the Collision to change in size */
    public boolean resizable;
    
    /** Collision should be skipped during collision solving */
    public boolean skipSolving;
    
    
    /** New collision. */
    public Collision() {}
}
