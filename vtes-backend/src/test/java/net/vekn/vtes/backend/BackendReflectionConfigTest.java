package net.vekn.vtes.backend;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.messages.GameStateMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that every {@code net.vekn.vtes.client.*} DTO reachable from {@link GameStateMessage}
 * is registered in {@link BackendReflectionConfig} so GraalVM native-image Jackson serialization
 * never emits empty objects ({@code {}}) for newly added records.
 */
class BackendReflectionConfigTest {

    @Test
    void registersAllClientProjectionTypesReachableFromGameStateMessage() {
        RegisterForReflection annotation = BackendReflectionConfig.class
                .getAnnotation(RegisterForReflection.class);
        Set<Class<?>> registered = Arrays.stream(annotation.targets()).collect(Collectors.toSet());

        Set<Class<?>> reachableClientTypes = new HashSet<>();
        Set<Class<?>> visited = new HashSet<>();
        Queue<Type> queue = new ArrayDeque<>();
        queue.add(GameStateMessage.class);

        while (!queue.isEmpty()) {
            Type next = queue.poll();
            if (next instanceof ParameterizedType pt) {
                queue.add(pt.getRawType());
                queue.addAll(Arrays.asList(pt.getActualTypeArguments()));
                continue;
            }
            if (!(next instanceof Class<?> clazz) || !visited.add(clazz)) {
                continue;
            }
            String pkg = clazz.getPackageName();
            if (pkg.startsWith("net.vekn.vtes.client") && !clazz.isEnum()) {
                reachableClientTypes.add(clazz);
            }
            if (clazz.isRecord() && pkg.startsWith("net.vekn.vtes.")) {
                for (RecordComponent component : clazz.getRecordComponents()) {
                    queue.add(component.getGenericType());
                }
            }
            if (clazz.isSealed()) {
                queue.addAll(Arrays.asList(clazz.getPermittedSubclasses()));
            }
        }

        Set<String> missing = reachableClientTypes.stream()
                .filter(c -> !registered.contains(c))
                .map(Class::getName)
                .sorted()
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));

        assertTrue(missing.isEmpty(),
                "Client DTO classes reachable from GameStateMessage missing from BackendReflectionConfig: " + missing);
    }
}
