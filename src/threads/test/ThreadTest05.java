package threads.test;

public class ThreadTest05 {
    private boolean disponivel = true;

    public static void main(String[] args) throws InterruptedException {
        ThreadTest05 test = new ThreadTest05();
        Thread t1 = new Thread(test::emprestar);
        Thread t2 = new Thread(test::emprestar);
        t1.start();
        t2.start();
    }

    public synchronized void emprestar() {
        if (disponivel) {
            disponivel = false;
            System.out.println("Emprestado para " + Thread.currentThread().getName());
        }
    }
}
