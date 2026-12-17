package Model;

public class Delivery {
    private int deliveryID;
    private int orderID;
    private int agentID;
    private String scheduledDate;
    private String timeSlot;
    private String deliveryStatus;
    private String deliveredOn;

    public Delivery() {}

    public Delivery(int deliveryID, int orderID, int agentID,
                    String scheduledDate, String timeSlot,
                    String deliveryStatus, String deliveredOn) {
        this.deliveryID = deliveryID;
        this.orderID = orderID;
        this.agentID = agentID;
        this.scheduledDate = scheduledDate;
        this.timeSlot = timeSlot;
        this.deliveryStatus = deliveryStatus;
        this.deliveredOn = deliveredOn;
    }

    public int getDeliveryID() { return deliveryID; }
    public void setDeliveryID(int deliveryID) { this.deliveryID = deliveryID; }

    public int getOrderID() { return orderID; }
    public void setOrderID(int orderID) { this.orderID = orderID; }

    public int getAgentID() { return agentID; }
    public void setAgentID(int agentID) { this.agentID = agentID; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }

    public String getDeliveredOn() { return deliveredOn; }
    public void setDeliveredOn(String deliveredOn) { this.deliveredOn = deliveredOn; }

    @Override
    public String toString() {
        return "Delivery{" +
                "deliveryID=" + deliveryID +
                ", orderID=" + orderID +
                ", agentID=" + agentID +
                ", scheduledDate='" + scheduledDate + '\'' +
                ", timeSlot='" + timeSlot + '\'' +
                ", deliveryStatus='" + deliveryStatus + '\'' +
                '}';
    }
}
