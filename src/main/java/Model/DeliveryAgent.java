package Model;

public class DeliveryAgent {
    private int agentID;
    private String agentName;
    private String agentContact;
    private String vehicleType;
    private String vehicleNumber;
    private String deliveryHistory;
    private String availability;
    private String createdOn;
    private String lastUpdated;

    public DeliveryAgent(int agentID, String agentName, String agentContact,
                         String vehicleType, String vehicleNumber,
                         String deliveryHistory, String availability) {
        this.agentID = agentID;
        this.agentName = agentName;
        this.agentContact = agentContact;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.deliveryHistory = deliveryHistory;
        this.availability = availability;
    }

    public DeliveryAgent() {
    }

    public int getAgentID() { return agentID; }
    public void setAgentID(int agentID) { this.agentID = agentID; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getAgentContact() { return agentContact; }
    public void setAgentContact(String agentContact) { this.agentContact = agentContact; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getDeliveryHistory() { return deliveryHistory; }
    public void setDeliveryHistory(String deliveryHistory) { this.deliveryHistory = deliveryHistory; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public void setCreatedOn(String createdOn) { this.createdOn = createdOn; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return "DeliveryAgent{" +
                "agentID=" + agentID +
                ", agentName='" + agentName + '\'' +
                ", agentContact='" + agentContact + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", deliveryHistory='" + deliveryHistory + '\'' +
                ", availability='" + availability + '\'' +
                '}';
    }
}
