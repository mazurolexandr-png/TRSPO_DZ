import java.util.concurrent.*;
import java.util.*;

public class CollatzConjecture {

//    Метод для обчислення кроків Колаца
    public static int collatzSteps(long n) {
        int steps = 0;
        while (n != 1) {
            if ((n & 1) == 0) {
                n /= 2;
            } else {
                n = 3 * n + 1;
            }
            steps++;
        }
        return steps;
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        final int N = 10_000_000;
        final int THREADS = Runtime.getRuntime().availableProcessors();

        System.out.println("Використовуємо потоків: " + THREADS);

//        Пул потоків
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);

        List<Future<Integer>> results = new ArrayList<>(N);

        long start = System.currentTimeMillis();

//        Генерація завдань
        for (int i = 1; i <= N; i++) {
            final int num = i;
            results.add(executor.submit(() -> collatzSteps(num)));
        }

        executor.shutdown();

        executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

//        середнє значення кількості кроків
        long totalSteps = 0;
        for (Future<Integer> f : results) {
            totalSteps += f.get();
        }

        double average = totalSteps / (double) N;

        long end = System.currentTimeMillis();

        System.out.println("Середня кількість кроків: " + average);
        System.out.println("Час виконання: " + (end - start) / 1000.0 + " сек.");
    }
}
