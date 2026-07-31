package Synchronize;

/**
 * Shared counter used by many threads.
 *
 * Problem without sync:
 *   count++ is NOT one step. It is roughly:
 *     1) read count
 *     2) add 1
 *     3) write count back
 *   Two threads can interleave those steps -> lost updates (race condition).
 *
 * Fix with synchronized:
 *   Only ONE thread at a time can run the protected code on this Counter.
 */
public class Counter {

    private int count = 0;

    /** UNSAFE - two threads can mess up count++ at the same time. */
    public void incrementUnsafe() {
        count++;
    }

    /**
     * SAFE - synchronized method.
     * Lock = this Counter object. Other threads wait (BLOCKED) until we leave.
     */
    public synchronized void incrementSafe() {
        count++;
    }

    /**
     * SAFE - synchronized block (same idea as method sync).
     * Useful when only a small part of a bigger method needs the lock.
     */
    public void incrementSafeBlock() {
        // other way:
        // synchronized (this) { count++; }
        synchronized (this) {
            count++;
        }
    }

    public int getCount() {
        return count;
    }

    public synchronized void reset() {
        count = 0;
    }
}
