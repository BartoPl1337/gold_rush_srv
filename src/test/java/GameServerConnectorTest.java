import edu.io.Command;
import edu.io.GameServerConnector;
import edu.io.NetworkConnector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;

public class GameServerConnectorTest {

    private final String CONN_STR_MIN = "tcp://localhost:1313";
    private final String CONN_STR_WITH_UID = "tcp://321364@localhost:1313";

    private GameServerConnector gsc;
    private NetworkConnector nc_dumb;
    private NetworkConnector nc_fail;
    private NetworkConnector nc_spy;
    private String nc_spy_scheme;
    private String nc_spy_host;
    private int nc_spy_port;
    private String nc_spy_userInfo;
    private boolean test;
    private int testi;

    @BeforeEach
    void setUp() {
        gsc = new GameServerConnector(CONN_STR_MIN);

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

        nc_fail = new NetworkConnector() {
            @Override
            public void connect(URI uri) throws IOException {
                throw new IOException();
            }
        };
    }

    @Test
    void connString_must_include_addr_and_port() {
        Assertions.assertDoesNotThrow(() -> {
            new GameServerConnector(CONN_STR_MIN);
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
        Assertions.assertFalse(gsc.isConnected());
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
        Assertions.assertTrue(gsc.isConnected());

        test = false;
        gsc.connect().onSuccess(() -> test = true);
        Assertions.assertTrue(test);
    }

    @Test
    void if_gsc_pass_conn_params_to_network_connector() {
        var gsc =  new GameServerConnector(CONN_STR_WITH_UID, nc_spy);
        Assertions.assertDoesNotThrow(() ->
                gsc.connect());
        Assertions.assertEquals("localhost", nc_spy_host);
        Assertions.assertEquals(1313, nc_spy_port);
        Assertions.assertEquals("321364", nc_spy_userInfo);
    }

    @Test
    void connect_can_fail() {
        var gsc = new GameServerConnector(CONN_STR_MIN, nc_fail);
        Assertions.assertDoesNotThrow(() -> {
            testi = 0;
            gsc.connect()
                    .onSuccess(() -> testi = 1)
                    .onFailure(() -> testi = 2);
            Assertions.assertEquals(2, testi);
        });
        Assertions.assertFalse(gsc.isConnected());
    }
}
