import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 10_000_000L;

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threadCount;
        try {
            threadCount = Integer.parseInt(args[0]);
            if (threadCount <= 0 || threadCount > ITERATIONS) {
                System.out.println("Threads must be between 1 and " + ITERATIONS);
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Threads must be an integer");
            return;
        }

        Thread[] threads = new Thread[threadCount];
        long[] inside = new long[threadCount];
        long start = System.nanoTime();

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final long count = ITERATIONS / threadCount
                    + (i < ITERATIONS % threadCount ? 1 : 0);

            threads[i] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                long hits = 0;

                for (long j = 0; j < count; j++) {
                    double x = random.nextDouble();
                    double y = random.nextDouble();

                    if (x * x + y * y <= 1.0) {
                        hits++;
                    }
                }

                inside[index] = hits;
            });

            threads[i].start();
        }

        long totalInside = 0;

        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            totalInside += inside[i];
        }

        double pi = 4.0 * totalInside / ITERATIONS;
        double ms = (System.nanoTime() - start) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.println("THREADS " + threadCount);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", ms);
    }
}
