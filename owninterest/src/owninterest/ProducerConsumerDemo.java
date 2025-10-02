package owninterest;

import java.util.ArrayList;

class SharedBuffer {
    private final ArrayList<Integer> buffer = new ArrayList<>();
    private final int capacity = 5;

    // Add item to buffer
    public synchronized void produce(int item) throws InterruptedException {
        while (buffer.size() == capacity) { // Wait if buffer is full
            System.out.println("Producer waiting (buffer full)");
            wait();
        }
        buffer.add(item);
        System.out.println("Produced: " + item + " (size=" + buffer.size() + ")");
        notifyAll(); // Notify consumer
    }

    // Remove item from buffer
    public synchronized int consume() throws InterruptedException {
        while (buffer.isEmpty()) { // Wait if buffer is empty
            System.out.println("Consumer waiting (buffer empty)");
            wait();
        }
        int item = buffer.remove(0);
        System.out.println("Consumed: " + item + " (size=" + buffer.size() + ")");
        notifyAll(); // Notify producer
        return item;
    }

    // Get current buffer size
    public synchronized int size() {
        return buffer.size();
    }
}

class Producer extends Thread {
    private final SharedBuffer buffer;
    private final int maxProduce;
    public int producedCount = 0;

    public Producer(SharedBuffer buffer, int maxProduce) {
        this.buffer = buffer;
        this.maxProduce = maxProduce;
    }

    public void run() {
        try {
            for (int i = 1; i <= maxProduce; i++) {
                buffer.produce(i);
                producedCount++;
                Thread.sleep(100); // Optional: slow down production
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

class Consumer extends Thread {
    private final SharedBuffer buffer;
    public int consumedCount = 0;
    private final int maxConsume;

    public Consumer(SharedBuffer buffer, int maxConsume) {
        this.buffer = buffer;
        this.maxConsume = maxConsume;
    }

    public void run() {
        try {
            for (int i = 1; i <= maxConsume; i++) {
                buffer.consume();
                consumedCount++;
                Thread.sleep(150); // Optional: slow down consumption
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class ProducerConsumerDemo {
    public static void main(String[] args) throws InterruptedException {
        SharedBuffer buffer = new SharedBuffer();
        int totalItems = 20;

        Producer producer = new Producer(buffer, totalItems);
        Consumer consumer = new Consumer(buffer, totalItems);

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("Report: produced=" + producer.producedCount
                + ", consumed=" + consumer.consumedCount
                + ", final size=" + buffer.size());
        System.out.println("Done");
    }
}
