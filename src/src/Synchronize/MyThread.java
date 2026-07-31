package Synchronize;

/**
 * Worker thread: increments the SAME Counter many times.
 * safeMode = false -> race (wrong total often)
 * safeMode = true  -> synchronized (correct total always)
 */
public class MyThread extends Thread {

    private final Counter counter;
    private final boolean safeMode;
    private final int times;

    public MyThread(String name, Counter counter, boolean safeMode, int times) {
        super(name);
        this.counter = counter;
        this.safeMode = safeMode;
        this.times = times;
    }

    @Override
    public void run() {
        for (int i = 0; i < times; i++) {
            if (safeMode) {
                counter.incrementSafe();
                // try instead: counter.incrementSafeBlock();
            } else {
                counter.incrementUnsafe();
            }
        }
    }
}
