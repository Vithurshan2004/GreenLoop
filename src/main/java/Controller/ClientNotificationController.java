package Controller;

import Model.ClientNotificationDAO;
import View.clientView;

public class ClientNotificationController {
    private clientView view;
    private ClientNotificationDAO dao;

    public ClientNotificationController(clientView view, int clientId) {
        this.view = view;
        this.dao = new ClientNotificationDAO();
        // Load notifications into the client view
        view.loadClientNotifications(clientId);
    }
}
