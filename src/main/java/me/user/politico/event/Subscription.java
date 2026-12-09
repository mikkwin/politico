package me.user.politico.event;

/** Handle used to unregister an event listener. */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    @Override
    void close();
}
