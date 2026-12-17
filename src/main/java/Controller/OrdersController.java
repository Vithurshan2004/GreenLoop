package Controller;

import Model.Orders;
import Model.OrdersDAO;
import java.util.List;

public class OrdersController {
    private OrdersDAO ordersDAO;

    public OrdersController() {
        this.ordersDAO = new OrdersDAO();
    }

    public void addOrder(int clientID, String status, String orderNotes) {
        Orders order = new Orders(clientID, status, orderNotes);
        ordersDAO.addOrder(order);
    }

    public void addOrder(int clientID, String status, String orderNotes, double totalAmount) {
        Orders order = new Orders(clientID, status, orderNotes, totalAmount);
        ordersDAO.addOrder(order);
    }

    public void updateOrder(int orderID, int clientID, String status, String orderNotes) {
        Orders order = new Orders(orderID, clientID, status, null, orderNotes);
        ordersDAO.updateOrder(order);
    }

    public void deleteOrder(int orderID) {
        ordersDAO.deleteOrder(orderID);
    }

    public List<Orders> getAllOrders() {
        return ordersDAO.getAllOrders();
    }

    public void updateOrderStatusAndTotal(int orderID, String status, double totalAmount) {
        Orders order = null;
        for (Orders o : getAllOrders()) {
            if (o.getOrderID() == orderID) {
                order = o;
                break;
            }
        }
        if (order != null) {
            order.setOrderStatus(status);
            order.setTotalAmount(totalAmount);
            ordersDAO.updateOrder(order);
        }
    }
}
