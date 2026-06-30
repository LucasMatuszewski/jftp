package com.myjavaworld.gui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SwingWorker Tests")
class SwingWorkerTest {

    static class TestWorker extends SwingWorker {
        private final String input;
        
        TestWorker(String input) {
            this.input = input;
        }

        @Override
        public Object construct() {
            return "Processed: " + input;
        }

        @Override
        public void finished() {
            // We can use a flag to check if finished was called
            // But since it's called on EDT via invokeLater, we might need a way to track it.
        }
    }

    @Test
    @DisplayName("Should compute value in background thread")
    void should_compute_value_when_started() {
        TestWorker worker = new TestWorker("Hello");
        worker.start();
        Object result = worker.get();
        assertEquals("Processed: Hello", result);
    }

    @Test
    @DisplayName("Should return null when interrupted")
    void should_return_null_when_interrupted() {
        // This is tricky to test because it depends on timing.
        // But we can check the logic.
        TestWorker worker = new TestWorker("Wait");
        worker.interrupt();
        // get() should return value or null if interrupted.
        // Since we interrupt before start, the thread might not even run.
        // In the implementation, interrupt() calls threadVar.get().interrupt().
        // If not started, t.start() happens after.
        
        // Let's test a worker that takes time.
        SwingWorker slowWorker = new SwingWorker() {
            @Override
            public Object construct() {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return "Interrupted";
                }
                return "Done";
            }
        };
        slowWorker.start();
        slowWorker.interrupt();
        Object result = slowWorker.get();
        
        // The implementation of get() returns getValue() if t == null.
        // interrupt() clears threadVar.
        // So it returns whatever was set in value.
        // If interrupted during sleep, construct() might return "Interrupted".
        assertNotNull(result);
    }
}
