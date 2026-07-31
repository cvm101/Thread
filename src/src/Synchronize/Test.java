package Synchronize;

/**
 * Run this class.
 *
 * Expected if both threads each increment 10_000 times:
 *   final count should be 20_000
 *
 * Part 1 (unsafe): often LESS than 20_000  (race condition)
 * Part 2 (safe):   always 20_000           (synchronized)
 */
public class Test {

    private static final int PER_THREAD = 10_000;
    private static final int EXPECTED = PER_THREAD * 2;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== PART 1: WITHOUT synchronized (race) ==========\n");
        runDemo(false);

        System.out.println("\n========== PART 2: WITH synchronized (safe) ==========\n");
        runDemo(true);

        System.out.println("\nTip: re-run Part 1 a few times - the wrong number can change.");
    }

    private static void runDemo(boolean safeMode) throws InterruptedException {
        Counter counter = new Counter();

        MyThread t1 = new MyThread("t1", counter, safeMode, PER_THREAD);
        MyThread t2 = new MyThread("t2", counter, safeMode, PER_THREAD);

        // Both threads share ONE counter object
        t1.start();
        t2.start();

        // Wait until both finish before reading the result
        t1.join();
        t2.join();

        int actual = counter.getCount();
        System.out.println("mode     : " + (safeMode ? "SAFE (synchronized)" : "UNSAFE (no lock)"));
        System.out.println("expected : " + EXPECTED);
        System.out.println("actual   : " + actual);

        if (actual == EXPECTED) {
            System.out.println("result   : OK");
        } else {
            System.out.println("result   : LOST UPDATES  (race condition)");
        }
    }
}
