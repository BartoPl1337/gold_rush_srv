import edu.io.net.GameServerConnector;
import edu.io.net.SocketConnector;
import edu.io.net.command.CommandAck;
import edu.io.net.command.EchoCmd;
import edu.io.net.server.GameServer;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

public class ServerTest {
    private static Thread thread;
    private static final int PORT = 1313;
    private static final String connStr = "tcp://localhost:" + PORT;
    private GameServerConnector gsc;

    @BeforeAll
    static void beforeAll() {
        thread = Thread.startVirtualThread(() -> {
            try {
                new GameServer(PORT).start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @AfterAll
    static void afterAll() {
        thread.interrupt();
    }

    @BeforeEach
    void beforeEach() {
        gsc = new GameServerConnector(connStr, new SocketConnector());
        gsc.connect();
    }


    @Test
    void can_connect_to_server() {
        Assertions.assertTrue(gsc.isConnected());
    }

    @Test
    void echo_responds() {
        var response = new AtomicReference<>();
        var cmd = new EchoCmd("hello");
        gsc.issueCommand(cmd, response::set);
        await().atMost(1, SECONDS)
            .untilAsserted(() -> {
                if ((response.get() instanceof CommandAck res)
                    && (res.resCmd() instanceof EchoCmd echoCmd)) {
                    Assertions.assertEquals(cmd.msg(), echoCmd.msg());
                }
                else Assertions.fail();
            });
    }

}
