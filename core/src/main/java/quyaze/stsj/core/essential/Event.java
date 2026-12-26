package quyaze.stsj.core.essential;

import quyaze.stsj.core.essential.Utility.Ring;

/**
 * Enables event behavior with {@link Connection Connections}.
 * Allows an argument to pass when {@link #fire(Object) firing}.
 * <p></p>
 * Events are deferred. It is up to an owning class to process the
 * deferred {@link Callback Callbacks} with {@link #release()}.
*/
public class Event<T> extends Ring
{
    /*  Fields  */
    private Argument<T> headArg, tailArg;
    
    
    /** New Event. */
    public Event() {}
    
    
    /**
     * Fire the event with the {@code argument}.
     * @param argument
    */
    public void fire(T argument)
    {
        Argument<T> newArg = new Argument<>(argument);
        if (headArg == null) headArg = newArg;
        else tailArg.next = newArg;
        tailArg = newArg;
    }
    
    
    /**
     * Release all pending {@link #fire(Object)} calls. Useful for
     * deferred events.
    */
    @SuppressWarnings("unchecked")
    public void release()
    {
        tailArg = null;
        while (headArg != null)
        {
            Argument<T> currArg = headArg;
            headArg = headArg.next;
            
            Ring connection = next;
            while (connection != this)
            {
                Connection<T> currConn = (Connection<T>) connection;
                connection = connection.next;
                if (currConn.once) currConn.disconnect();
                currConn.callback.fire(currArg.arg);
            }
        }
    }
    
    
    /**
     * Connect to the event with a {@code callback}.
     * @param callback
     * @return Binded {@link Connection}
    */
    public Connection<T> connect(Callback<T> callback)
    {
        return connect(callback, false);
    }
    
    
    /**
     * Connect and listen to the event only once.
     * <p></p>
     * After the event fires, the Connection will be ignored.
     * @param callback
     * @return Binded {@link Connection}
    */
    public Connection<T> once(Callback<T> callback)
    {
        return connect(callback, true);
    }
    
    
    /**
     * Bind a new {@link Connection} to the event.
     * @param callback - dispatched lambda when the Connection is fired
     * @param once - for {@link Connection#once}
     * @return Binded {@link Connection}
    */
    public Connection<T> connect(Callback<T> callback, boolean once)
    {
        Connection<T> connection = new Connection<>(callback, once);
        connect(connection);
        return connection;
    }
    
    
    /**
     * Add a {@code connection} to the Event.
     * @param connection
    */
    public void connect(Connection<T> connection)
    {
        connection.next = this;
        connection.prev = prev;
        prev.next = connection;
        prev = connection;
    }
    
    
    /** Unbind all {@link Connection Connections}. */
    public void disconnectAll()
    {
        next = prev = this;
    }
    
    
    /**
     * Used to formalize dispatching when the owning Event
     * {@link Event#fire(Object) fires}.
    */
    @FunctionalInterface
    public static interface Callback<T>
    {
        public void fire(T arg);
    }
    
    
    /**
     * Represents an individual bind to a {@link Event}.
    */
    public static class Connection<T> extends Ring
    {
        /*  Fields  */
        private Callback<T> callback;
        
        /**
         * If true, disconnect after the owning Event
         * {@link Event#fire(Object) fires}
        */
        public boolean once;
        
        
                private Connection(Callback<T> callback, boolean once)
        {
            this.callback = callback;
            this.once = once;
        }
        
        
        /** Unbind from the owning {@link Event}. */
        public void disconnect()
        {
            prev.next = next;
            next.prev = prev;
            prev = this;
            next = this;
        }
    }
    
    
    /*  Argument  */
    private static class Argument<T>
    {
        private T arg;
        private Argument<T> next;
        private Argument(T arg) { this.arg = arg; }
    }
}
