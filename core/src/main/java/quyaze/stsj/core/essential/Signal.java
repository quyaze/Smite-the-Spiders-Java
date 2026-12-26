package quyaze.stsj.core.essential;

import quyaze.stsj.core.essential.Utility.Ring;

/**
 * Enables Signaling behavior with {@link Connection Connections}.
 * Does not require an argument to be passed, unlike {@link Event}.
 * <p></p>
 * Signals are deferred. It is up to an owning class to process the
 * deferred {@link Callback Callbacks} with {@link #release()}.
*/
public class Signal extends Ring
{
    /*  Fields  */
    private int releases;
    
    
    /** New Signal. */
    public Signal() {}
    
    
    /** Fire the Signal. */
    public void fire()
    {
        releases++;
    }
    
    
    /**
     * Release all pending {@link #fire()} calls. Useful for deferred
     * events.
    */
    public void release()
    {
        while (releases > 0)
        {
            Ring connection = next;
            while (connection != this)
            {
                Connection currConn = (Connection) connection;
                connection = connection.next;
                if (currConn.once) currConn.disconnect();
                currConn.callback.fire();
            }
            releases--;
        }
    }
    
    
    /**
     * Connect to the Signal.
     * @param callback
     * @return Binded {@link Connection}
    */
    public Connection connect(Callback callback)
    {
        return connect(callback, false);
    }
    
    
    /**
     * Connect and listen to the Signal only once.
     * <p></p>
     * After the Signal fires, the Connection will be ignored.
     * @param callback
     * @return Binded {@link Connection}
    */
    public Connection once(Callback callback)
    {
        return connect(callback, true);
    }
    
    
    /**
     * Bind a new {@link Connection} to the Signal.
     * @param callback - callback for the Signal to dispatch upon firing
     * @param once - for {@link Connection#once}
     * @return Binded {@link Connection}
    */
    public Connection connect(Callback callback, boolean once)
    {
        Connection connection = new Connection(callback, once);
        connect(connection);
        return connection;
    }
    
    
    /**
     * Add a {@code connection} to the Signal.
     * @param connection
    */
    public void connect(Connection connection)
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
     * Dispatchable for owning Signal when fired.
    */
    @FunctionalInterface
    public static interface Callback
    {
        public void fire();
    }
    
    
    /**
     * Represents an individual bind to a {@link Signal}.
    */
    public static class Connection extends Ring
    {
        /*  Fields  */
        private Callback callback;
        
        /** If true, disconnect after owning {@link Signal#fire()} */
        public boolean once;
        
        
        /** Unbind from the owning {@link Signal}. */
        public void disconnect()
        {
            prev.next = next;
            next.prev = prev;
            prev = this;
            next = this;
        }
        
        
                private Connection(Callback callback, boolean once)
        {
            this.callback = callback;
            this.once = once;
        }
    }
}
