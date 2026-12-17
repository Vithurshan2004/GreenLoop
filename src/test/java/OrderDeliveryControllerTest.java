import Controller.OrderDeliveryController;
import Model.OrderDeliveryDAO;
import Model.Order;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GreenLoop - Requirement 6: Assign Delivery Agents to Orders
 *
 * Tests the OrderDeliveryController using a stub DAO to isolate
 * business logic from the database layer. Verifies that orders
 * assigned to a delivery agent are correctly retrieved.
 *
 * Uses reflection to inject the stub DAO into the controller,
 * avoiding any real database connections during testing.
 */
class OrderDeliveryControllerTest {

    private static OrderDeliveryDAOStub stubDao;
    private static OrderDeliveryController controller;

    @BeforeAll
    static void beforeAll() throws Exception {
        stubDao = new OrderDeliveryDAOStub();
        controller = new OrderDeliveryController();

        // Inject the stub DAO into the controller via reflection
        java.lang.reflect.Field daoField = OrderDeliveryController.class.getDeclaredField("orderDeliveryDAO");
        daoField.setAccessible(true);
        daoField.set(controller, stubDao);
    }

    /**
     * Test: Verify that getOrdersForAgent() returns the correct list
     * of orders assigned to a specific delivery agent.
     */
    @Test
    void testGetOrdersForAgent_returnsOrderList() {
        int agentId = 1;

        Order order1 = new Order(
                101, "Client A", agentId,
                new java.sql.Timestamp(System.currentTimeMillis()),
                "Pending", "12 Main Street, Colombo"
        );
        Order order2 = new Order(
                102, "Client B", agentId,
                new java.sql.Timestamp(System.currentTimeMillis()),
                "Dispatched", "45 Galle Road, Colombo"
        );

        stubDao.setOrdersForAgent(agentId, Arrays.asList(order1, order2));

        List<Order> result = controller.getOrdersForAgent(agentId);

        assertEquals(2, result.size(), "Should return exactly 2 orders for agent");
        assertTrue(result.contains(order1), "Result should contain order1");
        assertTrue(result.contains(order2), "Result should contain order2");
    }

    /**
     * Test: Verify that getOrdersForAgent() returns an empty (not null)
     * list when no orders are assigned to the given agent.
     */
    @Test
    void testGetOrdersForAgent_returnsEmptyListWhenNoneAssigned() {
        int agentId = 99;
        stubDao.setOrdersForAgent(agentId, Collections.emptyList());

        List<Order> result = controller.getOrdersForAgent(agentId);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be an empty list when no orders are assigned");
    }

    @AfterEach
    void afterEach() {
        stubDao.data.clear();
    }

    @AfterAll
    static void afterAll() {
        stubDao = null;
        controller = null;
    }

    // ---------------------------------------------------------------------------
    // Stub: Replaces the real OrderDeliveryDAO so no DB connection is needed
    // ---------------------------------------------------------------------------
    static class OrderDeliveryDAOStub extends OrderDeliveryDAO {

        final java.util.Map<Integer, List<Order>> data = new java.util.HashMap<>();

        void setOrdersForAgent(int agentId, List<Order> orders) {
            data.put(agentId, orders);
        }

        @Override
        public List<Order> getOrdersByAgentId(int agentId) {
            return data.getOrDefault(agentId, new ArrayList<>());
        }
    }
}
