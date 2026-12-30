// Task 4: Producer-Consumer using synchronized, wait() and notify()
import java.util.LinkedList;
import java.util.Queue;

class OrderBuffer {
    private final Queue<Integer> orders = new LinkedList<>();
    private final int limit = 2;

    // Producer adds an order
    synchronized void addOrder(int order) throws InterruptedException {
        while (orders.size() == limit) {
            System.out.println("Buffer full! Producer is waiting...");
            wait();                      // releases the lock and waits
        }
        orders.add(order);
        System.out.println("Produced order " + order + "  " + orders);
        notify();                        // wakes up the consumer
    }

    // Consumer removes an order
    synchronized void takeOrder() throws InterruptedException {
        while (orders.isEmpty()) {
            System.out.println("Buffer empty! Consumer is waiting...");
            wait();
        }
        int order = orders.remove();
        System.out.println("Consumed order " + order + "  " + orders);
        notify();                        // wakes up the producer
    }
}

class Producer extends Thread {
    OrderBuffer buffer;

    Producer(OrderBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {
        try {
            Thread.sleep(300);           // consumer arrives first and waits
            for (int i = 1; i <= 5; i++) {
                buffer.addOrder(i);
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            System.out.println(e);
        }
    }
}

class Consumer extends Thread {
    OrderBuffer buffer;

    Consumer(OrderBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {
                buffer.takeOrder();
                Thread.sleep(450);       // consumer is slower than producer
            }
        } catch (InterruptedException e) {
            System.out.println(e);
        }
    }
}

public class ProducerConsumer {
    public static void main(String[] args) throws InterruptedException {
        OrderBuffer buffer = new OrderBuffer();
        Producer producer = new Producer(buffer);
        Consumer consumer = new Consumer(buffer);

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("All orders completed.");
    }
}
