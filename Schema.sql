-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Jun 19, 2025 at 01:56 PM
-- Server version: 9.1.0
-- PHP Version: 8.3.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `greenloop`
--

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
  `email`    varchar(100) NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `role`     varchar(20)  NOT NULL DEFAULT 'client',
  `userid`   int          NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`email`),
  UNIQUE KEY `userid` (`userid`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`email`, `username`, `password`, `role`, `userid`) VALUES
('admin@greenloop.com',  'Admin',     'admin',  'admin',  1),
('agent@greenloop.com',  'Agent',     'agent',  'agent',  3),
('agent2@greenloop.com', 'Agent Two', 'agent',  'agent',  4),
('client@greenloop.com', 'Client',    'client', 'client', 2);

-- --------------------------------------------------------

--
-- Table structure for table `products`
-- Task 1: Manage Product Catalogue
--

DROP TABLE IF EXISTS `products`;
CREATE TABLE IF NOT EXISTS `products` (
  `productID`   int            NOT NULL AUTO_INCREMENT,
  `productName` varchar(100)   NOT NULL,
  `category`    varchar(50)    NOT NULL COMMENT 'e.g. Biodegradable Wrap, Recycled Box, Compostable Bag',
  `unitPrice`   decimal(10,2)  NOT NULL,
  `ecoRating`   tinyint        NOT NULL DEFAULT '3' COMMENT 'Rating 1-5; 5 = most eco-friendly',
  `description` text,
  `createdOn`   timestamp      NULL DEFAULT CURRENT_TIMESTAMP,
  `lastUpdated` timestamp      NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`productID`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`productID`, `productName`, `category`, `unitPrice`, `ecoRating`, `description`) VALUES
(1, 'BioClear Wrap 30m',      'Biodegradable Wrap',  3.50, 5, 'Fully compostable cling wrap, 30-metre roll'),
(2, 'EcoBox Medium',          'Recycled Box',        1.20, 4, 'Medium recycled cardboard box, 30x20x15 cm'),
(3, 'GreenBag Mailer S',      'Compostable Bag',     0.45, 5, 'Small compostable courier mailer bag'),
(4, 'RecycleBox Large',       'Recycled Box',        2.00, 4, 'Large recycled cardboard box, 50x40x30 cm'),
(5, 'PlantWrap Sheet 50pk',   'Biodegradable Wrap',  4.80, 5, 'Pack of 50 plant-starch wrapping sheets');

-- --------------------------------------------------------

--
-- Table structure for table `clients`
-- Task 2: Manage Clients
--

