package quyaze.stsj.core.essential;

import com.badlogic.gdx.utils.Array;

/**
 * Represents a manager for {@link Timer Timers}. Functions by
 * ticking through the render pass instead of scheduling.
*/
public class WorldTimer
{
    /*  Fields  */
    private Array<Timer> timers = new Array<>(false, 16);
    private boolean clear;
    
    
    /** New WorldTimer. */
    public WorldTimer() {}
    
    
    /**
     * Tick all timers.
     * @param dS
    */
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
    
    
    /** Clear all timers. */
    public void clear()
    {
        clear = true;
    }
    
    
    /**
     * Represents an individual timer.
    */
    public class Timer
    {
        /*  Fields  */
        private float elapsed, endTime = 1f;
        private int repeats = -1;
        private boolean paused;
        
        /** Signal for timer completion */
        public Signal onCompleted = new Signal();
        
        /** Signal for timer paused */
        public Signal onPaused = new Signal();
        
        /** Signal for timer unpaused */
        public Signal onUnpaused = new Signal();
        
        
        /** New timer for 1 second that repeats forever. */
        public Timer()
        {
            timers.add(this);
        }
        
        /**
         * New timer for the duration of {@code endTime} that repeats
         * forever.
         * @param endTime
        */
        public Timer(float endTime)
        {
            if (!Float.isFinite(endTime) || endTime < 0f)
            {
                throw new IllegalArgumentException("'endTime' is not a positive number");
            }
            this();
            this.endTime = endTime;
        }
        
        /**
         * New timer for 1 second that repeats finitely.
         * @param repeats - number of times to reset the timer after completing
        */
        public Timer(int repeats)
        {
            this();
            this.repeats = Math.max(-1, repeats);
        }
        
        
        /**
         * New timer for the duration of {@code endTime} and repeats
         * finitely.
         * @param endTime
         * @param repeats - number of times to reset the timer after completing
        */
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
        
        
        /**
         * @return Timer's elapsed time
        */
        public float getElapsed()
        {
            return elapsed;
        }
        
        
        /**
         * @return Remaining time until timer is completed
        */
        public float getTimeRemaining()
        {
            return endTime - elapsed;
        }
        
        
        /**
         * @return Number of times left to repeat the timer. {@code -1} repeats infinitely
        */
        public int getRepeatsLeft()
        {
            return repeats;
        }
        
        
        /**
         * @return Is timer paused
        */
        public boolean isPaused()
        {
            return paused;
        }
        
        
        /**
         * Pause the timer.
         * @return Timer was not already paused
        */
        public boolean pause()
        {
            if (paused) return false;
            paused = true;
            onPaused.fire();
            return true;
        }
        
        
        /**
         * Unpause the timer.
         * @return Timer was not already unpaused
        */
        public boolean unpause()
        {
            if (!paused) return false;
            paused = false;
            onUnpaused.fire();
            return true;
        }
    }
}
