package BankingSystem;

/**
 * Run this class.
 *
 * Setup:
 *   balance starts at 1000
 *   two threads each try to withdraw 50
 *
 * What you should see:
 *   thread1 gets the lock, sleeps 3 seconds, withdraws -> balance 950
 *   thread2 waits only 1 second (tryLock timeout), then gives up
 *     -> "bank busy" message (does NOT withdraw)
 *
 * That is the point of tryLock(timeout):
 *   do not block forever like synchronized / lock.lock().
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        BankOperation bank = new BankOperation();

        Runnable task = () -> bank.withdraw(50);

        Thread t1 = new Thread(task, "thread1");
        Thread t2 = new Thread(task, "thread2");

        System.out.println("Starting balance: " + bank.getBankBalance());
        System.out.println("Both threads try to withdraw 50...\n");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("\nFinal balance: " + bank.getBankBalance());
        System.out.println("(Expected 950 if only one withdrawal succeeded during the busy window)");
    }
}
