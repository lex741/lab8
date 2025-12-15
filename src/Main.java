import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class Main {

    private static final int SIZE = 1_000_000;
    private static final int MIN = 0;
    private static final int MAX = 100;
    private static final int THRESHOLD = 20; // < 20 елементів — рахуємо напряму

    public static void main(String[] args) {
        int[] arr = new int[SIZE];
        fillRandom(arr);

        long seq = sequentialSum(arr);

        ForkJoinPool pool = new ForkJoinPool(); // можна ForkJoinPool.commonPool()
        long forkJoinSum = pool.invoke(new SumTask(arr, 0, arr.length));

        System.out.println("Sequential sum  = " + seq);
        System.out.println("ForkJoin sum    = " + forkJoinSum);
        System.out.println("Equal?          = " + (seq == forkJoinSum));
    }

    private static void fillRandom(int[] arr) {
        Random random = new Random();
        for (int i = 0; i < arr.length; i++) {
            // 0..100 включно
            arr[i] = random.nextInt(MAX - MIN + 1) + MIN;
        }
    }

    private static long sequentialSum(int[] arr) {
        long sum = 0;
        for (int x : arr) sum += x;
        return sum;
    }

    // Рекурсивна задача для ForkJoin
    private static class SumTask extends RecursiveTask<Long> {
        private final int[] arr;
        private final int start; // inclusive
        private final int end;   // exclusive

        SumTask(int[] arr, int start, int end) {
            this.arr = arr;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            int length = end - start;

            // Коли в підмасиві < 20 елементів — рахуємо напряму
            if (length < THRESHOLD) {
                long sum = 0;
                for (int i = start; i < end; i++) {
                    sum += arr[i];
                }
                return sum;
            }

            // Інакше ділимо на 2 частини
            int mid = start + length / 2;

            SumTask left = new SumTask(arr, start, mid);
            SumTask right = new SumTask(arr, mid, end);

            // Паралельний запуск: одну таску форкаємо, іншу рахуємо тут, потім join
            left.fork();
            long rightResult = right.compute();
            long leftResult = left.join();

            return leftResult + rightResult;
        }
    }
}
