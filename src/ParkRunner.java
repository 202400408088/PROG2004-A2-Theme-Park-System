import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs several attractions at the same time and keeps one park-wide total.
 *
 * <p>Each attraction is handed to a pool of worker threads, so the attractions work in
 * parallel instead of waiting for each other. The total is held in an atomic counter,
 * which keeps the count correct even when two threads update it at the same instant. The
 * caller only receives the total once every worker has finished.</p>
 */
public class ParkRunner {

    private static final int TIMEOUT_SECONDS = 30;

    private final AtomicInteger parkWideTotal;

    /**
     * Creates a runner with a total of zero.
     */
    public ParkRunner() {
        this.parkWideTotal = new AtomicInteger(0);
    }

    /**
     * Runs a number of cycles on every attraction at the same time.
     *
     * @param attractions the attractions to run
     * @param cyclesEach  how many cycles each attraction should attempt
     * @return the total number of visitors served across all attractions
     */
    public int runConcurrently(List<Attraction> attractions, final int cyclesEach) {
        if (attractions == null || attractions.isEmpty() || cyclesEach < 1) {
            System.out.println("   [CONCURRENCY] Nothing to run: no attractions or no cycles were given.");
            return 0;
        }
        parkWideTotal.set(0);
        // One worker per attraction, so no attraction has to wait for another to finish.
        ExecutorService pool = Executors.newFixedThreadPool(attractions.size());
        try {
            // The loop variable is copied into a final field of the task, because an anonymous class
            // may only capture values that cannot change after it is created.
            for (final Attraction attraction : attractions) {
                pool.submit(new Runnable() {
                    @Override
                    public void run() {
                        int servedHere = 0;
                        for (int cycle = 1; cycle <= cyclesEach; cycle++) {
                            int served = attraction.runCycle();
                            if (served > 0) {
                                servedHere = servedHere + served;
                                // The shared total is atomic, so two threads adding at the same
                                // instant cannot overwrite each other's count.
                                parkWideTotal.addAndGet(served);
                            }
                        }
                        System.out.println("   [THREAD] " + Thread.currentThread().getName() + " finished "
                                + attraction.getAttractionName() + " with " + servedHere + " visitor(s).");
                    }
                });
            }
            pool.shutdown();
            if (!pool.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                System.out.println("   [CONCURRENCY] The attractions did not finish within " + TIMEOUT_SECONDS
                        + " seconds, so the remaining work was stopped.");
                pool.shutdownNow();
            }
        } catch (InterruptedException exception) {
            System.out.println("   [CONCURRENCY] The wait for the attractions was interrupted.");
            Thread.currentThread().interrupt();
        }
        return parkWideTotal.get();
    }

    /**
     * Reports the park-wide total reached by the most recent run.
     *
     * @return the number of visitors served across all attractions
     */
    public int getParkWideTotal() {
        return parkWideTotal.get();
    }
}