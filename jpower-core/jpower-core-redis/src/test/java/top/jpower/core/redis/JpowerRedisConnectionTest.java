package top.jpower.core.redis;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import top.jpower.core.redis.connection.JpowerRedisConnection;
import top.jpower.core.redis.handler.*;
import top.jpower.core.redis.properties.RedisProperties;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JpowerRedisConnectionTest {
    private final RedisConnection raw = mock(RedisConnection.class);
    private final RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
    private final RedisProperties props = new RedisProperties();
    private final RedisPrefixHandler prefix = new RedisPrefixHandler() {
        public String getPrefix(String key) { return "app"; }
        public boolean deleteForAll(String key) { return false; }
    };
    private JpowerStringRedisTemplate template() {
        when(factory.getConnection()).thenReturn(raw);
        return new JpowerStringRedisTemplate(factory, props, prefix);
    }

    @Test void streamOverloadsAndLuaSharePhysicalKeyAndLeaveArgumentsUntouched() {
        var template = template(); var streamKeys = new ArrayList<String>();
        when(raw.xAdd(any(MapRecord.class), any(RedisStreamCommands.XAddOptions.class))).thenAnswer(call -> {
            var record = (MapRecord<byte[],byte[],byte[]>)call.getArgument(0);
            streamKeys.add(new String(record.getStream(), StandardCharsets.UTF_8));
            return RecordId.of("1-0");
        });
        var record = StreamRecords.mapBacked(Map.of("json", "{}")).withStreamKey("rt:key");
        template.opsForStream().add(record);
        template.opsForStream().add(record, RedisStreamCommands.XAddOptions.none());
        assertEquals(List.of("app:rt:key", "app:rt:key"), streamKeys);
        var scriptKeys = new ArrayList<String>();
        when(raw.evalSha(anyString(), any(), anyInt(), any(byte[][].class))).thenAnswer(call -> {
            byte[][] values = (byte[][])call.getRawArguments()[3];
            scriptKeys.add(new String(values[0], StandardCharsets.UTF_8));
            assertEquals("rt:argument", new String(values[1], StandardCharsets.UTF_8));
            return 1L;
        });
        assertEquals(1L, template.execute(new DefaultRedisScript<Long>("return 1", Long.class), List.of("rt:key"), "rt:argument"));
        assertEquals(List.of("app:rt:key"), scriptKeys);
    }

    @Test void commandsAdaptersImplementAllAbstractMethodsAndCannotRecurseThroughDefaults() throws Exception {
        for (Class<?> api : List.of(RedisStreamCommands.class, RedisScriptingCommands.class)) {
            for (var method : api.getMethods()) {
                if (Modifier.isAbstract(method.getModifiers())) {
                    assertEquals(JpowerRedisConnection.class,
                            JpowerRedisConnection.class.getMethod(method.getName(), method.getParameterTypes()).getDeclaringClass(), method.toString());
                }
            }
        }
    }

    @Test void scriptArgumentsAreCopiedAndOnlyKeyPositionsAreMapped() {
        var connection = new JpowerRedisConnection(raw, props.getPrefix(), prefix,
                new PrefixRedissonHandler(props.getPrefix(), prefix));
        byte[] key = "rt:key".getBytes(StandardCharsets.UTF_8);
        byte[] argument = "rt:argument".getBytes(StandardCharsets.UTF_8);
        byte[][] input = {key, argument};
        var captured = new java.util.concurrent.atomic.AtomicReference<byte[][]>();
        when(raw.eval(any(byte[].class), eq(ReturnType.INTEGER), eq(1), any(byte[][].class))).thenAnswer(call -> {
            captured.set((byte[][])call.getRawArguments()[3]); return 1L;
        });
        connection.scriptingCommands().eval("return 1".getBytes(StandardCharsets.UTF_8), ReturnType.INTEGER, 1, input);
        assertSame(key, input[0]); assertSame(argument, input[1]);
        assertEquals("app:rt:key", new String(captured.get()[0], StandardCharsets.UTF_8));
        assertSame(argument, captured.get()[1]);
    }
}
