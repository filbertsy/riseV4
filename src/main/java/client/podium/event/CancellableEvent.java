package client.podium.event;

public abstract class CancellableEvent extends Event {
    private boolean cancelled = false;

    public boolean isCancelled()         { return cancelled; }
    public void setCancelled(boolean c)  { this.cancelled = c; }
    public void cancel()                 { this.cancelled = true; }
}
