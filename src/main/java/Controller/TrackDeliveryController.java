package Controller;

import Model.Delivery;
import Model.DeliveryDAO;

public class TrackDeliveryController {
    private DeliveryDAO dao;

    public TrackDeliveryController() {
        dao = new DeliveryDAO();
    }

    public void updateDeliveryProgress(String deliveryID, String orderID, String agentID,
                                       String scheduledDate, String timeSlot, String deliveryStatus) {
        try {
            Delivery delivery = new Delivery();
            delivery.setDeliveryID(Integer.parseInt(deliveryID));
            delivery.setOrderID(Integer.parseInt(orderID));
            delivery.setAgentID(Integer.parseInt(agentID));
            delivery.setScheduledDate(scheduledDate);
            delivery.setTimeSlot(timeSlot);
            delivery.setDeliveryStatus(deliveryStatus);
            dao.updateDelivery(delivery);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input for deliveryID, orderID or agentID: " + e.getMessage());
        }
    }
}
