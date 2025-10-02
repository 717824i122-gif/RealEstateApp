package owninterest;
import java.util.Scanner;
import java.util.HashMap;

public class MultiThreadDemo {

    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);

        // Input: 5-digit number
        System.out.print("Enter a 5-digit number: ");
        int number = sc.nextInt();
        sc.nextLine(); // Consume newline

        // Input: sentence
        System.out.print("Enter a sentence: ");
        String sentence = sc.nextLine();

        // Thread 1: Sum of digits
        Thread t1 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            int sum = 0, n = number;
            while (n != 0) {
                sum += n % 10;
                n /= 10;
            }
            System.out.println("Sum of digits: " + sum);
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-SumDigits");

        // Thread 2: Hello world 5 times
        Thread t2 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            for (int i = 0; i < 5; i++) {
                System.out.println("hello world!");
                try { Thread.sleep(200); } catch (InterruptedException e) {}
            }
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-HelloWorld");

        // Thread 3: Sentence without vowels
        Thread t3 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            String noVowels = sentence.replaceAll("(?i)[aeiou]", "");
            System.out.println("Sentence without vowels: " + noVowels);
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-NoVowels");

        // Thread 4: Character count
        Thread t4 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            String s = sentence.replaceAll("\\s", "").toLowerCase();
            HashMap<Character, Integer> countMap = new HashMap<>();
            for (char c : s.toCharArray()) {
                countMap.put(c, countMap.getOrDefault(c, 0) + 1);
            }
            System.out.println("Character counts: " + countMap);
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-CharCount");

        // Thread 5: Numbers 1 to 5 ascending
        Thread t5 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            for (int i = 1; i <= 5; i++) {
                System.out.print(i + " ");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
            }
            System.out.println();
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-Ascending");

        // Thread 6: Numbers 5 to 1 descending
        Thread t6 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " START");
            for (int i = 5; i >= 1; i--) {
                System.out.print(i + " ");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
            }
            System.out.println();
            System.out.println(Thread.currentThread().getName() + " FINISH");
        }, "Thread-Descending");

        // Start all threads
        t1.start(); t2.start(); t3.start(); t4.start(); t5.start(); t6.start();

        // Wait for all threads to complete
        t1.join(); t2.join(); t3.join(); t4.join(); t5.join(); t6.join();

        System.out.println("Done");
    }
}
