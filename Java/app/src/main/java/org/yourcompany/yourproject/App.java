package org.yourcompany.yourproject;
import java.util.Random;

public class App {
    public static int Size = 500_000;
    public static int NumParts = 6;
    public static double NumberLimit = 10.5;

    public static void main(String[] args) {
        double[] array = GetRandomValues(new double[Size]);
        StartThreads(array);
    }

    private static double[] GetRandomValues(double[] array) {
        Random rand = new Random();
        for (int i = 0; i < Size; i++) {
            array[i] = rand.nextDouble() * NumberLimit;
        }
        return array;
    }


    private static void StartThreads(double[] array) {
        double[] partialSums = new double[NumParts];
        Thread[] threads = new Thread[NumParts];
        int partSize = Size / NumParts;

        for (int i = 0; i < NumParts; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                int start = index * partSize;
                int end = (index == NumParts - 1) ? Size : start + partSize;
                double sum = 0;
                for (int j = start; j < end; j++) {
                    sum += array[j];
                }
                partialSums[index] = sum;

                System.out.printf("Thread %d sum: %.4f%n", index + 1, sum);
            });
            threads[i].start();
        }

        WaitForAllThreads(threads, partialSums);
    }


    private static void WaitForAllThreads(Thread[] threads, double[] partialSums) {
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        double totalSum = 0;
        for (double sum : partialSums) {
            totalSum += sum;
        }

        System.out.printf("Total sum: %.4f%n", totalSum);
    }
}
