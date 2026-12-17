package Controller;

import Model.DeliveryAgent;
import Model.DeliveryAgentDAO;

public class DeliveryAgentController {
    private DeliveryAgentDAO DAO = new DeliveryAgentDAO();

    public void addDeliveryAgent(DeliveryAgent a) {
        DAO.addAgent(a);
    }

    public void updateDeliveryAgent(DeliveryAgent a) {
        DAO.updateAgent(a);
    }

    public void deleteDeliveryAgent(DeliveryAgent a) {
        DAO.deleteAgent(a.getAgentID());
    }

    public java.util.List<DeliveryAgent> getAllAgents() {
        return DAO.getAllAgents();
    }
}
