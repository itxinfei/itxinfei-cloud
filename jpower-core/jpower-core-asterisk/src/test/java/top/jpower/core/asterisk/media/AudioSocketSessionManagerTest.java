package top.jpower.core.asterisk.media;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Timeout(5)
class AudioSocketSessionManagerTest {
    private final AudioSocketSessionManager manager = new AudioSocketSessionManager();

    @Test
    void earlyConnectionIsRetainedUntilAwaitConsumesIt() throws Exception {
        String id = manager.register();
        AudioSocketConnection connection = mock(AudioSocketConnection.class);
        assertTrue(manager.accept(id, connection));
        assertSame(connection, manager.await(id, 100));
        assertThrows(IllegalStateException.class, () -> manager.await(id, 100));
        verifyNoInteractions(connection);
    }

    @Test
    void duplicateConnectionCannotReplaceFirstOne() throws Exception {
        String id = manager.register();
        AudioSocketConnection first = mock(AudioSocketConnection.class);
        assertTrue(manager.accept(id, first));
        assertFalse(manager.accept(id, mock(AudioSocketConnection.class)));
        assertSame(first, manager.await(id, 100));
    }

    @Test
    void unregisterClosesAcceptedButUnclaimedConnectionOnce() {
        String id = manager.register();
        AudioSocketConnection connection = mock(AudioSocketConnection.class);
        assertTrue(manager.accept(id, connection));
        manager.unregister(id);
        manager.unregister(id);
        verify(connection).close();
        assertThrows(IllegalStateException.class, () -> manager.await(id, 100));
    }

    @Test
    void timeoutRemovesWaiterAndRejectsLateConnection() {
        String id = manager.register();
        assertThrows(TimeoutException.class, () -> manager.await(id, 1));
        assertFalse(manager.accept(id, mock(AudioSocketConnection.class)));
        assertThrows(IllegalStateException.class, () -> manager.await(id, 100));
    }

    @Test
    void failureBeforeAwaitIsPreserved() {
        String id = manager.register();
        RuntimeException cause = new IllegalStateException("synthetic-failure");
        manager.fail(id, cause);
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> manager.await(id, 100));
        assertSame(cause, error.getCause());
        assertFalse(manager.accept(id, mock(AudioSocketConnection.class)));
    }

    @Test
    void cancellingPendingWaitRejectsLateConnection() {
        String id = manager.register();
        manager.unregister(id);
        assertFalse(manager.accept(id, mock(AudioSocketConnection.class)));
    }

    @Test
    void interruptionRemovesWaiter() throws Exception {
        String id = manager.register();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                Thread.currentThread().interrupt();
                assertThrows(InterruptedException.class, () -> manager.await(id, 1000));
            }).get(2, TimeUnit.SECONDS);
        }
        assertFalse(manager.accept(id, mock(AudioSocketConnection.class)));
    }

    @Test
    void concurrentCallsDoNotShareConnections() throws Exception {
        String firstId = manager.register();
        String secondId = manager.register();
        AudioSocketConnection first = mock(AudioSocketConnection.class);
        AudioSocketConnection second = mock(AudioSocketConnection.class);
        assertTrue(manager.accept(secondId, second));
        assertTrue(manager.accept(firstId, first));
        assertSame(first, manager.await(firstId, 100));
        assertSame(second, manager.await(secondId, 100));
    }
}