DROP TABLE IF EXISTS `clients`;
CREATE TABLE IF NOT EXISTS `clients` (
  `clientID`      int          NOT NULL,
  `businessName`  varchar(100) NOT NULL,
  `contactPerson` varchar(100) NOT NULL,
  `contactPhone`  varchar(15)  NOT NULL,
  `address`       varchar(200) NOT NULL,
  `createdOn`     timestamp    NULL DEFAULT CURRENT_TIMESTAMP,
  `lastUpdated`   timestamp    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`clientID`),
  CONSTRAINT `Clients_ibfk_1` FOREIGN KEY (`clientID`) REFERENCES `users` (`userid`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `clients`
--

INSERT INTO `clients` (`clientID`, `businessName`, `contactPerson`, `contactPhone`, `address`) VALUES
(2, 'GreenMart Superstore', 'Matheesha Pathirana', '0711234567', '45, Main Street, Colombo 03');

-- --------------------------------------------------------

--
-- Table structure for table `inventory`
-- Task 3: Manage Stock / Inventory
--

DROP TABLE IF EXISTS `inventory`;
CREATE TABLE IF NOT EXISTS `inventory` (
  `inventoryID`   int       NOT NULL AUTO_INCREMENT,
  `productID`     int       NOT NULL,
  `quantityOnHand` int      NOT NULL DEFAULT '0',
  `reorderLevel`  int       NOT NULL DEFAULT '50' COMMENT 'Alert fires when quantityOnHand falls below this',
  `lastStockedOn` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`inventoryID`),
  UNIQUE KEY `uq_inventory_product` (`productID`),
  CONSTRAINT `Inventory_ibfk_1` FOREIGN KEY (`productID`) REFERENCES `products` (`productID`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `inventory`
--

INSERT INTO `inventory` (`inventoryID`, `productID`, `quantityOnHand`, `reorderLevel`) VALUES
(1, 1, 200, 50),
(2, 2, 35,  50),
(3, 3, 500, 100),
(4, 4, 20,  30),
(5, 5, 80,  40);

-- --------------------------------------------------------

--
-- Table structure for table `deliveryagents`
-- Task 4: Manage Delivery Agents
--

DROP TABLE IF EXISTS `deliveryagents`;
CREATE TABLE IF NOT EXISTS `deliveryagents` (
  `agentID`        int          NOT NULL,
  `agentName`      varchar(100) NOT NULL,
  `agentContact`   varchar(15)  NOT NULL,
  `vehicleType`    varchar(50)  NOT NULL COMMENT 'e.g. Motorcycle, Van, Truck',
  `vehicleNumber`  varchar(20)  NOT NULL,
  `availability`   varchar(20)  NOT NULL DEFAULT 'Available',
  `deliveryHistory` text,
  `createdOn`      timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `lastUpdated`    timestamp    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`agentID`),
  CONSTRAINT `DeliveryAgents_ibfk_1` FOREIGN KEY (`agentID`) REFERENCES `users` (`userid`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `deliveryagents`
--

INSERT INTO `deliveryagents` (`agentID`, `agentName`, `agentContact`, `vehicleType`, `vehicleNumber`, `availability`, `deliveryHistory`) VALUES
(3, 'Sunjai Kumar',   '0779841651', 'Van',        'CAB-1234', 'Available', 'N/A'),
(4, 'Erahan Tharma',  '0762345678', 'Motorcycle', 'MBP-5678', 'Available', 'N/A');

-- --------------------------------------------------------

--
-- Table structure for table `orders`
-- Task 5: Process Client Orders
--

DROP TABLE IF EXISTS `orders`;
CREATE TABLE IF NOT EXISTS `orders` (
  `orderID`     int           NOT NULL AUTO_INCREMENT,
  `clientID`    int           NOT NULL,
  `orderStatus` varchar(50)   NOT NULL DEFAULT 'Pending' COMMENT 'Pending, Processing, Dispatched, Delivered, Cancelled',
  `totalAmount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `orderNotes`  text,
  `createdOn`   timestamp     NULL DEFAULT CURRENT_TIMESTAMP,
  `lastUpdated` timestamp     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`orderID`),
  KEY `fk_orders_clientID` (`clientID`),
  CONSTRAINT `Orders_ibfk_1` FOREIGN KEY (`clientID`) REFERENCES `clients` (`clientID`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `orders`
--

INSERT INTO `orders` (`orderID`, `clientID`, `orderStatus`, `totalAmount`, `orderNotes`) VALUES
(1, 2, 'Delivered',  45.00, 'Urgent — restock before weekend sale'),
(2, 2, 'Dispatched', 24.00, NULL),
(3, 2, 'Pending',    12.00, 'Standard order'),
(4, 2, 'Processing',  9.60, NULL),
(5, 2, 'Cancelled',   0.00, 'Client requested cancellation');

-- --------------------------------------------------------

--
-- Table structure for table `orderitems`
-- Task 5: Products assigned to each order
--

DROP TABLE IF EXISTS `orderitems`;
CREATE TABLE IF NOT EXISTS `orderitems` (
  `orderItemID` int           NOT NULL AUTO_INCREMENT,
  `orderID`     int           NOT NULL,
  `productID`   int           NOT NULL,
  `quantity`    int           NOT NULL,
  `unitPrice`   decimal(10,2) NOT NULL COMMENT 'Price at time of order',
  `lineTotal`   decimal(10,2) GENERATED ALWAYS AS (`quantity` * `unitPrice`) STORED,
  PRIMARY KEY (`orderItemID`),
  KEY `fk_orderitems_orderID`   (`orderID`),
  KEY `fk_orderitems_productID` (`productID`),
  CONSTRAINT `OrderItems_ibfk_1` FOREIGN KEY (`orderID`)   REFERENCES `orders`   (`orderID`)   ON DELETE CASCADE,
  CONSTRAINT `OrderItems_ibfk_2` FOREIGN KEY (`productID`) REFERENCES `products` (`productID`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `orderitems`
--

INSERT INTO `orderitems` (`orderItemID`, `orderID`, `productID`, `quantity`, `unitPrice`) VALUES
(1, 1, 1, 4,  3.50),
(2, 1, 2, 25, 1.20),
(3, 2, 3, 20, 0.45),
(4, 2, 2, 15, 1.20),
(5, 3, 3, 10, 0.45),
(6, 3, 5, 2,  4.80),
(7, 4, 3, 12, 0.45),
(8, 4, 2, 5,  1.20);

-- --------------------------------------------------------

--
-- Table structure for table `deliveries`
-- Task 6: Assign Delivery Agents to Orders
--

DROP TABLE IF EXISTS `deliveries`;
CREATE TABLE IF NOT EXISTS `deliveries` (
  `deliveryID`     int          NOT NULL AUTO_INCREMENT,
  `orderID`        int          NOT NULL,
  `agentID`        int          NOT NULL,
  `scheduledDate`  date         NOT NULL,
  `timeSlot`       varchar(50)  NOT NULL,
  `deliveryStatus` varchar(50)  NOT NULL DEFAULT 'Scheduled' COMMENT 'Scheduled, In Transit, Delivered, Failed',
  `deliveredOn`    datetime     DEFAULT NULL,
  `createdOn`      timestamp    NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`deliveryID`),
  KEY `fk_deliveries_orderID` (`orderID`),
  KEY `fk_deliveries_agentID` (`agentID`),
  CONSTRAINT `Deliveries_ibfk_1` FOREIGN KEY (`orderID`) REFERENCES `orders`         (`orderID`) ON DELETE CASCADE,
  CONSTRAINT `Deliveries_ibfk_2` FOREIGN KEY (`agentID`) REFERENCES `deliveryagents` (`agentID`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `deliveries`
--

INSERT INTO `deliveries` (`deliveryID`, `orderID`, `agentID`, `scheduledDate`, `timeSlot`, `deliveryStatus`, `deliveredOn`) VALUES
(1, 1, 3, '2025-06-18', '8AM - 12PM',  'Delivered',  '2025-06-18 11:45:00'),
(2, 2, 3, '2025-06-19', '12PM - 4PM',  'In Transit', NULL),
(3, 3, 4, '2025-06-20', '8AM - 12PM',  'Scheduled',  NULL),
(4, 4, 4, '2025-06-21', '8AM - 12PM',  'Scheduled',  NULL);

-- --------------------------------------------------------

--
-- Table structure for table `reports`
-- Task 7: Monthly Sales & Inventory Reports
--

DROP TABLE IF EXISTS `reports`;
CREATE TABLE IF NOT EXISTS `reports` (
  `reportID`    int          NOT NULL AUTO_INCREMENT,
  `reportType`  varchar(50)  NOT NULL COMMENT 'e.g. Monthly Sales, Inventory, Low-Stock Alert',
  `reportMonth` varchar(20)  DEFAULT NULL COMMENT 'e.g. June 2025',
  `content`     text         NOT NULL,
  `generatedOn` timestamp    NULL DEFAULT CURRENT_TIMESTAMP,
  `generatedBy` int          DEFAULT NULL COMMENT 'userid of admin who generated the report',
  PRIMARY KEY (`reportID`),
  KEY `fk_reports_generatedBy` (`generatedBy`),
  CONSTRAINT `Reports_ibfk_1` FOREIGN KEY (`generatedBy`) REFERENCES `users` (`userid`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `clientnotifications`
-- Task 8: Email Notifications to Clients
--

DROP TABLE IF EXISTS `clientnotifications`;
CREATE TABLE IF NOT EXISTS `clientnotifications` (
  `notificationID` int       NOT NULL AUTO_INCREMENT,
  `clientID`       int       NOT NULL,
  `orderID`        int       DEFAULT NULL,
  `message`        text      NOT NULL,
  `sentOn`         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notificationID`),
  KEY `fk_clientnotif_clientID` (`clientID`),
  KEY `fk_clientnotif_orderID`  (`orderID`),
  CONSTRAINT `ClientNotif_ibfk_1` FOREIGN KEY (`clientID`) REFERENCES `clients` (`clientID`) ON DELETE CASCADE,
  CONSTRAINT `ClientNotif_ibfk_2` FOREIGN KEY (`orderID`)  REFERENCES `orders`  (`orderID`)  ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `clientnotifications`
--

INSERT INTO `clientnotifications` (`notificationID`, `clientID`, `orderID`, `message`, `sentOn`) VALUES
(1, 2, 1, 'Your order #1 has been dispatched. Expected delivery: 2025-06-18 (8AM - 12PM).', '2025-06-17 09:00:00'),
(2, 2, 1, 'Your order #1 has been delivered. Thank you for choosing GreenLoop!',            '2025-06-18 11:45:00'),
(3, 2, 2, 'Your order #2 has been dispatched. Expected delivery: 2025-06-19 (12PM - 4PM).', '2025-06-19 08:00:00'),
(4, 2, 5, 'Your order #5 has been cancelled as requested.',                                  '2025-06-19 09:00:00');

-- --------------------------------------------------------

--
-- Table structure for table `agentnotifications`
-- Task 9: Email Notifications to Delivery Agents
--

DROP TABLE IF EXISTS `agentnotifications`;
CREATE TABLE IF NOT EXISTS `agentnotifications` (
  `notificationID` int       NOT NULL AUTO_INCREMENT,
  `agentID`        int       NOT NULL,
  `deliveryID`     int       DEFAULT NULL,
  `message`        text      NOT NULL,
  `sentOn`         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notificationID`),
  KEY `fk_agentnotif_agentID`    (`agentID`),
  KEY `fk_agentnotif_deliveryID` (`deliveryID`),
  CONSTRAINT `AgentNotif_ibfk_1` FOREIGN KEY (`agentID`)    REFERENCES `deliveryagents` (`agentID`)    ON DELETE CASCADE,
  CONSTRAINT `AgentNotif_ibfk_2` FOREIGN KEY (`deliveryID`) REFERENCES `deliveries`     (`deliveryID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `agentnotifications`
--

INSERT INTO `agentnotifications` (`notificationID`, `agentID`, `deliveryID`, `message`, `sentOn`) VALUES
(1, 3, 1, 'New delivery assigned: Order #1 for GreenMart Superstore on 2025-06-18 (8AM - 12PM).', '2025-06-17 09:00:00'),
(2, 3, 2, 'New delivery assigned: Order #2 for GreenMart Superstore on 2025-06-19 (12PM - 4PM).', '2025-06-18 16:00:00'),
(3, 4, 3, 'New delivery assigned: Order #3 for GreenMart Superstore on 2025-06-20 (8AM - 12PM).', '2025-06-19 09:00:00'),
(4, 4, 4, 'New delivery assigned: Order #4 for GreenMart Superstore on 2025-06-21 (8AM - 12PM).', '2025-06-19 09:05:00');

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
