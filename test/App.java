import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

/** Uses CPU time until the profiler in this JVM pushes a profile to the Pyroscope endpoint of this app. */
public class App {
  public static void main(String[] args) throws Exception {
    AtomicBoolean received = new AtomicBoolean();
    HttpServer server = HttpServer.create(new InetSocketAddress(4040), 0);
    server.createContext("/ingest", exchange -> {
      byte[] profile = exchange.getRequestBody().readAllBytes();
      System.out.printf("received %d bytes on %s%n", profile.length, exchange.getRequestURI());
      exchange.sendResponseHeaders(200, -1);
      exchange.close();
      received.set(profile.length > 0);
    });
    server.start();

    Instant deadline = Instant.now().plus(Duration.ofSeconds(30));
    double sum = 0;
    while (!received.get() && Instant.now().isBefore(deadline)) {
      for (int i = 0; i < 1_000_000; i++) {
        sum += Math.sqrt(i);
      }
    }
    System.out.println(received.get() ? "PASS" : "FAIL: no profile within 30 seconds, sum " + sum);
    System.exit(received.get() ? 0 : 1);
  }
}
