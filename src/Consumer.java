import java.util.Random;

public class Consumer extends Thread {
    private final Buffer buffer;
    private final Random rnd = new Random();

    public volatile int minMs, maxMs; 
    public volatile boolean running = true;

    public long blockedNanos = 0;      

    public Consumer(String name, Buffer buffer, int minMs, int maxMs) {
        this.buffer = buffer;
        this.minMs = minMs;
        this.maxMs = maxMs;
        setName(name);
    }

    @Override public void run() {
        while (running) {
            try {
                Packet packet = buffer.removePkt(this);
                if (packet == null) return; 
                Thread.sleep(randSleep()); 
            } catch (InterruptedException ignored) {}
        }
    }

    private int randSleep() {
        int span = Math.max(1, maxMs - minMs + 1);
        return minMs + rnd.nextInt(span);
    }
}