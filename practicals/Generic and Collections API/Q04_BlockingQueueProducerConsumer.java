import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Q04 - Advanced: BlockingQueue and the Producer-Consumer problem.
 *
 * A BlockingQueue is thread-safe:
 *   put()  WAITS if the queue is full
 *   take() WAITS if the queue is empty
 * So a producer thread and a consumer thread can share it without
 * wait()/notify() or synchronized blocks.
 *
 * Both threads print at the same time, so the order of the lines can
 * change slightly from run to run.
 *
 * @author sandeeprsuthar
 */
public class Q04_BlockingQueueProducerConsumer {

    static final int POISON_PILL = -1;      // special value that tells the consumer to stop

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> buffer = new ArrayBlockingQueue<>(3);   // capacity 3

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    buffer.put(i);                          // blocks when full
                    System.out.println("Produced " + i + "  buffer=" + buffer);
                    Thread.sleep(50);
                }
                buffer.put(POISON_PILL);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    int item = buffer.take();               // blocks when empty
                    if (item == POISON_PILL) break;
                    System.out.println("        Consumed " + item);
                    Thread.sleep(120);                      // slower than the producer
                }
                System.out.println("Consumer finished.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Because the consumer is slower, the buffer fills up and the producer waits.");
    }
}
