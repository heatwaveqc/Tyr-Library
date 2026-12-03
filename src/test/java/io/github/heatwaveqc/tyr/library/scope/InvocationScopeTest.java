package io.github.heatwaveqc.tyr.library.scope;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class InvocationScopeTest {
    @Test void nestedIndependentAndExceptionalFramesRestore() {
        var first = new InvocationScope<String>();
        var second = new InvocationScope<Integer>();
        assertNull(first.current());
        first.run("outer", () -> {
            assertEquals("outer", first.current());
            second.run(3, () -> {
                assertEquals(3, second.current());
                assertEquals("outer", first.current());
            });
            assertNull(second.current());
            assertThrows(IllegalStateException.class, () -> first.run("inner", () -> {
                assertEquals("inner", first.current());
                throw new IllegalStateException();
            }));
            assertEquals("outer", first.current());
        });
        assertNull(first.current());
    }

    @Test void framesAreThreadLocal() throws InterruptedException {
        var scope = new InvocationScope<String>();
        var seen = new AtomicReference<String>("not executed");
        scope.run("parent", () -> {
            Thread t = new Thread(() -> seen.set(scope.current()));
            t.start();
            try { t.join(); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new AssertionError(ex); }
            assertNull(seen.get());
            assertEquals("parent", scope.current());
        });
        assertNull(scope.current());
    }

    @Test void completionRequiresNativeAcceptanceExactIdentityAndNormalReturn() {
        var scope = new CompletionReceiptScope<String>();
        var actor = new String("actor");
        var equalButDistinct = new String("actor");
        var count = new AtomicInteger();
        scope.around(actor, () -> {
            scope.accept(equalButDistinct,true);
            scope.accept(actor,false);
            scope.around(equalButDistinct, () -> {
                scope.accept(actor,true);
                return 0;
            },count::incrementAndGet);
            return false;
        },count::incrementAndGet);
        assertEquals(0,count.get());
        assertFalse(scope.around(actor, () -> {
            scope.accept(actor,true); scope.accept(actor,true);
            return false;
        },count::incrementAndGet));
        assertEquals(1,count.get());
        assertThrows(IllegalStateException.class, () -> scope.around(actor, () -> {
            scope.accept(actor,true);
            throw new IllegalStateException();
        },count::incrementAndGet));
        scope.around(actor, () -> 0,count::incrementAndGet);
        assertEquals(1,count.get());
        assertThrows(IllegalStateException.class, () -> scope.around(actor, () -> {
            scope.accept(actor,true); return true;
        }, () -> { throw new IllegalStateException(); }));
        scope.around(actor, () -> 0,count::incrementAndGet);
        assertEquals(1,count.get());
    }
}
