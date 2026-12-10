package Threads.test;

import java.util.concurrent.atomic.AtomicInteger;

class ContadorSincronizado {
    private int valor;
    public synchronized void incrementar() { valor++; }
    public synchronized int getValor() { return valor; }
    
}

class   ContadorAtomico {
    private final AtomicInteger valor = new AtomicInteger(0);
    public void incrementar() {valor.getAndIncrement();}
    public int getValor() { return valor.get();}

}

public class ThreadTest02 {
    public static void main(String[] args) throws InterruptedException {
        ContadorSincronizado  contadorSincronizado = new ContadorSincronizado();
        ContadorAtomico contadorAtomico = new ContadorAtomico();
        Runnable soma = () -> {
            for (int i = 0; i < 10_000; i++) contadorSincronizado.incrementar();
        };
        Runnable somaAtomica = () -> {
            for (int i = 0; i < 10_000; i++) {
                contadorAtomico.incrementar();
            }
        };
        Thread t1 = new Thread(soma);
        Thread t2 = new Thread(soma);
        Thread t3 = new Thread(somaAtomica);
        Thread t4 = new Thread(somaAtomica);
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t1.join();
        t2.join();
        t3.join();
        t4.join();
        System.out.println(contadorSincronizado.getValor());
        System.out.println(contadorAtomico.getValor());


    }
}
