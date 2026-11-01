package top.jpower.core.asterisk.agi.fastagi.support;

import org.asteriskjava.manager.ManagerConnection;
import org.asteriskjava.manager.SendActionCallback;
import org.asteriskjava.manager.action.HangupAction;
import org.asteriskjava.manager.response.ManagerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(5)
class AgiHangupControllerTest {
    private final AgiSupport support = mock(AgiSupport.class);
    private final ManagerConnection manager = mock(ManagerConnection.class);
    private AgiHangupController controller;

    @BeforeEach
    void setUp() {
        when(support.thread()).thenReturn(Thread.currentThread());
        when(support.getName()).thenReturn("PJSIP/test-1");
        controller = new AgiHangupController(support, manager, Duration.ofMillis(200));
    }

    @Test
    void noRequestDoesNotHangup() {
        controller.completeOnOwnerThread();
        verify(support, never()).hangup();
        verifyNoInteractions(manager);
    }

    @Test
    void successNeedsNoAgiFallbackAndSendsOnlyOnce() throws Exception {
        doAnswer(call -> {
            ManagerResponse response = new ManagerResponse();
            response.setResponse("Success");
            call.getArgument(1, SendActionCallback.class).onResponse(response);
            return null;
        }).when(manager).sendAction(any(HangupAction.class), any(SendActionCallback.class));
        controller.request();
        controller.request();
        controller.completeOnOwnerThread();
        controller.completeOnOwnerThread();
        verify(manager).sendAction(any(HangupAction.class), any(SendActionCallback.class));
        verify(support, never()).hangup();
    }

    @Test
    void failureCallbackOnlyHandsResultBackToOwner() throws Exception {
        CountDownLatch responseSent = new CountDownLatch(1);
        doAnswer(call -> {
            call.getArgument(1, SendActionCallback.class).onResponse(new ManagerResponse());
            responseSent.countDown();
            return null;
        }).when(manager).sendAction(any(HangupAction.class), any(SendActionCallback.class));
        Thread owner = Thread.currentThread();
        doAnswer(call -> { assertSame(owner, Thread.currentThread()); return null; }).when(support).hangup();
        controller.request();
        assertTrue(responseSent.await(2, TimeUnit.SECONDS));
        verify(support, never()).hangup();
        controller.completeOnOwnerThread();
        controller.completeOnOwnerThread();
        verify(support).hangup();
    }

    @Test
    void unresponsiveAmiAndLateResponseCannotRepeatFallback() throws Exception {
        CompletableFuture<SendActionCallback> callback = new CompletableFuture<>();
        doAnswer(call -> { callback.complete(call.getArgument(1)); return null; })
                .when(manager).sendAction(any(HangupAction.class), any(SendActionCallback.class));
        controller.request();
        var handler = callback.get(2, TimeUnit.SECONDS);
        controller.completeOnOwnerThread();
        handler.onResponse(new ManagerResponse());
        controller.completeOnOwnerThread();
        verify(support).hangup();
    }

    @Test
    void nonOwnerCannotClaimFallback() throws Exception {
        controller = new AgiHangupController(support, null);
        controller.request();
        CompletableFuture<Void> other = CompletableFuture.runAsync(() ->
                assertThrows(IllegalStateException.class, controller::completeOnOwnerThread));
        other.get(2, TimeUnit.SECONDS);
        verify(support, never()).hangup();
        controller.completeOnOwnerThread();
        verify(support).hangup();
    }

    @Test
    void callerHangupWhileAmiPendingSkipsFallback() {
        controller.request();
        when(support.isHangup()).thenReturn(true);
        controller.completeOnOwnerThread();
        verify(support, never()).hangup();
    }

    @Test
    void fallbackPreservesOriginalInterruptStatus() {
        controller = new AgiHangupController(support, null);
        controller.request();
        Thread.currentThread().interrupt();
        try {
            controller.completeOnOwnerThread();
            assertTrue(Thread.currentThread().isInterrupted());
            verify(support).hangup();
        } finally {
            Thread.interrupted();
        }
    }
}
