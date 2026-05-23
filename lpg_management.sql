-- Active: 1777745872389@@127.0.0.1@3306@lpg_management
-- Active: 1777745872389@@127.0.0.1@3306@lpg_management
-- ============================================================
--  LPG Inventory, Order & Delivery Management System
--  MySQL Schema  |  XAMPP / MySQL 8.x
--  Run this file once to create / reset the database.
--
--  PASSWORDS are stored as SHA-256 hex strings.
--  Java side: use PasswordUtil.hash(plaintext) before comparing.
-- ============================================================

DROP DATABASE IF EXISTS lpg_management;
CREATE DATABASE lpg_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lpg_management;

-- ────────────────────────────────────────────────────────────
-- 1. USERS
-- ────────────────────────────────────────────────────────────
CREATE TABLE USERS (
    UserID    INT            NOT NULL AUTO_INCREMENT,
    Username  VARCHAR(60)    NOT NULL UNIQUE,
    Password  VARCHAR(255)   NOT NULL,
    Role      VARCHAR(30)    NOT NULL DEFAULT 'Admin',
    Fullname  VARCHAR(120)   NOT NULL,
    Email     VARCHAR(120)   NOT NULL DEFAULT '',
    Status    VARCHAR(20)    NOT NULL DEFAULT 'Active',
    PRIMARY KEY (UserID)
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 2. PRODUCTS
-- ────────────────────────────────────────────────────────────
CREATE TABLE PRODUCTS (
    ProductID         INT             NOT NULL AUTO_INCREMENT,
    ProductName       VARCHAR(120)    NOT NULL,
    Category          VARCHAR(60)     NOT NULL DEFAULT '11kg',
    Price             DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    StockQty          INT             NOT NULL DEFAULT 0,
    EmptyQty          INT             NOT NULL DEFAULT 0,
    LowStockThreshold INT             NOT NULL DEFAULT 10,
    PRIMARY KEY (ProductID)
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 3. RIDERS
-- ────────────────────────────────────────────────────────────
CREATE TABLE RIDERS (
    RiderID     INT          NOT NULL AUTO_INCREMENT,
    Name        VARCHAR(120) NOT NULL,
    ContactNo   VARCHAR(30)  NOT NULL DEFAULT '',
    Status      VARCHAR(20)  NOT NULL DEFAULT 'Available',
    PRIMARY KEY (RiderID)
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 4. CUSTOMERS
-- ────────────────────────────────────────────────────────────
CREATE TABLE CUSTOMERS (
    CustomerID  INT          NOT NULL AUTO_INCREMENT,
    Name        VARCHAR(120) NOT NULL,
    Address     VARCHAR(255) NOT NULL DEFAULT '',
    PRIMARY KEY (CustomerID)
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 5. ORDERS
--    ProcessedBy nullable for user deletion
--    DeliveryType: 'Delivery' | 'Self-Pickup'
--    PaymentStatus: 'Unpaid' | 'Paid'
-- ────────────────────────────────────────────────────────────
CREATE TABLE ORDERS (
    OrderID       VARCHAR(20)    NOT NULL,
    CustomerName  VARCHAR(120)   NOT NULL,
    Address       VARCHAR(255)   NOT NULL DEFAULT '',
    ProductID     INT            NOT NULL,
    Size          VARCHAR(20)    NOT NULL DEFAULT '11kg',
    Quantity      INT            NOT NULL DEFAULT 1,
    PricePerUnit  DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    DeliveryFee   DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    TotalAmount   DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    Status        VARCHAR(30)    NOT NULL DEFAULT 'Pending',
    OrderDate     DATE           NOT NULL,
    ProcessedBy   INT                     DEFAULT NULL,
    RiderID       INT                     DEFAULT NULL,
    PaymentMethod VARCHAR(40)    NOT NULL DEFAULT 'Cash',
    DeliveryType  VARCHAR(20)    NOT NULL DEFAULT 'Delivery',
    PaymentStatus VARCHAR(20)    NOT NULL DEFAULT 'Unpaid',
    PRIMARY KEY (OrderID),
    CONSTRAINT fk_ord_product FOREIGN KEY (ProductID)   REFERENCES PRODUCTS (ProductID)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ord_user    FOREIGN KEY (ProcessedBy) REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_ord_rider   FOREIGN KEY (RiderID)     REFERENCES RIDERS (RiderID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 6. TRANSACTIONS
--    UserID nullable — deleting a staff account sets it NULL
-- ────────────────────────────────────────────────────────────
CREATE TABLE TRANSACTIONS (
    TransactionID   INT             NOT NULL AUTO_INCREMENT,
    UserID          INT                      DEFAULT NULL,
    TotalAmount     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    AmountPaid      DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    Change_Amount   DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    TransactionDate DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CustomerName    VARCHAR(120)    NOT NULL DEFAULT '',
    PaymentMethod   VARCHAR(40)     NOT NULL DEFAULT 'Cash',
    OrderRef        VARCHAR(20)     NOT NULL DEFAULT '',
    PRIMARY KEY (TransactionID),
    CONSTRAINT fk_txn_user FOREIGN KEY (UserID) REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 7. TRANSACTION_ITEMS
-- ────────────────────────────────────────────────────────────
CREATE TABLE TRANSACTION_ITEMS (
    ItemID          INT             NOT NULL AUTO_INCREMENT,
    TransactionID   INT             NOT NULL,
    ProductID       INT             NOT NULL,
    Quantity        INT             NOT NULL DEFAULT 1,
    UnitPrice       DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    Subtotal        DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    PRIMARY KEY (ItemID),
    CONSTRAINT fk_ti_txn     FOREIGN KEY (TransactionID) REFERENCES TRANSACTIONS (TransactionID)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ti_product FOREIGN KEY (ProductID)     REFERENCES PRODUCTS (ProductID)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 8. CYLINDER_LOG
--    Status lifecycle:
--      With_Customer   → cylinder released to customer after delivery
--      Return_Pending  → defect/issue request raised, cylinder still at customer
--      Under_Inspection→ rider picked up, waiting for admin inspection
--      Available       → successfully returned empty OR inspected & OK
--      For_Repair      → inspected, needs servicing
--      Discarded       → inspected, permanently unusable
--      In_Delivery     → currently being transported by a rider
-- ────────────────────────────────────────────────────────────
CREATE TABLE CYLINDER_LOG (
    CylinderID    VARCHAR(20)    NOT NULL,
    ProductID     INT            NOT NULL,
    ReleasedTo    VARCHAR(120)   NOT NULL DEFAULT '',
    DateReleased  DATE                    ,
    DateReturned  DATE                    ,
    Status        VARCHAR(25)    NOT NULL DEFAULT 'With_Customer',
    OrderID       VARCHAR(20)             ,
    PRIMARY KEY (CylinderID),
    CONSTRAINT fk_cl_product FOREIGN KEY (ProductID) REFERENCES PRODUCTS (ProductID)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_cl_order   FOREIGN KEY (OrderID)   REFERENCES ORDERS (OrderID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 9. RETURN_REQUESTS  (issue / damage replacement workflow)
--    RequestStatus lifecycle:
--      Pending   → submitted, awaiting admin approval
--      Approved  → admin approved, awaiting rider assignment
--      Assigned  → rider assigned, en-route to pick up cylinder
--      PickedUp  → rider has collected the bad cylinder
--      Delivered → replacement cylinder delivered to customer
--      Completed → inspection done, rider freed
--      Rejected  → admin rejected the request
-- ────────────────────────────────────────────────────────────
CREATE TABLE RETURN_REQUESTS (
    RequestID             INT            NOT NULL AUTO_INCREMENT,
    OrderID               VARCHAR(20)             DEFAULT NULL,
    CustomerName          VARCHAR(120)   NOT NULL,
    OriginalCylinderID    VARCHAR(20)             DEFAULT NULL,
    ReplacementCylinderID VARCHAR(20)             DEFAULT NULL,
    Brand                 VARCHAR(120)   NOT NULL DEFAULT '',
    ReturnReason          VARCHAR(60)    NOT NULL DEFAULT 'Damaged Cylinder',
    OtherReason           VARCHAR(255)   NOT NULL DEFAULT '',
    PickupConfirmed       TINYINT(1)     NOT NULL DEFAULT 0,
    ReplacementDelivered  TINYINT(1)     NOT NULL DEFAULT 0,
    ReplacementIssued     TINYINT(1)     NOT NULL DEFAULT 0,
    RequestStatus         VARCHAR(20)    NOT NULL DEFAULT 'Pending',
    ApprovalStatus        VARCHAR(20)    NOT NULL DEFAULT 'Pending',
    InspectionStatus      VARCHAR(20)    NOT NULL DEFAULT 'Pending',
    AssignedRiderID       INT                     DEFAULT NULL,
    HandledBy             INT                     DEFAULT NULL,
    Notes                 TEXT                    ,
    CreatedAt             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PickupDate            DATE                    ,
    DeliveryDate          DATE                    ,
    CompletedAt           DATETIME                ,
    PRIMARY KEY (RequestID),
    CONSTRAINT fk_rreq_order   FOREIGN KEY (OrderID)         REFERENCES ORDERS (OrderID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_rreq_rider   FOREIGN KEY (AssignedRiderID) REFERENCES RIDERS (RiderID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_rreq_handler FOREIGN KEY (HandledBy)       REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_rreq_origcyl FOREIGN KEY (OriginalCylinderID)
        REFERENCES CYLINDER_LOG (CylinderID) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_rreq_replcyl FOREIGN KEY (ReplacementCylinderID)
        REFERENCES CYLINDER_LOG (CylinderID) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 10. CYLINDER_INSPECTIONS
--     Outcome: 'Available' | 'For_Repair' | 'Discarded'
-- ────────────────────────────────────────────────────────────
CREATE TABLE CYLINDER_INSPECTIONS (
    InspectionID    INT          NOT NULL AUTO_INCREMENT,
    CylinderID      VARCHAR(20)  NOT NULL,
    ReturnRequestID INT                   DEFAULT NULL,
    InspectedBy     INT                   DEFAULT NULL,
    Outcome         VARCHAR(25)  NOT NULL DEFAULT 'Available',
    Notes           TEXT                  ,
    InspectedAt     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (InspectionID),
    CONSTRAINT fk_ci_cyl     FOREIGN KEY (CylinderID)      REFERENCES CYLINDER_LOG (CylinderID)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ci_req     FOREIGN KEY (ReturnRequestID) REFERENCES RETURN_REQUESTS (RequestID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_ci_user    FOREIGN KEY (InspectedBy)     REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 11. RETURNS  (normal empty-cylinder return records — legacy)
-- ────────────────────────────────────────────────────────────
CREATE TABLE RETURNS (
    ReturnID          INT            NOT NULL AUTO_INCREMENT,
    OrderID           VARCHAR(20)             DEFAULT NULL,
    CustomerName      VARCHAR(120)   NOT NULL,
    CylinderID        VARCHAR(20)             DEFAULT NULL,
    Brand             VARCHAR(120)   NOT NULL DEFAULT '',
    ReturnReason      VARCHAR(60)    NOT NULL DEFAULT 'Empty',
    ConditionStatus   VARCHAR(30)    NOT NULL DEFAULT 'Empty',
    ReturnDate        DATE           NOT NULL,
    ReplacementIssued TINYINT(1)     NOT NULL DEFAULT 0,
    HandledBy         INT                     DEFAULT NULL,
    Notes             TEXT                    ,
    PRIMARY KEY (ReturnID),
    CONSTRAINT fk_ret_order  FOREIGN KEY (OrderID)    REFERENCES ORDERS (OrderID)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_ret_user   FOREIGN KEY (HandledBy)  REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 12. AUDIT_LOG
-- ────────────────────────────────────────────────────────────
CREATE TABLE AUDIT_LOG (
    LogID     INT          NOT NULL AUTO_INCREMENT,
    UserID    INT                   DEFAULT NULL,
    Action    VARCHAR(120) NOT NULL,
    Module    VARCHAR(120) NOT NULL DEFAULT '',
    Timestamp DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (LogID),
    CONSTRAINT fk_al_user FOREIGN KEY (UserID) REFERENCES USERS (UserID)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- 13. SETTINGS
-- ────────────────────────────────────────────────────────────
CREATE TABLE SETTINGS (
    SettingKey   VARCHAR(60)    NOT NULL,
    SettingValue VARCHAR(255)   NOT NULL DEFAULT '',
    PRIMARY KEY (SettingKey)
) ENGINE=InnoDB;

-- ────────────────────────────────────────────────────────────
-- SEED DATA
-- ────────────────────────────────────────────────────────────
INSERT INTO USERS (Username, Password, Role, Fullname, Email, Status) VALUES
('superadmin', SHA2('superadmin123', 256), 'Super Admin', 'Super Admin',       'super@gmail.com', 'Active'),
('admin',       SHA2('admin123',      256), 'Admin',       'Janet Dela Cruz',   'janet@gmail.com', 'Active'),
('jdelacruz',   SHA2('admin123',      256), 'Admin',       'Jiyisha Dela Cruz', 'jiyi@gmail.com',  'Active');

INSERT INTO PRODUCTS (ProductName, Category, Price, StockQty, EmptyQty, LowStockThreshold) VALUES
('Shine Gaz',  '11kg', 1550.00, 10, 5, 10),
('Regasco',    '11kg', 1500.00, 10, 5, 10),
('Equi Gaz',   '11kg', 1520.00, 10, 5, 10),
('Town Gaz',   '11kg', 1510.00, 10, 5, 10),
('Luzon Gas',  '11kg', 1530.00, 10, 5, 10),
('Superkalan', '11kg',  440.00, 10, 5, 10);

INSERT INTO RIDERS (Name, ContactNo, Status) VALUES
('Glen Cruz',        '+63 912 100 0001', 'Available'),
('Lukes Lapay',      '+63 912 100 0002', 'Available'),
('Michael Martinez', '+63 912 100 0003', 'Available');

INSERT INTO SETTINGS (SettingKey, SettingValue) VALUES
('business_name',    'LPG Express'),
('business_address', 'Valenzuela City, Metro Manila'),
('contact_no',       '+63 912 345 6789'),
('delivery_fee',     '50.00'),
('low_stock_alert',  '10');