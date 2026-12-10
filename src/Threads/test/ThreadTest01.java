package Threads.test;

public class ThreadTest01 {
    public static void main(String[] args) throws InterruptedException {
        Runnable tarefa = () -> System.out.println(Thread.currentThread().getName());

        Thread t1 = new Thread(tarefa, "T1");
        Thread t2 = new Thread(tarefa, "T2");
        Thread t3 = new Thread(tarefa, "T3");

        t1.start();
        t2.start();
        t3.start();
        t1.join();
        t2.join();
        t3.join();


        System.out.println("Todas terminaram");


    }
}
