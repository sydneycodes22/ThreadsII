import java.util.LinkedList;

public class Buffer {
    private final LinkedList<Packet> list = new LinkedList<>();
    private boolean closed = false;

    public synchronized int size() { return list.size(); }

    public synchronized void insertPkt(Packet packet) {
        if (closed) return;
        list.addLast(packet);
        notifyAll();
    }

    public synchronized Packet removePkt(Consumer customer) throws InterruptedException {
        while (!closed && list.isEmpty()) {
            long t0 = System.nanoTime();
            wait();
            customer.blockedNanos += (System.nanoTime() - t0);
        }
        if (closed && list.isEmpty()) {
            return null;
        }

        Packet packet = list.removeFirst();
        notifyAll();
        return packet;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}