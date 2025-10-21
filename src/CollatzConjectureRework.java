public class CollatzConjectureRework {
    // Метод для обчислення кроків Колаца
    public static int collatzSteps(long n) {
        int steps = 0;
        while (n != 1) {
            if ((n & 1) == 0) {
                n >>= 1;
            } else {
                n = 3 * n + 1;
            }
            steps++;
        }
        return steps;
    }

    public static void main(String[] args) throws InterruptedException {
        final int N = 10_000_000;
        final int THREADS = Math.max(1, Runtime.getRuntime().availableProcessors());

        System.out.println("Використовуємо потоків: " + THREADS);

        long start = System.currentTimeMillis();

        // Масив часткових сум, по одному осередку на потік
        final long[] partialSums = new long[THREADS];
        Thread[] workers = new Thread[THREADS];

        // Рівномірно ділимо діапазон між потоками
        final int base = N / THREADS;
        final int rem  = N % THREADS;

        int current = 1;
        for (int t = 0; t < THREADS; t++) {
            final int idx = t;
            final int count = base + (t < rem ? 1 : 0);
            final int from = current;
            final int to   = from + count - 1;
            current = to + 1;

            workers[t] = new Thread(() -> {
                long local = 0;
                for (int i = from; i <= to; i++) {
                    local += collatzSteps(i);
                }
                // Запис без гонок та без потреби у синхронізації
                partialSums[idx] = local;
            });
            workers[t].start();
        }

        // Очікуємо завершення всіх потоків (join забезпечує видимість пам'яті)
        for (Thread w : workers) {
            w.join();
        }

        long totalSteps = 0;
        for (long s : partialSums) totalSteps += s;

        double average = totalSteps / (double) N;
        long end = System.currentTimeMillis();

        System.out.println("Середня кількість кроків: " + average);
        System.out.println("Час виконання: " + (end - start) / 1000.0 + " сек.");
    }
}

// Після заміру швидкості та порівняння з попередньою реалізацією видно прогрес в швидкості виконання
// Замість близкьо 10 секунд, близко 1 секунди, а іноді і менше, різниця більше ніж в 10 разів