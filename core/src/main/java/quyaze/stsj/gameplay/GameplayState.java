package quyaze.stsj.gameplay;

import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.worlds.GameplayWorld;

public class GameplayState extends Service<GameplayWorld>
{
    /*  Fields  */
    private boolean paused = true;
    public int score, lives;
    private Phase phase = Phase.IDLE;
    
    public Event<Boolean> eventNewPauseState = new Event<>();
    public Event<Phase> eventNewPhase        = new Event<>();
    
    
    /*  Constructor  */
    
    public GameplayState() {}
    
    
    @Override
    public void create()
    {
        GameplayWorld world = getWorld();
        
        world.subscribe(eventNewPauseState);
        world.subscribe(eventNewPhase);
    }
    
    
    public Phase getPhase()
    {
        return phase;
    }
    
    
    public boolean isPaused()
    {
        return paused;
    }
    
    
    public boolean isPhase(Phase phase)
    {
        return phase == this.phase;
    }
    
    
    public boolean setGamePaused(boolean paused)
    {
        if (paused == this.paused) return false;
        this.paused = paused;
        eventNewPauseState.fire(this.paused);
        return true;
    }
    
    
    public boolean toggleGamePaused()
    {
        setGamePaused(!paused);
        return paused;
    }
    
    
    public boolean setPhase(Phase phase)
    {
        /*  Idle can only change into Round
            Round can only change into GameOver
            Cannot set state if GameOver
        */     
        switch (this.phase)
        {
            case IDLE: {
                if (phase != Phase.ROUND) return false;
                break;
            }
            case ROUND: {
                if (phase != Phase.GAME_OVER) return false;
                break;
            }
            default: return false;
        }
        this.phase = phase;
        eventNewPhase.fire(phase);
        return true;
    }
    
    
    public void newGame()
    {
        phase = Phase.IDLE;
        score = 0;
        lives = 3;
    }
    
    
    public static enum Phase
    {
        IDLE, ROUND, GAME_OVER
    }
}
