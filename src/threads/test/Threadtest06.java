package threads.test;

public class Threadtest06 {
    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }
            System.out.println("Thread terminou");
        });
        t.start();
        t.join();
        System.out.println("Fim do main");
    }
}
