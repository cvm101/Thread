/**
 * MyThreadClass — learn: name, priority, sleep, interrupt, yield, daemon.
 *
 * Run this file and read the console + comments together.
 *
 * Quick map:
 *   setName / constructor name  -> who is printing
 *   setPriority                 -> hint to scheduler (not a guarantee)
 *   sleep                       -> pause this thread for some ms
 *   interrupt                   -> wake a sleeping/waiting thread (sets flag)
 *   yield                       -> "I can pause; give others a turn"
 *   setDaemon(true)             -> background helper; JVM exits when user threads end
 */
public class MyThreadClass extends Thread {

    public MyThreadClass(String name) {
        // Pass name to Thread so getName() shows "cvm" / "rohan" / "sam"
        super(name);
    }

    @Override
    public void run() {
        // This method runs ON THE NEW THREAD after start()
        for (int i = 0; i < 5; i++) {
            System.out.println(
                    Thread.currentThread().getName()
                            + " | priority=" + Thread.currentThread().getPriority()
                            + " | count=" + i
                            + " | daemon=" + Thread.currentThread().isDaemon()
            );

            try {
                // TIMED_WAITING for 100ms — good place for interrupt() to wake us
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // sleep() throws if another thread called interrupt() on us
                System.out.println(getName() + " was INTERRUPTED during sleep. Stopping early.");
                // Restore interrupt flag (good habit) and exit the loop
                Thread.currentThread().interrupt();
                break;
            }

            // Hint to CPU: "others can run now" (no guarantee — just a suggestion)
            Thread.yield();
        }
        System.out.println(getName() + " finished run()");
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== PART 1: Priority + interrupt ==========\n");
        demoPriorityAndInterrupt();

        System.out.println("\n========== PART 2: yield() idea ==========\n");
        demoYield();

        System.out.println("\n========== PART 3: User thread vs Daemon thread ==========\n");
        demoDaemon();
    }

    /**
     * Priority: MIN=1, NORM=5, MAX=10.
     * Higher priority MAY get more CPU time — OS decides, so order is not fixed.
     *
     * interrupt(): asks a thread to stop waiting (e.g. wake from sleep).
     * Call setDaemon / setPriority BEFORE start().
     */
    private static void demoPriorityAndInterrupt() throws InterruptedException {
        MyThreadClass low = new MyThreadClass("cvm");     // low priority
        MyThreadClass mid = new MyThreadClass("rohan");   // normal priority
        MyThreadClass high = new MyThreadClass("sam");    // high priority

        low.setPriority(Thread.MIN_PRIORITY);   // 1
        mid.setPriority(Thread.NORM_PRIORITY);  // 5
        high.setPriority(Thread.MAX_PRIORITY);  // 10

        System.out.println("Starting 3 threads with different priorities...");
        low.start();
        mid.start();
        high.start();

        // Let them print a couple of lines...
        Thread.sleep(150);

        // Wake "cvm" if it is inside sleep() → InterruptedException in run()
        System.out.println("\n>>> main calls low.interrupt() on cvm\n");
        low.interrupt();

        // Wait so Part 1 finishes before Part 2 (join = wait until thread ends)
        low.join();
        mid.join();
        high.join();
    }

    /**
     * yield() = polite suggestion: "I can pause; schedule someone else."
     * JVM/OS may ignore it. Useful to understand the idea, rarely needed in real apps.
     */
    private static void demoYield() throws InterruptedException {
        Thread a = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                System.out.println("A count=" + i);
                Thread.yield(); // give B a chance (maybe)
            }
        }, "yield-A");

        Thread b = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                System.out.println("B count=" + i);
                Thread.yield();
            }
        }, "yield-B");

        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("(If A and B mix, yield helped a bit — mixing can also happen without yield)");
    }

    /**
     * USER thread (default): JVM waits for it. Program stays alive until it finishes.
     * DAEMON thread: background helper. When ALL user threads end, JVM exits
     *                even if daemon is still running.
     *
     * Must call setDaemon(true) BEFORE start().
     */
    private static void demoDaemon() throws InterruptedException {
        Thread user = new Thread(() -> {
            System.out.println("USER  thread: I work. JVM waits for me.");
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("USER  thread: done.");
        }, "user-worker");

        Thread daemon = new Thread(() -> {
            // This loop would run forever — but JVM will kill it when user ends
            int n = 0;
            while (true) {
                System.out.println("DAEMON thread: background tick " + (n++));
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "daemon-helper");

        daemon.setDaemon(true); // IMPORTANT: before start()
        daemon.start();
        user.start();

        user.join(); // wait only for user thread
        System.out.println("main: user finished → JVM can exit (daemon stops automatically)");
        // No need to join daemon. After main returns, if only daemons remain, process ends.
        Thread.sleep(50); // tiny pause so you see daemon may print one last time (or not)
    }
}
