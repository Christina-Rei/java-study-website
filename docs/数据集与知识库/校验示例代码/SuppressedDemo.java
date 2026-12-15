public class SuppressedDemo {
    static class R implements AutoCloseable {
        private final String name;

        R(String name) {
            this.name = name;
        }

        public void close() {
            throw new IllegalStateException(name + " close failed");
        }
    }

    public static void main(String[] args) {
        try (R a = new R("A"); R b = new R("B")) {
            throw new RuntimeException("body failed");
        } catch (RuntimeException e) {
            System.out.println("main: " + e.getMessage());
            System.out.println("suppressed: " + e.getSuppressed()[0].getMessage());
            System.out.println("suppressed count: " + e.getSuppressed().length);
        }
    }
}
