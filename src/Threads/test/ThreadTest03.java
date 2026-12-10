package Threads.test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadTest03 {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        for (int i = 1; i <= 5; i++) {
            int numeroTarefa = i;
            executor.submit(() -> System.out.println("Tarefa: " + numeroTarefa + " na Thread: " + Thread.currentThread().getName()));
        }
        executor.shutdown();


    }
}
