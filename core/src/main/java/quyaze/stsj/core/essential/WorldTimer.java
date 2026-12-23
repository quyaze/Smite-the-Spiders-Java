package quyaze.stsj.core.essential;

import com.badlogic.gdx.utils.Array;

/** */
public class WorldTimer
{
    /*  Fields  */
    private Array<Timer> timers = new Array<>(false, 16);
    private boolean clear;
    
    
    /*  Constuctor  */
    public WorldTimer() {}
    
    
    public void render(float dS)
    {
        for (int i = 0; i < timers.size; i++)
        {
            Timer timer = timers.get(i);
            
            if (timer.paused) continue;
            timer.elapsed += dS;
            while (timer.elapsed >= timer.endTime)
            {
                timer.onCompleted.fire();
                if (timer.repeats == 0) break;
                else timer.elapsed -= timer.endTime;
                if (timer.repeats > 0) timer.repeats--;
            }
        }
        for (int i = timers.size - 1; i >= 0; i--)
        {
            Timer timer = timers.get(i);
            
            timer.onPaused.release();
            timer.onUnpaused.release();
            timer.onCompleted.release();
            
            if (clear)
            {
                timers.clear();
                break;
            }
            
            if (timer.repeats == 0 && timer.elapsed >= timer.endTime)
            {
                timers.removeIndex(i);
                timer.onPaused.disconnectAll();
                timer.onUnpaused.disconnectAll();
                timer.onCompleted.disconnectAll();
            }
        }
        clear = false;
    }
    
    
    public void clear()
    {
        clear = true;
    }
    
    
    public class Timer
    {
        /*  Fields  */
        private float elapsed, endTime = 1f;
        private int repeats = -1;
        private boolean paused;
        
        /** */
        public Signal onCompleted = new Signal();
        
        /** */
        public Signal onPaused = new Signal();
        
        /** */
        public Signal onUnpaused = new Signal();
        
        
        /*  Constructor  */
        
        
        public Timer()
        {
            timers.add(this);
        }
        
        
        public Timer(float endTime)
        {
            if (!Float.isFinite(endTime) || endTime < 0f)
            {
                throw new IllegalArgumentException("'endTime' is not a positive number");
            }
            this();
            this.endTime = endTime;
        }
        
        
        public Timer(int repeats)
        {
            this();
            this.repeats = Math.max(-1, repeats);
        }
        
        
        public Timer(float endTime, int repeats)
        {
            if (!Float.isFinite(endTime) || endTime < 0f)
            {
                throw new IllegalArgumentException("'endTime' is not a positive number");
            }
            this();
            this.endTime = endTime;
            this.repeats = Math.max(-1, repeats);
        }
        
        
        public float getElapsed()
        {
            return elapsed;
        }
        
        
        public float getTimeRemaining()
        {
            return endTime - elapsed;
        }
        
        
        public int getRepeatsLeft()
        {
            return repeats;
        }
        
        
        public boolean isPaused()
        {
            return paused;
        }
        
        
        public boolean pause()
        {
            if (paused) return false;
            paused = true;
            onPaused.fire();
            return true;
        }
        
        
        public boolean unpause()
        {
            if (!paused) return false;
            paused = false;
            onUnpaused.fire();
            return true;
        }
    }
}
