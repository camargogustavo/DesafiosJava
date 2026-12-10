package Threads.test;

import java.util.List;
import java.util.concurrent.*;

public class ThreadTest04 {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(1);
        List<Integer> numeros = List.of(1,2,3,4,5);
        Callable<Integer> tarefaSoma = () -> {
           return numeros.stream().reduce(0, Integer::sum);
        };

        Future<Integer> fichaSoma = executor.submit(tarefaSoma);
        Integer result = fichaSoma.get();
        executor.shutdown();
        System.out.println(result);

    }
}
