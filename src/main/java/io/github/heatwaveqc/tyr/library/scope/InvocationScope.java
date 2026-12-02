package io.github.heatwaveqc.tyr.library.scope;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Synchronous, instance-local, thread-local top-frame scope. An inner action
 * shadows the outer action completely, even when its attribution is unresolved.
 * Always restores the prior frame on return or exception. Not an async context,
 * persisted receipt, global event bus or source of gameplay authorization.
 */
public final class InvocationScope<F> {
    private final ThreadLocal<F> active = new ThreadLocal<>();

    /** Borrow the current thread's top frame, or null outside an invocation. */
    public F current() { return active.get(); }

    public <T> T around(F frame, Supplier<T> action) {
        Objects.requireNonNull(frame, "frame");
        Objects.requireNonNull(action, "action");
        F previous = active.get();
        active.set(frame);
        try {
            return action.get();
        } finally {
            if (previous == null) active.remove();
            else active.set(previous);
        }
    }

    public void run(F frame, Runnable action) {
        Objects.requireNonNull(action, "action");
        around(frame, () -> { action.run(); return null; });
    }
}
