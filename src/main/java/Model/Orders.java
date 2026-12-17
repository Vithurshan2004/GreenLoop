package Model;

import java.sql.Timestamp;

public class Orders {
    private int orderID;
    private int clientID;
    private String orderStatus;
    private double totalAmount;
    private Timestamp createdOn;
    private String orderNotes;

    // Full constructor (used when reading from DB)
    public Orders(int orderID, int clientID, String orderStatus,
                  Timestamp createdOn, String orderNotes) {
        this.orderID = orderID;
        this.clientID = clientID;
        this.orderStatus = orderStatus;
        this.createdOn = createdOn;
        this.orderNotes = orderNotes;
    }

    // Constructor for creating a new order (no ID yet)
    public Orders(int clientID, String orderStatus, String orderNotes) {
        this.clientID = clientID;
        this.orderStatus = orderStatus;
        this.orderNotes = orderNotes;
    }

    // Constructor for creating a new order with a known total
    public Orders(int clientID, String orderStatus, String orderNotes, double totalAmount) {
        this.clientID = clientID;
        this.orderStatus = orderStatus;
        this.orderNotes = orderNotes;
        this.totalAmount = totalAmount;
    }

    // Constructor for updates (ID known, createdOn not needed)
    public Orders(int orderID, int clientID, String orderStatus,
                  Timestamp createdOn, String orderNotes, double totalAmount) {
        this.orderID = orderID;
        this.clientID = clientID;
        this.orderStatus = orderStatus;
        this.createdOn = createdOn;
        this.orderNotes = orderNotes;
        this.totalAmount = totalAmount;
    }

    public int getOrderID() { return orderID; }
    public void setOrderID(int orderID) { this.orderID = orderID; }

    public int getClientID() { return clientID; }
    public void setClientID(int clientID) { this.clientID = clientID; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Timestamp getCreatedOn() { return createdOn; }
    public void setCreatedOn(Timestamp createdOn) { this.createdOn = createdOn; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }

    @Override
    public String toString() {
        return "Orders{" +
                "orderID=" + orderID +
                ", clientID=" + clientID +
                ", orderStatus='" + orderStatus + '\'' +
                ", totalAmount=" + totalAmount +
                ", orderNotes='" + orderNotes + '\'' +
                '}';
    }
}
