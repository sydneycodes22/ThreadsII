import java.util.Random;

public class Producer extends Thread {
    private final Buffer buffer;
    private final Random rnd = new Random();

    public volatile int minMs, maxMs;   
    public volatile boolean running = true;
    private long id = 0;

    public Producer(Buffer buffer, int minMs, int maxMs) {
        this.buffer = buffer;
        this.minMs = minMs;
        this.maxMs = maxMs;
        setName("Producer");
    }

    @Override public void run() {
        while (running) {
            try {
                Thread.sleep(randSleep());
                buffer.insertPkt(new Packet("pkt-" + (++id)));
            } catch (InterruptedException ignored) {}
        }
    }

    private int randSleep() {
        int span = Math.max(1, maxMs - minMs + 1);
        return minMs + rnd.nextInt(span);
    }
}