import java.util.ArrayList;
import java.util.List;

public class Main {

    static final int P1_PROD_MIN = 10,  P1_PROD_MAX = 30;
    static final int P1_CONS_MIN = 100, P1_CONS_MAX = 200;

    static final int P2_PROD_MIN = 200, P2_PROD_MAX = 400;
    static final int P2_CONS_MIN = 20,  P2_CONS_MAX = 40;

    public static void main(String[] args) throws Exception {
        Buffer buffer = new Buffer();

        Producer producer = new Producer(buffer, P1_PROD_MIN, P1_PROD_MAX);
        producer.start();

        while (buffer.size() < 70) Thread.sleep(20);
        List<Consumer> consumers = new ArrayList<>();
        consumers.add(startConsumer(consumers.size() + 1, buffer, P1_CONS_MIN, P1_CONS_MAX));
        System.out.println("Started Consumer-1 at buffer size " + buffer.size());

        while (true) {
            int before = buffer.size();
            Thread.sleep(3000);                
            int after = buffer.size();

            System.out.println("Buffer before -> after 3s: " + before + " -> " + after +
                    " | consumers=" + consumers.size());

            if (after > before + 5) {          // buffer growing too much, add another consumer
                consumers.add(startConsumer(consumers.size() + 1, buffer, P1_CONS_MIN, P1_CONS_MAX));
            } else {
                break;                          
            }
        }
        System.out.println("\nBalanced with " + consumers.size() + " consumers.");

        producer.minMs = P2_PROD_MIN; producer.maxMs = P2_PROD_MAX;
        for (Consumer c : consumers) { 
            c.minMs = P2_CONS_MIN; 
            c.maxMs = P2_CONS_MAX; 
        }

        long blockedStart = totalBlocked(consumers);
        Thread.sleep(10000); // run 10 seconds
        long blockedEnd = totalBlocked(consumers);

        System.out.printf("Total consumer blocked-wait time in 10s: %.3f seconds%n",
                (blockedEnd - blockedStart) / 1_000_000_000.0);

        System.out.println("Producer sleep range: 200-400ms; consumer sleep range: 20-40ms.");
        System.out.println("More blocking means producer is too slow vs consumers.");

        // shutdown
        producer.running = false;
        for (Consumer c : consumers) {
            c.running = false;
        }
        producer.interrupt();
        buffer.close();
        for (Consumer c : consumers) {
            c.interrupt();
        }
        producer.join();
        for (Consumer c : consumers) {
            c.join();
        }
    }

    static Consumer startConsumer(int num, Buffer buffer, int minMs, int maxMs) {
        Consumer customer = new Consumer("Consumer-" + num, buffer, minMs, maxMs);
        customer.start();
        return customer;
    }

    static long totalBlocked(List<Consumer> consumers) {
        long sum = 0;
        for (Consumer c : consumers) {
            sum += c.blockedNanos;
        }
        return sum;
    }
}