// Additional Challenge: ReentrantLock and logging of thread actions to a file
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class ActionLog {
    private final PrintWriter file;
    private final DateTimeFormatter format =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    ActionLog(String name) throws IOException {
        file = new PrintWriter(new FileWriter(name), true);
    }

    synchronized void write(String action) {
        String line = LocalTime.now().format(format) + "  "
                + Thread.currentThread().getName() + "  " + action;
        file.println(line);              // save in file
        System.out.println(line);        // show on console
    }

    void close() {
        file.close();
    }
}

class LockBuffer {
    private final Queue<Integer> orders = new LinkedList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();   // producer waits here
    private final Condition notEmpty = lock.newCondition();  // consumer waits here
    private final ActionLog log;

    LockBuffer(ActionLog log) {
        this.log = log;
    }

    void addOrder(int order) throws InterruptedException {
        lock.lock();
        try {
            while (orders.size() == 2) {
                log.write("WAIT (buffer full)");
                notFull.await();         // same as wait()
            }
            orders.add(order);
            log.write("ADD order " + order + ", NOTIFY consumer");
            notEmpty.signal();           // same as notify()
        } finally {
            lock.unlock();               // always release the lock
        }
    }

    void takeOrder() throws InterruptedException {
        lock.lock();
        try {
            while (orders.isEmpty()) {
                log.write("WAIT (buffer empty)");
                notEmpty.await();
            }
            int order = orders.remove();
            log.write("TAKE order " + order + ", NOTIFY producer");
            notFull.signal();
        } finally {
            lock.unlock();
        }
    }
}

public class LockWithLogging {
    public static void main(String[] args) throws Exception {
        ActionLog log = new ActionLog("thread_log.txt");
        LockBuffer buffer = new LockBuffer(log);

        Thread producer = new Thread(() -> {
            log.write("START");
            try {
                Thread.sleep(300);
                for (int i = 1; i <= 4; i++) {
                    buffer.addOrder(i);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                log.write("INTERRUPTED");
            }
            log.write("STOP");
        }, "Producer");

        Thread consumer = new Thread(() -> {
            log.write("START");
            try {
                for (int i = 1; i <= 4; i++) {
                    buffer.takeOrder();
                    Thread.sleep(450);
                }
            } catch (InterruptedException e) {
                log.write("INTERRUPTED");
            }
            log.write("STOP");
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        log.close();
    }
}
