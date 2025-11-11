import edu.io.net.GameServerConnector;
import edu.io.net.SocketConnector;
import edu.io.net.Version;
import edu.io.net.command.*;
import edu.io.net.server.GameServer;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

public class ServerTest {
    private static Thread thread;
    private static final int PORT = 1313;
    private static final String connStr = "tcp://localhost:" + PORT;
    private GameServerConnector gsc;
    private AtomicReference<Command> resp;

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
        resp = new AtomicReference<>();

    }

    private void issueCommandAndAssert(Command cmd, Consumer<CommandAck> code) {
        gsc.issueCommand(cmd, resp::set);
        await().atMost(1, SECONDS)
                .untilAsserted(() -> {
                    if  ((resp.get() instanceof CommandAck res)) {
                        code.accept(res);
                    }
                });
    }

    @Test
    void can_connect_to_server() {
        Assertions.assertTrue(gsc.isConnected());
    }

    @Test
    void echo_responds() {
        var cmd = new EchoCmd("hello");
        gsc.issueCommand(cmd, resp::set);
        await().atMost(1, SECONDS)
            .untilAsserted(() -> {
                if ((resp.get() instanceof CommandAck res)
                    && (res.resCmd() instanceof EchoCmd echoCmd)) {
                    Assertions.assertEquals(cmd.msg(), echoCmd.msg());
                }
                else Assertions.fail();
            });
    }

    @Test
    void handshake_successful() {
        var cmd = new HandshakeCmd(
                "%d.%d".formatted(Version.MAJOR, Version.MINOR));
        issueCommandAndAssert(cmd, (ack) -> {
            if (ack.resCmd() instanceof HandshakeReCmd handshakeReCmd) {
                Assertions.assertEquals(
                        HandshakeReCmd.Status.OK,
                        handshakeReCmd.status);
            }
        });
    }

    @Test
    void handshake_failed_when_version_is_too_low() {
        var cmd = new HandshakeCmd("0.1");
        issueCommandAndAssert(cmd, (ack) -> {
            if (ack.resCmd() instanceof HandshakeReCmd handshakeReCmd) {
                Assertions.assertEquals(
                        HandshakeReCmd.Status.LIB_VERSION_TOO_LOW,
                        handshakeReCmd.status
                );
            }
        });
    }

    @Test
    void handshake_failed_when_version_is_malformed() {
        var cmd = new HandshakeCmd("3");
        issueCommandAndAssert(cmd, (ack) -> {
            if (ack.resCmd() instanceof HandshakeReCmd handshakeReCmd) {
                Assertions.assertEquals(
                        HandshakeReCmd.Status.LIB_VERSION_MALFORMED,
                        handshakeReCmd.status
                );
            }
        });
    }

}
