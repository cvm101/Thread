//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        World world = new World();
        world.start();

        SecondWayToExecuteThreads secondWayToExecuteThreads = new SecondWayToExecuteThreads();
        Thread t1 = new Thread(secondWayToExecuteThreads);
        t1.start();

        for(int i=0;i<10000;i++){
            System.out.println(Thread.currentThread().getName());
        }

    }
}