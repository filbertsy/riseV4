package client.podium.event;

import client.podium.PodiumClient;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Reflection-backed event dispatcher.
 *
 * Listener collections are copy-on-write because events are posted frequently
 * while modules may be enabled or disabled during gameplay.
 */
public final class EventBus {

    private record ListenerEntry(Object listener, Method method, EventPriority priority) {}

    private final Map<Class<? extends Event>, CopyOnWriteArrayList<ListenerEntry>> listeners =
        new ConcurrentHashMap<>();

    public void subscribe(Object listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }

        for (Method method : listener.getClass().getMethods()) {
            if (!method.isAnnotationPresent(EventHandler.class)) {
                continue;
            }

            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || !Event.class.isAssignableFrom(parameters[0])) {
                PodiumClient.LOGGER.warn("Ignoring invalid event handler {}#{}",
                    listener.getClass().getName(), method.getName());
                continue;
            }

            @SuppressWarnings("unchecked")
            Class<? extends Event> eventType = (Class<? extends Event>) parameters[0];

            ListenerEntry entry = new ListenerEntry(
                listener, method, method.getAnnotation(EventHandler.class).priority()
            );

            CopyOnWriteArrayList<ListenerEntry> entries =
                listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>());

            boolean alreadyRegistered = entries.stream().anyMatch(existing ->
                existing.listener() == listener && existing.method().equals(method)
            );

            if (!alreadyRegistered) {
                entries.add(entry);
                entries.sort(Comparator.comparingInt(
                    (ListenerEntry value) -> value.priority().ordinal()
                ).reversed());
            }
        }
    }

    public void unsubscribe(Object listener) {
        if (listener == null) {
            return;
        }

        listeners.forEach((eventType, entries) -> {
            entries.removeIf(entry -> entry.listener() == listener);
            if (entries.isEmpty()) {
                listeners.remove(eventType, entries);
            }
        });
    }

    public <T extends Event> T post(T event) {
        if (event == null) {
            return null;
        }

        List<ListenerEntry> entries = listeners.get(event.getClass());
        if (entries == null || entries.isEmpty()) {
            return event;
        }

        for (ListenerEntry entry : entries) {
            try {
                entry.method().invoke(entry.listener(), event);
            } catch (InvocationTargetException exception) {
                Throwable cause = exception.getCause() == null ? exception : exception.getCause();
                PodiumClient.LOGGER.error(
                    "Event handler {}#{} failed",
                    entry.listener().getClass().getName(),
                    entry.method().getName(),
                    cause
                );
            } catch (ReflectiveOperationException | RuntimeException exception) {
                PodiumClient.LOGGER.error(
                    "Could not invoke event handler {}#{}",
                    entry.listener().getClass().getName(),
                    entry.method().getName(),
                    exception
                );
            }

            if (event instanceof CancellableEvent cancellable && cancellable.isCancelled()) {
                break;
            }
        }

        return event;
    }
}
