import java.util.Objects;

/**
 * Minimal zero-dependency test runner so the checks need nothing beyond a JDK.
 */
public final class TestRunner {

    public interface ThrowingRunnable {
        void run() throws Exception;
    }

    private final String suite;
    private int passed;
    private int failed;

    public TestRunner(String suite) {
        this.suite = suite;
        System.out.println("== " + suite + " ==");
    }

    public void test(String name, ThrowingRunnable body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS " + name);
        } catch (Throwable thrown) {
            failed++;
            System.out.println("  FAIL " + name + ": " + thrown);
        }
    }

    public int summary() {
        System.out.println(suite + ": " + passed + " passed, " + failed + " failed");
        return failed == 0 ? 0 : 1;
    }

    public static void assertEquals(String message, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " - expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void assertTrue(String message, boolean condition) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(String message, boolean condition) {
        assertTrue(message, !condition);
    }

    public static <T extends Throwable> T assertThrows(Class<T> expectedType, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return expectedType.cast(thrown);
            }
            throw new AssertionError("expected " + expectedType.getSimpleName() + " but got " + thrown, thrown);
        }
        throw new AssertionError("expected " + expectedType.getSimpleName() + " to be thrown");
    }
}
