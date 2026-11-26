package service;

import java.util.LinkedList;

/** Bounded producer-consumer queue for job application requests using wait/notifyAll. */
public class ApplicationQueue {
    private LinkedList<String> queue = new LinkedList<>();
    private int capacity = 10;

    public synchronized void produce(String request) {
        while (queue.size() == capacity) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        queue.add(request);
        System.out.println("[Producer] queued: " + request);
        notifyAll();
    }

    public synchronized String consume() {
        while (queue.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        String req = queue.remove();
        notifyAll();
        return req;
    }
}
