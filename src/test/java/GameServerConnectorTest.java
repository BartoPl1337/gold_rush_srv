import edu.io.Command;
import edu.io.GameServerConnector;
import edu.io.NetworkConnector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;

public class GameServerConnectorTest {

    private final String CONN_STR_MINIMAL = "tcp://localhost:1313";

    private GameServerConnector gsc;
    private NetworkConnector nc_dumb;
    private NetworkConnector nc_spy;
    private String nc_spy_scheme;
    private String nc_spy_host;
    private int nc_spy_port;
    private String nc_spy_userInfo;
    private boolean test;

    @BeforeEach
    void setUp() {
        gsc = new GameServerConnector(CONN_STR_MINIMAL);
        nc_dumb = new NetworkConnector() {
            @Override
            public void connect(URI uri) throws IOException {}
        };
        nc_spy = new NetworkConnector() {
            @Override
            public void connect(URI uri) throws IOException {
                nc_spy_scheme = uri.getScheme();
                nc_spy_host = uri.getHost();
                nc_spy_port = uri.getPort();
                nc_spy_userInfo = uri.getUserInfo();
            }
        };
    }

    @Test
    void connString_must_include_addr_and_port() {
        Assertions.assertDoesNotThrow(() -> {
            new GameServerConnector(CONN_STR_MINIMAL);
        });
        var strs = new String[] {
                null, "", "localhost", ":", "localhost:", "155,555?:1313",
                ":1313", "localhost:1313"
        };
        for (var str : strs) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                new GameServerConnector(str);
            });

        }
    }

    @Test
    void after_creation_status_should_be_DISCONNECTED() {
        Assertions.assertEquals(
                GameServerConnector.State.DISCONNECTED,
                gsc.state());
    }

    @Test
    void GameServerConnector_interface_is_fluent() {
        var rets = new GameServerConnector[] {
                gsc.connect(),
                gsc.disconnect(),
                gsc.issueCommand(new Command() {}),
        };
        for (var ret : rets) {
            Assertions.assertEquals(gsc, ret);
        }
    }

    @Test
    void can_connect() {
        Assertions.assertDoesNotThrow(() ->
                gsc.connect());
        Assertions.assertEquals(
                GameServerConnector.State.CONNECTED,
                gsc.state());

        test = false;
        gsc.connect().onSuccess(() -> test = true);
        Assertions.assertTrue(test);
    }

    @Test
    void if_gsc_pass_conn_params_to_network_connector() {
        var gsc =  new GameServerConnector(CONN_STR_MINIMAL, nc_spy);
        Assertions.assertDoesNotThrow(() ->
                gsc.connect());
        Assertions.assertEquals("localhost", nc_spy_host);
        Assertions.assertEquals(1313, nc_spy_port);
    }

}
