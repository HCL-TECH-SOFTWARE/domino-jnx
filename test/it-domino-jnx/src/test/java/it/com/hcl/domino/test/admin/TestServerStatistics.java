package it.com.hcl.domino.test.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hcl.domino.admin.ServerStatistics;
import com.hcl.domino.exception.ServerNotFoundException;
import it.com.hcl.domino.test.AbstractNotesRuntimeTest;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

public class TestServerStatistics extends AbstractNotesRuntimeTest {

  public static final String ENV_SERVER = "SERVER_STATISTICS_SERVER";

  private ServerStatistics serverStatistics;
  private final String server = System.getenv(TestServerStatistics.ENV_SERVER);

  @BeforeEach
  void setStats() {
    serverStatistics = getClient().getServerStatistics();
  }

  @Test
  @EnabledIfEnvironmentVariable(named = TestServerStatistics.ENV_SERVER, matches = ".*")
  public void testGetStatisticsNonExistent() {
    Map<String, String> stats = serverStatistics
        .fetchFromServer(server, "NonExistent", "Invalid");

    assertNotNull(stats);
    assertTrue(stats.isEmpty());
  }

  @Test
  @EnabledIfEnvironmentVariable(named = TestServerStatistics.ENV_SERVER, matches = ".*")
  public void testGetStatisticsSingle() {
    Map<String, String> stats = serverStatistics
        .fetchFromServer(server, "Server", "AvailabilityIndex");

    assertNotNull(stats);
    assertEquals(1, stats.size());
    assertTrue(stats.containsKey("Server.AvailabilityIndex"));
  }

  @Test
  @EnabledIfEnvironmentVariable(named = TestServerStatistics.ENV_SERVER, matches = ".*")
  public void testGetStatisticsMulti() {
    Map<String, String> stats = serverStatistics
        .fetchFromServer(server, "Server", "*");

    assertNotNull(stats);
    assertTrue(stats.size() > 1);
    assertTrue(stats.containsKey("Server.AvailabilityIndex"));
  }

  @Test
  @EnabledIfEnvironmentVariable(named = TestServerStatistics.ENV_SERVER, matches = ".*")
  public void testGetStatisticsInvalidServer() {
    assertThrows(ServerNotFoundException.class,
        () -> serverStatistics.fetchFromServer("Invalid", "*", "*"));
  }

  @Test
  @EnabledIfEnvironmentVariable(named = TestServerStatistics.ENV_SERVER, matches = ".*")
  public void testGetStatisticsNullServer() {
    assertThrows(NullPointerException.class,
        () -> serverStatistics.fetchFromServer(null, "*", "*"));
  }
}
