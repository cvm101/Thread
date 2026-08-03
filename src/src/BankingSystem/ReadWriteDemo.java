package BankingSystem;

/**
 * Run this class to see ReadWriteLock in action.
 *
 * Watch the console:
 *   - Several READ lines can overlap / happen together
 *   - When WRITE runs, readers wait (no READ in the middle of WRITE)
 *
 * Threads:
 *   reader-1, reader-2, reader-3  -> call getCount()  (read lock)
 *   writer-1                      -> call increment() (write lock)
 */
public class ReadWriteDemo {

    public static void main(String[] args) throws InterruptedException {
        ReadWriteCounter counter = new ReadWriteCounter();

        Runnable readerTask = () -> {
            for (int i = 0; i < 3; i++) {
                counter.getCount();
            }
        };

        Runnable writerTask = () -> {
            for (int i = 0; i < 2; i++) {
                counter.increment();
            }
        };

        Thread r1 = new Thread(readerTask, "reader-1");
        Thread r2 = new Thread(readerTask, "reader-2");
        Thread r3 = new Thread(readerTask, "reader-3");
        Thread w1 = new Thread(writerTask, "writer-1");

        System.out.println("Starting 3 readers + 1 writer...\n");

        r1.start();
        r2.start();
        r3.start();
        w1.start();

        r1.join();
        r2.join();
        r3.join();
        w1.join();

        System.out.println("\nFinal count: " + counter.getCount());
        System.out.println("Tip: notice READ start lines from different readers can appear together.");
        System.out.println("     WRITE never shares time with a READ.");
    }
}
