/**
 * Easy demo of all Java Thread states using getState().
 *
 * States you will see:
 *   NEW            -> created, start() not called yet
 *   RUNNABLE       -> start() called; running or ready to run
 *   TIMED_WAITING  -> sleeping / waiting with a timeout
 *   WAITING        -> waiting forever (join / wait) until woken
 *   BLOCKED        -> waiting to enter a synchronized block
 *   TERMINATED     -> run() finished
 */
public class MyThread extends Thread {

    private static final Object LOCK = new Object();

    @Override
    public void run() {
        try {
            // Stay alive a bit so main can observe TIMED_WAITING
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== PART 1: Basic lifecycle ==========\n");

        // 1) NEW — object created, thread not started
        MyThread t1 = new MyThread();
        System.out.println("1. After new MyThread()     : " + t1.getState()); // NEW

        // 2) RUNNABLE — start() creates OS thread and calls run()
        t1.start();
        System.out.println("2. Right after start()      : " + t1.getState()); // RUNNABLE

        // 3) TIMED_WAITING — t1 is inside Thread.sleep(500)
        Thread.sleep(100);
        System.out.println("3. While t1 is sleeping     : " + t1.getState()); // TIMED_WAITING

        // join() = "wait until t1 finishes" (not "make it active")
        t1.join();
        System.out.println("4. After t1 finished        : " + t1.getState()); // TERMINATED

        System.out.println("\n========== PART 2: WAITING ==========\n");
        showWaiting();

        System.out.println("\n========== PART 3: BLOCKED ==========\n");
        showBlocked();

        System.out.println("\nDone. Re-run if a rare timing race skips a state.");
    }

    /** WAITING = waiting with no timeout (here: join() on a long-lived thread). */
    private static void showWaiting() throws InterruptedException {
        Thread slow = new Thread(() -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "slow-thread");

        Thread waiter = new Thread(() -> {
            try {
                slow.join(); // wait forever until slow ends → WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "waiter-thread");

        slow.start();
        waiter.start();
        Thread.sleep(100);

        System.out.println("waiter joined on slow       : " + waiter.getState()); // WAITING
        System.out.println("(waiter is stuck until slow finishes)");

        waiter.join();
        System.out.println("after slow finished, waiter : " + waiter.getState()); // TERMINATED
    }

    /** BLOCKED = wants a synchronized lock that another thread still holds. */
    private static void showBlocked() throws InterruptedException {
        Thread lockHolder = new Thread(() -> {
            synchronized (LOCK) {
                try {
                    Thread.sleep(2000); // keeps the lock for 2 seconds
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "lock-holder");

        Thread blocked = new Thread(() -> {
            synchronized (LOCK) {
                // cannot enter until lockHolder releases LOCK
            }
        }, "blocked-thread");

        lockHolder.start();
        Thread.sleep(50);   // let lockHolder grab the lock first
        blocked.start();
        Thread.sleep(50);   // give blocked a moment to hit the lock

        System.out.println("blocked waiting for LOCK    : " + blocked.getState()); // BLOCKED
        System.out.println("(blocked cannot enter synchronized until lock-holder leaves)");

        lockHolder.join();
        blocked.join();
        System.out.println("after lock released, blocked: " + blocked.getState()); // TERMINATED
    }
}
