package Controller;

import Model.Delivery;
import Model.ScheduleDeliveriesDAO;
import java.util.List;

public class ScheduleDeliveriesController {
    private ScheduleDeliveriesDAO scheduleDeliveriesDAO;

    public ScheduleDeliveriesController() {
        this.scheduleDeliveriesDAO = new ScheduleDeliveriesDAO();
    }

    public List<Delivery> getDeliveriesForClient(int clientId) {
        return scheduleDeliveriesDAO.getDeliveriesByClientId(clientId);
    }
}
