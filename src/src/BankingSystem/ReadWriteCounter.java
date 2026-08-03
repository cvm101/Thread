package BankingSystem;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Shared counter protected by a ReadWriteLock.
 *
 * Simple idea:
 *   - Many threads can READ at the same time (when nobody is writing)
 *   - Only ONE thread can WRITE (and while writing, no one can read)
 *
 * Why not always use synchronized / ReentrantLock?
 *   Those allow only ONE thread at a time for everything.
 *   If you have lots of reads and few writes, ReadWriteLock is faster
 *   because readers do not block each other.
 */
public class ReadWriteCounter {

    // One ReadWriteLock gives you TWO locks:
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock = rwLock.readLock();   // shared among readers
    private final Lock writeLock = rwLock.writeLock(); // exclusive for writers

    private int count = 0;

    /** WRITE - exclusive. Other readers/writers must wait. */
    public void increment() {
        writeLock.lock();
        try {
            System.out.println(Thread.currentThread().getName() + " WRITE start  (count was " + count + ")");
            Thread.sleep(500); // pretend write is slow so you can see readers wait
            count++;
            System.out.println(Thread.currentThread().getName() + " WRITE done   (count now " + count + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            writeLock.unlock(); // always unlock
        }
    }

    /** READ - shared. Many readers OK together, but not during a write. */
    public int getCount() {
        readLock.lock();
        try {
            System.out.println(Thread.currentThread().getName() + " READ  start");
            Thread.sleep(300); // pretend read is slow so overlapping reads are visible
            System.out.println(Thread.currentThread().getName() + " READ  done   (saw count = " + count + ")");
            return count;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return count;
        } finally {
            readLock.unlock(); // always unlock
        }
    }
}
