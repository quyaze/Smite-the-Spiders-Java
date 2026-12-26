package quyaze.stsj.core.architecture;

/** Represents a projectile. */
public class Projectile
{
    /*  Fields  */
    
    /** Counter for how many collisions the projectile can take */
    public int collateral = 1;
    
    /**  Name of the projectile  */
    public String name;
    
    
    /** New projectile with a {@code name}. */
    public Projectile(String name)
    {
        this.name = name;
    }
}
