package Controller;

import Model.AgentOrdersDAO;
import Model.Orders;
import java.util.List;

public class AgentOrdersController {
    private AgentOrdersDAO agentOrdersDAO;

    public AgentOrdersController() {
        this.agentOrdersDAO = new AgentOrdersDAO();
    }

    public List<Orders> getOrdersForAgent(int agentId) {
        return agentOrdersDAO.getOrdersByAgentId(agentId);
    }
}
