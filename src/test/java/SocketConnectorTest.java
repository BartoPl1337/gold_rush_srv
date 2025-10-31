import edu.io.Command;
import edu.io.GameServerConnector;
import edu.io.SocketConnector;
import org.junit.jupiter.api.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SocketConnectorTest {
    private static final int PORT = 1313;

    private volatile String testm;

    private static ServerSocket serverSocket;
    private Socket clientSocket;
    private InputStream sockIn;
    private OutputStream sockOut;

    private GameServerConnector gsc;

    @BeforeAll
    static void beforeAll() throws IOException {
        serverSocket = new ServerSocket(PORT);
        serverSocket.setSoTimeout(100);
    }

    @BeforeEach
    void beforeEach() throws IOException {
        Thread.startVirtualThread(() -> {
            try {
                clientSocket = serverSocket.accept();
                sockIn = clientSocket.getInputStream();
                sockOut = clientSocket.getOutputStream();
                handleCmdFromClient();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        gsc = new GameServerConnector(
                "tcp://localhost:" + PORT,
                new SocketConnector());
    }

    @AfterAll
    static void afterAll() throws IOException {
        serverSocket.close();
    }

    @AfterEach
    void afterEach() throws IOException {
        clientSocket.close();
        gsc = null;
    }

    // --- "server" methods
    private void sendCmdToClient(Command cmd) throws IOException {
        var objOut = new ObjectOutputStream(sockOut);
        objOut.writeObject(cmd);
        sockOut.flush();
    }

    private void handleCmdFromClient() {
        Thread.startVirtualThread(() -> {
            try (var in = new ObjectInputStream(sockIn)) {
                if (in.readObject() instanceof EchoCmd echoCmd) {
                    sendCmdToClient(echoCmd);
                }
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    // --- tests
    @Test
    void can_connect_to_server() throws IOException {
        Assertions.assertDoesNotThrow(() -> {
            gsc.connect();
        });
    }

    @Test
    void can_receive_cmd_from_server() throws IOException, InterruptedException {
        var cnt = new CountDownLatch(1);
        gsc.connect()
            .onMsgFromServer(cmd -> {
                Assertions.assertDoesNotThrow(() -> {
                    var msgCmd = (MsgCmd) cmd;
                    testm = msgCmd.msg();
                    cnt.countDown();
                });
            });
        sendCmdToClient(new MsgCmd("hello"));

        cnt.await(1, TimeUnit.SECONDS);
        Assertions.assertEquals("hello", testm);
    }

    @Test
    void echoes() throws InterruptedException {
        var cnt = new CountDownLatch(1);
        gsc.connect()
            .onMsgFromServer(cmd -> {
                Assertions.assertDoesNotThrow(() -> {
                    var echoCmd = (EchoCmd) cmd;
                    testm = echoCmd.msg();
                    cnt.countDown();
                });
            })
            .issueCommand(new EchoCmd("echo echo echo"));

        cnt.await(1, TimeUnit.SECONDS);
        Assertions.assertEquals("echo echo echo", testm);
    }
}
