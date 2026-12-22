package quyaze.stsj.core.essential;

import com.badlogic.gdx.utils.IntMap;

public class Utility
{
    public static void move(IntMap<Object> intMap, int oldKey, int newKey)
    {
        intMap.put(newKey, intMap.remove(oldKey));
    }
    
    
    /* For use in Event & Signal only */
    public static class Ring { public Ring next = this, prev = this; }
    
    
    private Utility() {}
}
