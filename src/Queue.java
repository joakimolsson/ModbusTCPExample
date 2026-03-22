import java.util.LinkedList;

public final class Queue<T> {
    private final LinkedList<T> buffer = new LinkedList();

    public synchronized void put(T obj) {
        this.buffer.addLast(obj);
        this.notify();
    }

    public synchronized T get() {
        while(this.buffer.isEmpty()) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                System.out.println("Thread Interrupted while Queue was waiting.");
                throw new RuntimeException(e);
            }
        }

        T value = (T)this.buffer.removeFirst();
        return value;
    }
}
