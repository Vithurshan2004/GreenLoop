package Model;

public class ClientNotification {
    private int notificationId;
    private int clientId;
    private int orderId;
    private String message;
    private String sentOn;

    public ClientNotification(int notificationId, int clientId, int orderId, String message, String sentOn) {
        this.notificationId = notificationId;
        this.clientId = clientId;
        this.orderId = orderId;
        this.message = message;
        this.sentOn = sentOn;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSentOn() { return sentOn; }
    public void setSentOn(String sentOn) { this.sentOn = sentOn; }
}
