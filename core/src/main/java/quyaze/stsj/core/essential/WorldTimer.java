package quyaze.stsj.core.essential;

import com.badlogic.gdx.utils.Array;

public class WorldTimer
{
    /*  Fields  */
    private Array<Timer> timers = new Array<>(false, 16);
    private boolean clear;
    
    
    public Timer createTimer()
    {
        Timer timer = new Timer();
        timers.add(timer);
        return timer;
    }
    
    
    public Timer createTimer(float endTime)
    {
        if (!Float.isFinite(endTime) || endTime < 0f)
        {
            throw new IllegalArgumentException("'endTime' is not a positive number");
        }
        Timer timer = new Timer();
        timer.endTime = endTime;
        timers.add(timer);
        return timer;
    }
    
    
    public Timer createTimer(int repeats)
    {
        Timer timer = new Timer();
        timer.repeats = repeats;
        timers.add(timer);
        return timer;
    }
    
    
    public Timer createTimer(float endTime, int repeats)
    {
        if (!Float.isFinite(endTime) || endTime < 0f)
        {
            throw new IllegalArgumentException("'endTime' is not a positive number");
        }
        Timer timer = new Timer();
        timer.endTime = endTime;
        timer.repeats = repeats;
        timers.add(timer);
        return timer;
    }
    
    
    public void tick(float dS)
    {
        for (int i = 0; i < timers.size; i++)
        {
            Timer timer = timers.get(i);
            
            if (timer.paused) continue;
            timer.elapsed += dS;
            while (timer.elapsed >= timer.endTime)
            {
                timer.onCompleted.fire(timer.repeats);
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
            
            if (
                timer.repeats == 0 && timer.elapsed >= timer.endTime
                ||
                clear
            )
            {
                timers.removeIndex(i);
                timer.onPaused.disconnectAll();
                timer.onUnpaused.disconnectAll();
                timer.onCompleted.disconnectAll();
            }
        }
        clear = false;
    }
    
    
    public void clearTimers()
    {
        clear = true;
    }
    
    
    public static class Timer
    {
        /*  Fields  */
        private float elapsed, endTime = 1f;
        private int repeats = -1;
        private boolean paused;
        
        /** */
        public Event<Integer> onCompleted = new Event<>();
        
        /** */
        public Signal onPaused = new Signal();
        
        /** */
        public Signal onUnpaused = new Signal();
        
        
        private Timer() {}
        
        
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
