package top.jpower.core.asterisk.agi.fastagi;

import org.asteriskjava.fastagi.AgiChannel;
import org.asteriskjava.fastagi.AgiRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import top.jpower.core.asterisk.agi.annotation.Agi;
import top.jpower.core.asterisk.agi.fastagi.support.AgiSupport;
import top.jpower.core.asterisk.agi.fastagi.support.DefaultAgiSupport;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Timeout(5)
class AgiAbstractScriptTest {
    @Test
    void normalReturnClosesSupportAndIgnoresLateHangupCallback() {
        AtomicReference<Runnable> callback = new AtomicReference<>();
        try (var supports = mockConstruction(DefaultAgiSupport.class, (support, context) -> {
            doAnswer(call -> { callback.set(call.getArgument(0)); return null; })
                    .when(support).registerHangupCallback(any());
        })) {
            TestScript script = new TestScript(false);
            script.service(mock(AgiRequest.class), mock(AgiChannel.class));
            verify(supports.constructed().getFirst()).clear();
            callback.get().run();
            assertEquals(0, script.hangups);
        }
    }

    @Test
    void serviceFailureStillClosesSupport() {
        try (var supports = mockConstruction(DefaultAgiSupport.class)) {
            TestScript script = new TestScript(true);
            assertThrows(IllegalStateException.class,
                    () -> script.service(mock(AgiRequest.class), mock(AgiChannel.class)));
            verify(supports.constructed().getFirst()).clear();
        }
    }

    @Test
    void callbackRegistrationFailureStillClosesSupport() {
        try (var supports = mockConstruction(DefaultAgiSupport.class, (support, context) ->
                doThrow(new IllegalStateException("synthetic-registration-failure"))
                        .when(support).registerHangupCallback(any()))) {
            TestScript script = new TestScript(false);
            assertThrows(IllegalStateException.class,
                    () -> script.service(mock(AgiRequest.class), mock(AgiChannel.class)));
            verify(supports.constructed().getFirst()).clear();
        }
    }

    @Agi(value = "test.agi", support = DefaultAgiSupport.class)
    private static final class TestScript extends AgiAbstractScript {
        private final boolean fail;
        private int hangups;
        private TestScript(boolean fail) { this.fail = fail; }
        @Override public void hangup(AgiSupport support) { hangups++; }
        @Override public void service(AgiSupport support) {
            if (fail) { throw new IllegalStateException("synthetic-service-failure"); }
        }
    }
}
