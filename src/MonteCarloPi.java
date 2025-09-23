import java.util.Random;

public class MonteCarloPi {
    static class Worker extends Thread {
        private final int nPoints;
        private int inside;
        private final Random rand = new Random();

        public Worker(int nPoints) {
            this.nPoints = nPoints;
            this.inside = 0;
        }

        @Override
        public void run() {
            int localInside = 0;
            for (int i = 0; i < nPoints; i++) {
                double x = rand.nextDouble();
                double y = rand.nextDouble();
                if (x * x + y * y <= 1.0) {
                    localInside++;
                }
            }
            inside = localInside;
        }

        public int getInside() {
            return inside;
        }
    }

    // Обчислення у головному потоці
    public static double computeSingleThread(int nPoints) {
        Random rand = new Random();
        int inside = 0;
        for (int i = 0; i < nPoints; i++) {
            double x = rand.nextDouble();
            double y = rand.nextDouble();
            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }
        return 4.0 * inside / nPoints;
    }

    // Паралельне обчислення
    public static double computeMultiThread(int nPoints, int nThreads) throws InterruptedException {
        int pointsPerThread = nPoints / nThreads;
        Worker[] workers = new Worker[nThreads];

        for (int i = 0; i < nThreads; i++) {
            workers[i] = new Worker(pointsPerThread);
            workers[i].start();
        }

        // Чекаємо завершення потоків
        for (Worker w : workers) {
            w.join();
        }

        int totalInside = 0;
        for (Worker w : workers) {
            totalInside += w.getInside();
        }

        return 4.0 * totalInside / nPoints;
    }

    public static void main(String[] args) throws InterruptedException {
        final int N = 1_000_000;

        long start = System.currentTimeMillis();
        double piSingle = computeSingleThread(N);
        long end = System.currentTimeMillis();
        System.out.printf("1 потік: pi ≈ %.6f, час = %.4f c%n", piSingle, (end - start) / 1000.0);

        int[] threadCounts = {2, 4, 8, 16, 32, 64};
        for (int nThreads : threadCounts) {
            start = System.currentTimeMillis();
            double piParallel = computeMultiThread(N, nThreads);
            end = System.currentTimeMillis();
            System.out.printf("%2d потоків: pi ≈ %.6f, час = %.4f c%n",
                    nThreads, piParallel, (end - start) / 1000.0);

        }
    }
}

//При переході з 1 потоку на 2–4 потоки спостерігається значне прискорення.
//Починаючи з 8–16 потоків, зниження часу стає менш помітним.
//Для 32–64 потоків час практично не змінюється.
//Це пов’язано з тим, що кількість обчислень (1 млн точок) невелика,
//і накладні витрати на створення та планування великої кількості потоків
//перевищують виграш від паралелізації.
//Також грає роль, що Java у багатопоточних завданнях сильно обмежуються
// продуктивністю CPU і розміром завдання.
//Отже для даної умови задачі найефективніше використовувати 4-8 потоків.