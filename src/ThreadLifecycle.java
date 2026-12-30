// Task 3: Thread lifecycle using start, sleep, stop and join
class ResultThread extends Thread {
    int[] marks = {78, 85, 62, 91, 70};
    int total = 0;
    int highest = 0;

    public void run() {
        System.out.println("Result: calculation started");
        for (int i = 0; i < marks.length; i++) {
            total = total + marks[i];
        }
        for (int i = 0; i < marks.length; i++) {
            if (marks[i] > highest) {
                highest = marks[i];
            }
        }
        try {
            Thread.sleep(1000);          // sleep(): pause for 1 second
        } catch (InterruptedException e) {
            return;
        }
        System.out.println("Result: calculation finished");
    }
}

class LogThread extends Thread {
    private volatile boolean running = true;   // flag used to stop safely

    public void run() {
        int count = 1;
        while (running) {
            System.out.println("Log: entry " + count++);
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                break;                   // interrupted while sleeping
            }
        }
        System.out.println("Log: thread stopped");
    }

    // stop: safe replacement of the deprecated Thread.stop()
    void stopLogging() {
        running = false;
        interrupt();
    }
}

public class ThreadLifecycle {
    public static void main(String[] args) throws InterruptedException {
        ResultThread result = new ResultThread();
        LogThread log = new LogThread();
        System.out.println("Result state: " + result.getState());  // NEW

        log.start();                     // start(): run() begins in a new thread
        result.start();

        Thread.sleep(200);
        System.out.println("Result state: " + result.getState());  // TIMED_WAITING

        result.join();                   // join(): main waits for result thread
        System.out.println("Result state: " + result.getState());  // TERMINATED
        System.out.println("Total = " + result.total + ", Highest = "
                + result.highest);

        log.stopLogging();               // stop the log thread
        log.join();
        System.out.println("Log state: " + log.getState());        // TERMINATED
    }
}
