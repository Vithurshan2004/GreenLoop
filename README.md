# GreenLoop - Eco-Friendly Packaging Management System

A Java Swing application developed by **Tecsoz** to automate **GreenLoop** packaging supply operations, including product catalogue management, client management, inventory tracking, delivery agent management, order processing, and generating sales & inventory reports.

## Table of Contents
- [Project Overview](#project-overview)
- [Features](#features)
- [Technologies Used](#technologies-used)
- [Installation](#installation)
- [Usage](#usage)
- [Authors](#authors)
- [Acknowledgements](#acknowledgements)
- [License](#license)

## Project Overview
**GreenLoop** is an eco-friendly packaging supply company that sources, stocks, and distributes sustainable packaging materials (biodegradable wraps, recycled boxes, compostable bags) to retail businesses across the island. This application replaces their existing ad-hoc methods (handwritten order logs, WhatsApp messages, and shared Google Sheets) with a centralised desktop system, improving efficiency and reducing operational errors.

## Features
- **Manage Product Catalogue**: Add, update, and remove sustainable packaging products with pricing and eco-rating.
- **Manage Clients**: Add, update, and remove retail client records and their contact details.
- **Manage Stock / Inventory**: Track quantity on hand, reorder levels, and stock-in from suppliers.
- **Manage Delivery Agents**: Add, update, and remove delivery personnel with their vehicle details.
- **Process Client Orders**: Create orders, assign products, and calculate order totals.
- **Assign Delivery Agents to Orders**: Schedule deliveries and track delivery status per order.
- **Generate Reports**: Produce monthly sales and inventory reports including low-stock alerts and revenue summaries.
- **Client Notifications**: Send automatic email notifications to clients when their order has been dispatched.
- **Agent Notifications**: Send automatic email notifications to delivery agents when a new delivery is assigned to them.

## Technologies Used
- **Java**: Core programming language.
- **Java Swing**: GUI framework for the application interface.
- **MySQL**: Relational database for persistent data storage.
- **JavaMail API**: For sending email notifications to clients and delivery agents.

## Installation

1. Clone the repository:
    ```bash
    git clone https://github.com/matheeshapathirana/greenloop.git
    ```
2. Navigate to the project folder:
    ```bash
    cd greenloop
    ```
3. Open the project in your preferred IDE (e.g., IntelliJ IDEA, VS Code).
4. Import the `Schema.sql` file into your MySQL server to set up the `greenloop` database.
5. Run the `LoginView.java` class to start the application.

## Usage
1. After starting the application, log in using your credentials (admin, client, or agent role).
2. Use the **Product Catalogue** panel to add, update, or remove packaging products.
3. Use the **Clients** panel to manage retail client records.
4. Use the **Inventory** panel to track stock levels, set reorder thresholds, and record stock-ins.
5. Use the **Orders** panel to create client orders, assign products, and view order totals.
6. Assign delivery agents to orders from the **Deliveries** panel and monitor delivery status.
7. View and generate monthly reports through the **Reports** section.
8. Email notifications are automatically sent to clients on dispatch and to agents on new delivery assignment.

## Authors
The following individuals contributed to the development of **GreenLoop**:
- **Shopiga Pavanantharasa** (SA25610558)
- **Yogarajah Birunthaban** (SA25610334)
- **Jegatheeswaran Vithurshan** (SA25610564)
- **Ananthanadesan Saravanakaran** (SA25610496)
- **Gnanasekaran Matheesan** (SA25610333)
- **Shomika Roshan** (SA25610560)

## Acknowledgements
We would like to thank the following for their support and contributions:
- **Our instructors and peers** for their valuable feedback and guidance.
- **Open source communities** whose libraries and resources made this project possible.
- **Our team members** at Tecsoz Devs for their collaborative effort in developing and improving the system.

## License
All Rights Reserved

Made with ❤️ SLIIT Y1 S2 Tecsoz
