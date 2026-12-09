package me.user.politico.event;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Plugin-wide, synchronous event dispatcher.
 * Events run on the thread that calls publish(). Subscribers that touch Bukkit
 * objects must schedule that work on the server thread if publication can occur
 * asynchronously.
 */
public final class EventDispatcher {
    private final ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Consumer<?>>> listeners =
            new ConcurrentHashMap<>();
    private final Logger logger;

    public EventDispatcher(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    /** Register a listener and return a handle that can unregister it. */
    public <E> Subscription subscribe(Class<E> eventType, Consumer<? super E> listener) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(listener, "listener");

        CopyOnWriteArrayList<Consumer<?>> eventListeners =
                listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>());
        eventListeners.add(listener);

        return () -> {
            eventListeners.remove(listener);
        };
    }

    /** Publish to listeners registered for this event's exact class. */
    public <E> void publish(E event) {
        Objects.requireNonNull(event, "event");
        CopyOnWriteArrayList<Consumer<?>> eventListeners = listeners.get(event.getClass());
        if (eventListeners == null) return;

        for (Consumer<?> rawListener : eventListeners) {
            try {
                @SuppressWarnings("unchecked")
                Consumer<E> listener = (Consumer<E>) rawListener;
                listener.accept(event);
            } catch (RuntimeException exception) {
                logger.log(Level.SEVERE,
                        "An event listener failed while handling " + event.getClass().getSimpleName(),
                        exception);
            }
        }
    }

    /** Remove every registered listener, normally during plugin shutdown. */
    public void clear() {
        listeners.clear();
    }
}
