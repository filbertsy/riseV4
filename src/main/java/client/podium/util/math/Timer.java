package client.podium.util.math;

public class Timer {
    private long lastTime = 0;

    public boolean hasPassed(long ms) {
        return System.currentTimeMillis() - lastTime >= ms;
    }

    public void reset() {
        lastTime = System.currentTimeMillis();
    }

    public long getElapsed() {
        return System.currentTimeMillis() - lastTime;
    }

    public void setElapsed(long ms) {
        lastTime = System.currentTimeMillis() - ms;
    }
}
