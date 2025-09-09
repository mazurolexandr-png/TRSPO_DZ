public class Main {
    static class Worker implements Runnable {
        private final String name;
        private final int n;

        Worker(String name, int n) { this.name = name; this.n = n; }

        @Override
        public void run() {
            long res = 1;
            for (int i = 1; i <= n; i++) {
                res *= i;                          //тут рахуємо факторіал
                try { Thread.sleep(100); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.printf("%s: factorial(%d) = %d on %s%n",
                    name, n, res, Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new Thread(new Worker("A", 12));
        Thread t2 = new Thread(new Worker("B", 15));

        t1.start();
        t2.start();

        t1.join();
        t2.join();
    }
}
