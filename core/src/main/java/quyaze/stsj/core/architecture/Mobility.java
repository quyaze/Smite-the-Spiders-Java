package quyaze.stsj.core.architecture;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Provides movement capabilities.
*/
public class Mobility
{
    /*  Fields  */
    private float angle, speed;
    private Vector2 velocity = new Vector2();
    
    /*  Velocity and speed are in pixels per sceond
        Angle is in radians
        
        Velocity is an xy-coordinate vector that represents speed as the
        magnitude. It is used for character direction.
        
        By default, characters move both x and y pixels by speed * time
        (equals distance and where time is frame time - deltaSeconds).
        This allows characters to move faster diagonally across the
        screen than in a straight x- or y-direction.
        
        Velocity is calculated from angles and scaled by speed. When
        used with Avatar.position, they will move in a linear speed in
        any direction.
        
        Velocity and speed coexist.
    */
    
    
    /*  Constructors  */
    
    /** An idle Mobility. */
    public Mobility() {}
    
    
    /** Set the speed, going right. */
    public Mobility(float speed)
    {
        this.speed = speed;
        applyDirection();
    }
    
    
    /** Set the speed and relative direction. */
    public Mobility(float speed, Vector2 relative)
    {
        this.speed = speed;
        setDirection(relative);
    }
    
    
    /** Set the speed and relative direction. */
    public Mobility(float speed, float relativeX, float relativeY)
    {
        this.speed = speed;
        setDirection(relativeX, relativeY);
    }
    
    
    /** Set the speed and an angle of direction in degrees. */
    public Mobility(float speed, float angleDeg)
    {
        this.speed = speed;
        angle = angleDeg * MathUtils.degreesToRadians;
        applyDirection();
    }
    
    
    /**
     * @return A copy of the velocity
    */
    public Vector2 getVelocity()
    {
        return velocity.cpy();
    }
    
    
    /**
     * @return x-velocity
    */
    public float getVelocityX()
    {
        return velocity.x;
    }
    
    
    /**
     * @return y-velocity
    */
    public float getVelocityY()
    {
        return velocity.y;
    }
    
    
    /**
     * @return Magnitudinal velocity
    */
    public float getSpeed()
    {
        return speed;
    }
    
    
    /** Set speed. */
    public void setSpeed(float speed)
    {
        if (!Float.isFinite(speed)) return;
        this.speed = Math.abs(speed);
        if (speed < 0f) angle -= MathUtils.PI * Math.signum(angle);
        applyDirection();
    }
    
    
    /** Set relative direction. */
    public void setDirection(Vector2 vecDir)
    {
        angle = MathUtils.atan2(vecDir.y, vecDir.x);
        applyDirection();
    }
    
    
    /** Set relative direction. */
    public void setDirection(float dirX, float dirY)
    {
        angle = MathUtils.atan2(dirY, dirX);
        applyDirection();
    }
    
    
    /** Apply direction with angle and speed. */
    private void applyDirection()
    {
        velocity.set(MathUtils.cos(angle), MathUtils.sin(angle)).scl(speed);
    }
}
