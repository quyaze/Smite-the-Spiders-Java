package quyaze.stsj.gameplay;

import quyaze.stsj.core.essential.Event;
import quyaze.stsj.core.essential.Service;
import quyaze.stsj.core.worlds.GameplayWorld;

public class GameplayState extends Service<GameplayWorld>
{
    /*  Fields  */
    private boolean paused = true;
    private int score, lives;
    private Phase phase = Phase.IDLE;
    
    /** Event for pausing or unpausing */
    public Event<Boolean> eventNewPauseState = new Event<>();
    
    /** Event for new gameplay phase */
    public Event<Phase> eventNewPhase        = new Event<>();
    
    
    /** New GameplayState. */
    public GameplayState() {}
    
    
    /*  Create  */
    @Override
    public void create()
    {
        GameplayWorld world = getWorld();
        
        world.subscribe(eventNewPauseState);
        world.subscribe(eventNewPhase);
    }
    
    
    /**
     * @return Game score
    */
    public int getScore()
    {
        return score;
    }
    
    
    /**
     * Add {@code points} to the player score.
     * @param score
     */
    public void updateScore(int points)
    {
        this.score += score;
    }
    
    
    /**
     * Lose a life.
     * @return Amount of lives remaining
    */
    public int loseLife()
    {
        return --lives;
    }
    
    
    /**
     * @return Current gameplay {@link Phase}
    */
    public Phase getPhase()
    {
        return phase;
    }
    
    
    /**
     * @return Is gameplay paused?
    */
    public boolean isPaused()
    {
        return paused;
    }
    
    
    /**
     * @param phase
     * @return Whether the current gameplay phase matches the given {@code phase}
    */
    public boolean isPhase(Phase phase)
    {
        return phase == this.phase;
    }
    
    
    /**
     * Set the pause state of the game.
     * @param paused
     * @return Successful; game was not already paused
    */
    public boolean setGamePaused(boolean paused)
    {
        if (paused == this.paused) return false;
        this.paused = paused;
        eventNewPauseState.fire(this.paused);
        return true;
    }
    
    
    /**
     * Toggle the pause state of the game.
     * @return New paused state
    */
    public boolean toggleGamePaused()
    {
        setGamePaused(!paused);
        return paused;
    }
    
    
    /**
     * Set a new gameplay {@link Phase}.
     * @param phase
     * @return Successful change
    */
    public boolean setPhase(Phase phase)
    {
        /*  Idle and Round are interchangable states
            GameOver can be set at any time
            Cannot set state if GameOver
        */
        switch (phase)
        {
            case IDLE: {
                if (isPhase(Phase.ROUND)) break;
                return false;
            }
            case ROUND: {
                if (isPhase(Phase.IDLE)) break;
                return false;
            }
            default: break;
        }
        this.phase = phase;
        eventNewPhase.fire(phase);
        return true;
    }
    
    
    /** Refresh game statistics. */
    public void newGame()
    {
        phase = Phase.IDLE;
        score = 0;
        lives = 3;
    }
    
    
    /**
     * Represents phases of gameplay.
    */
    public static enum Phase
    {
        IDLE, ROUND, GAME_OVER
    }
}
