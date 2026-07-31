package BankingSystem;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Bank account protected by an explicit Lock (ReentrantLock).
 *
 * Why not only synchronized?
 *   synchronized waits until the lock is free - you cannot say
 *   "wait at most 1 second, else tell the user the server is busy".
 *
 * ReentrantLock gives you more control:
 *   lock.lock()              -> wait forever (like synchronized)
 *   lock.tryLock()           -> take it now, or give up immediately
 *   lock.tryLock(1, SECONDS) -> wait up to 1 second, then give up
 *
 * Always unlock() in a finally block so the lock is released even on error.
 */
public class BankOperation {

    // One lock object for this bank account (like the monitor of synchronized)
    private final Lock lock = new ReentrantLock();

    private int bankBalance = 1000;

    public void withdraw(int amount) {
        String name = Thread.currentThread().getName();
        System.out.println(name + " is attempting to withdraw " + amount);

        try {
            // Wait up to 1 second for the lock.
            // If another thread holds it longer (we sleep 3s below), this returns false.
            if (lock.tryLock(1000, TimeUnit.MILLISECONDS)) {
                try {
                    // IMPORTANT: check balance INSIDE the lock
                    // (checking outside can race - both threads may see enough money)
                    if (bankBalance >= amount) {
                        System.out.println(name + " got the lock, proceeding with withdrawal...");

                        // Simulate slow bank processing while holding the lock
                        Thread.sleep(3000);

                        bankBalance -= amount;
                        System.out.println(name + " completed withdrawal. Balance now = " + bankBalance);
                    } else {
                        System.out.println(name + " insufficient balance. Balance = " + bankBalance);
                    }
                } finally {
                    lock.unlock(); // MUST unlock - otherwise other threads wait forever
                }
            } else {
                // tryLock timed out - lock still held by someone else
                System.out.println(name + " could not get the lock in time (bank busy). Try later.");
            }
        } catch (InterruptedException e) {
            System.out.println(name + " was interrupted while waiting/working.");
            Thread.currentThread().interrupt();
        }
    }

    public int getBankBalance() {
        return bankBalance;
    }
}
