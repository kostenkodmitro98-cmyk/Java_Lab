
import java.util.concurrent.atomic.AtomicInteger;

class RingBuffer {
    private static class Node {
        String value;
        Node next;
    }

    private Node head;
    private Node tail;
    private int count = 0;
    private final int capacity;

    public RingBuffer(int capacity) {
        this.capacity = capacity;

        Node first = new Node();
        Node current = first;

        for (int i = 1; i < capacity; i++) {
            current.next = new Node();
            current = current.next;
        }

        current.next = first;
        head = first;
        tail = first;
    }

    public synchronized void put(String message) throws InterruptedException {
        while (count == capacity) {
            wait();
        }

        tail.value = message;
        tail = tail.next;
        count++;

        notifyAll();
    }

    public synchronized String take() throws InterruptedException {
        while (count == 0) {
            wait();
        }

        String message = head.value;
        head.value = null;
        head = head.next;
        count--;

        notifyAll();
        return message;
    }
}

public class ProducerConsumerTask {
    public static void main(String[] args) throws InterruptedException {
        RingBuffer first = new RingBuffer(10);
        RingBuffer second = new RingBuffer(10);
        AtomicInteger number = new AtomicInteger();

        for (int i = 1; i <= 5; i++) {
            final int id = i;

            Thread thread = new Thread(() -> {
                try {
                    while (true) {
                        int n = number.incrementAndGet();
                        first.put("Потік № " + id +
                                " згенерував повідомлення " + n);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            thread.setDaemon(true);
            thread.start();
        }

        for (int i = 6; i <= 7; i++) {
            final int id = i;

            Thread thread = new Thread(() -> {
                try {
                    while (true) {
                        String message = first.take();

                        String n = message.substring(
                                message.lastIndexOf(' ') + 1);

                        second.put("Потік № " + id +
                                " переклав повідомлення " + n);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            thread.setDaemon(true);
            thread.start();
        }

        for (int i = 0; i < 100; i++) {
            System.out.println(second.take());
        }

        System.out.println("Виведено 100 повідомлень");
    }
}
