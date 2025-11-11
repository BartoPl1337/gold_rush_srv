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

    private void issueCommandAndThen(Command cmd, Consumer<CommandAck> code) {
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
                    && (res.resCmd() instanceof EchoCmdRe echoCmdRe)) {
                    Assertions.assertEquals(cmd.msg, echoCmdRe.msg);
                }
                else Assertions.fail();
            });
    }

    @Test
    void handshake_successful() {
        var cmd = new HandshakeCmd(
                "%d.%d".formatted(Version.MAJOR, Version.MINOR));
        issueCommandAndThen(cmd, (ack) -> {
            Assertions.assertEquals(
                    HandshakeCmdRe.Status.OK,
                    ack.resCmd().status()
            );
        });
    }

    @Test
    void handshake_failed_when_version_is_too_low() {
        var cmd = new HandshakeCmd("0.1");
        issueCommandAndThen(cmd, (ack) -> {
            Assertions.assertEquals(
                    HandshakeCmdRe.Status.LIB_VERSION_TOO_LOW,
                    ack.resCmd().status()
            );
        });
    }

    @Test
    void handshake_failed_when_version_is_malformed() {
        var cmd = new HandshakeCmd("3");
        issueCommandAndThen(cmd, (ack) -> {
            Assertions.assertEquals(
                    HandshakeCmdRe.Status.LIB_VERSION_MALFORMED,
                    ack.resCmd().status()
            );
        });
    }

    @Test
    void join_player_successful() {
        var cmd = new JoinGameCmd("ziutek");
        issueCommandAndThen(cmd, (ack) -> {
            Assertions.assertEquals(
                    JoinGameCmdRe.Status.OK,
                    ack.resCmd().status()
            );
        });
    }

    @Test
    void cannot_join_twice() {
        var cmd = new JoinGameCmd("ziutek");
        issueCommandAndThen(cmd, (ack) -> {});
        issueCommandAndThen(cmd, (ack) -> {
            Assertions.assertEquals(
                    JoinGameCmdRe.Status.ALREADY_CONNECTED,
                    ack.resCmd().status()
            );
        });
    }

    @Test
    void after_joining_player_get_clientId() {
        var cmd = new JoinGameCmd("ziutek");
        issueCommandAndThen(cmd, (ack) -> {
            if (ack.resCmd() instanceof JoinGameCmdRe joinGameCmdRe) {
                Assertions.assertNotNull(joinGameCmdRe.clientId);
                Assertions.assertFalse(joinGameCmdRe.clientId.isBlank());
            }
        });
    }

    @Test
    void player_can_leave_game() {
        var joinCmd = new JoinGameCmd("ziutek");
        issueCommandAndThen(joinCmd, (joinAck) -> {
            if (joinAck.resCmd() instanceof JoinGameCmdRe joinGameCmdRe) {
                var clientId = joinGameCmdRe.clientId;
                var leaveCmd = new LeaveGameCmd(clientId);
                issueCommandAndThen(leaveCmd, leaveRe -> {
                    Assertions.assertEquals(
                            LeaveGameCmdRe.Status.OK,
                            leaveRe.resCmd().status()
                    );
                });
            }
        });
    }

    @Test
    void cannot_leave_game_if_not_connected() {
        issueCommandAndThen(new JoinGameCmd("ziutek"), joinAck -> {
            if (joinAck.resCmd() instanceof JoinGameCmdRe joinGameCmdRe) {
                var leaveCmd = new LeaveGameCmd(joinGameCmdRe.clientId);
                issueCommandAndThen(leaveCmd, leave1Ack -> {
                    issueCommandAndThen(leaveCmd, leave2Ack -> {
                        Assertions.assertEquals(
                                LeaveGameCmdRe.Status.CLIENT_NOT_CONNECTED,
                                leave2Ack.resCmd().status());
                    });
                });
            }
        });
    }



}
