package io.github.heatwaveqc.tyr.library.scope;

import java.util.function.Supplier;

/**
 * Coalesce accepted native effects from the exact actor (identity, not equals)
 * into one completion callback per normally returning synchronous invocation.
 * The native adapter proves acceptance; this does not infer it from the return
 * value, issue currency, or deduplicate separate invocations.
 */
public final class CompletionReceiptScope<A> {
    private static final class Frame<A> {
        final A actor;
        boolean accepted;
        Frame(A actor) { this.actor = actor; }
    }
    private final InvocationScope<Frame<A>> scope = new InvocationScope<>();

    public <T> T around(A actor, Supplier<T> operation, Runnable completed) {
        var frame = new Frame<>(actor);
        return scope.around(frame, () -> {
            T result = operation.get();
            if (frame.accepted) completed.run();
            return result;
        });
    }

    /** Match only the top frame. False or mismatched actor has no effect. */
    public void accept(A actor, boolean accepted) {
        var frame = scope.current();
        if (accepted && frame != null && frame.actor == actor) frame.accepted = true;
    }
}
