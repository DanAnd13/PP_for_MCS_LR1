using System;
using System.Threading;

class Program
{
    public static int Size = 500_000;
    public static int NumParts = 6;
    public static float NumberLimit = 10.5f;

    static void Main()
    {
        double[] array = GetRandomValues(new double[Size]);
        StartThreads(array);
    }

    private static double[] GetRandomValues(double[] array)
    {
        Random rand = new Random();
        for (int i = 0; i < Size; i++)
        {
            array[i] = rand.NextDouble() * NumberLimit;
        }
        return array;
    }

    private static void StartThreads(double[] array)
    {
        double[] partialSums = new double[NumParts];
        Thread[] threads = new Thread[NumParts];
        int partSize = Size / NumParts;

        for (int i = 0; i < NumParts; i++)
        {
            int index = i;
            threads[i] = new Thread(() =>
            {
                int start = index * partSize;
                int end = (index == NumParts - 1) ? Size : start + partSize;
                double sum = 0;
                for (int j = start; j < end; j++)
                    sum += array[j];
                partialSums[index] = sum;

                Console.WriteLine($"Thread {index + 1} sum: {sum:F4}");
            });
            threads[i].Start();
        }

        WaitForAllThreads(threads, partialSums);
    }

    private static void WaitForAllThreads(Thread[] threads, double[] partialSums)
    {
        foreach (var t in threads)
            t.Join();

        double totalSum = 0;
        foreach (var sum in partialSums)
            totalSum += sum;

        Console.WriteLine($"Total sum: {totalSum:F4}");
    }
}
