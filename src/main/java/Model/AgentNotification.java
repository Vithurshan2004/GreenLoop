package Model;

import java.sql.Timestamp;

public class AgentNotification {
    private int notificationID;
    private int agentID;
    private int deliveryID;
    private String message;
    private Timestamp sentOn;

    public AgentNotification(int notificationID, int agentID, int deliveryID, String message, Timestamp sentOn) {
        this.notificationID = notificationID;
        this.agentID = agentID;
        this.deliveryID = deliveryID;
        this.message = message;
        this.sentOn = sentOn;
    }

    public int getNotificationID() { return notificationID; }
    public int getAgentID() { return agentID; }
    public int getDeliveryID() { return deliveryID; }
    public String getMessage() { return message; }
    public Timestamp getSentOn() { return sentOn; }
}
