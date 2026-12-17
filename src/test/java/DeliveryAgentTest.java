import Model.DeliveryAgent;
import Model.DeliveryAgentDAO;
import org.junit.jupiter.api.*;

import java.util.List;

/**
 * GreenLoop - Requirement 4: Manage Delivery Agents
 *
 * Tests Add, retrieve, and delete operations for delivery agents
 * using the DeliveryAgentDAO.
 *
 * Note: Tests may fail if the agent ID is referenced by an existing
 * order (foreign key constraint). Ensure no orders reference testID
 * before running.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DeliveryAgentTest {

    static DeliveryAgentDAO dao;
    static int testID = 9999;

    @BeforeAll
    public static void setupAll() {
        System.out.println("Setting up DeliveryAgentDAO before all tests");
        dao = new DeliveryAgentDAO();
    }

    @BeforeEach
    public void setupEach() {
        System.out.println("Starting new test");
    }

    /**
     * Test 1: Add a new delivery agent to the GreenLoop system.
     * Verifies that a delivery agent record can be inserted without error.
     */
    @Test
    @Order(1)
    public void testAddDeliveryAgent() {
        DeliveryAgent agent = new DeliveryAgent(
                testID,
                "TestDriver",
                "0712345678",
                "GL-TEST-001",       // Vehicle registration number
                "Van",               // Vehicle type
                "Available"          // Status
        );
        dao.addDeliveryAgent(agent);
        Assertions.assertTrue(true, "Delivery agent should be added without error");
    }

    /**
     * Test 2: Retrieve all delivery agents and confirm the test agent is present.
     */
    @Test
    @Order(2)
    public void testGetAllDeliveryAgents() {
        List<DeliveryAgent> list = dao.getAllDeliveryAgents();
        boolean found = list.stream().anyMatch(a -> a.getAgentID() == testID);
        Assertions.assertTrue(found, "Newly added delivery agent should appear in the list");
    }

    /**
     * Test 3: Delete the test delivery agent and confirm removal.
     */
    @Test
    @Order(3)
    public void testDeleteDeliveryAgent() {
        dao.deleteDeliveryAgent(testID);
        List<DeliveryAgent> list = dao.getAllDeliveryAgents();
        boolean found = list.stream().anyMatch(a -> a.getAgentID() == testID);
        Assertions.assertFalse(found, "Deleted delivery agent should no longer appear in the list");
    }

    @AfterEach
    public void tearDownEach() {
        System.out.println("Finished test.\n");
    }

    @AfterAll
    public static void tearDownAll() {
        System.out.println("All DeliveryAgent tests finished.");
    }
}
