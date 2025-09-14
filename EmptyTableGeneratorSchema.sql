CREATE DATABASE TourManagement;
GO

USE TourManagement;
GO

-- Users/Employees Table
CREATE TABLE Users (
                       UserID INT IDENTITY(1,1) PRIMARY KEY,
                       Username VARCHAR(50) UNIQUE NOT NULL,
                       PasswordHash VARCHAR(255) NOT NULL,
                       Role VARCHAR(20) NOT NULL CHECK (Role IN ('ADMIN', 'TOUR_MANAGER', 'FINANCE', 'SUPPORT', 'MARKETING', 'END_USER')),
                       Email VARCHAR(100) UNIQUE NOT NULL,
                       CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- TourPackages Table
CREATE TABLE TourPackages (
                              TourID INT IDENTITY(1,1) PRIMARY KEY,
                              Name VARCHAR(100) NOT NULL,
                              Description TEXT,
                              Location VARCHAR(100),
                              Price DECIMAL(10,2) NOT NULL,
                              Duration INT NOT NULL, -- in days
                              ThumbnailUrl VARCHAR(255),
                              CoverUrl VARCHAR(255),
                              CarouselUrls VARCHAR(MAX), -- JSON array of URLs, e.g., '["url1","url2"]'
    ViewCount INT DEFAULT 0,
    CreatedBy INT FOREIGN KEY REFERENCES Users(UserID),
    CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- Bookings Table
CREATE TABLE Bookings (
                          BookingID INT IDENTITY(1,1) PRIMARY KEY,
                          UserID INT FOREIGN KEY REFERENCES Users(UserID),
                          TourID INT FOREIGN KEY REFERENCES TourPackages(TourID),
                          Status VARCHAR(20) DEFAULT 'PENDING' CHECK (Status IN ('PENDING', 'APPROVED', 'CANCELED')),
                          PaymentSlipUrl VARCHAR(255),
                          PaymentRequestID VARCHAR(50) UNIQUE NOT NULL, -- Generated UUID
                          CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- Payments Table
CREATE TABLE Payments (
                          PaymentID INT IDENTITY(1,1) PRIMARY KEY,
                          BookingID INT FOREIGN KEY REFERENCES Bookings(BookingID),
                          Status VARCHAR(20) DEFAULT 'PENDING' CHECK (Status IN ('PENDING', 'APPROVED', 'REJECTED')),
                          ReceiptUrl VARCHAR(255), -- Path to generated PDF
                          VerifiedBy INT FOREIGN KEY REFERENCES Users(UserID),
                          VerifiedAt DATETIME
);
GO

-- SupportTickets Table
CREATE TABLE SupportTickets (
                                TicketID INT IDENTITY(1,1) PRIMARY KEY,
                                UserID INT FOREIGN KEY REFERENCES Users(UserID),
                                AgentID INT FOREIGN KEY REFERENCES Users(UserID),
                                Title VARCHAR(100) NOT NULL,
                                Status VARCHAR(20) DEFAULT 'OPEN' CHECK (Status IN ('OPEN', 'IN_PROGRESS', 'CLOSED')),
                                IsCustomRequest BIT DEFAULT 0, -- Flag for custom tour requests
                                CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- TicketMessages Table (for chat threads)
CREATE TABLE TicketMessages (
                                MessageID INT IDENTITY(1,1) PRIMARY KEY,
                                TicketID INT FOREIGN KEY REFERENCES SupportTickets(TicketID),
                                SenderID INT FOREIGN KEY REFERENCES Users(UserID),
                                Message TEXT NOT NULL,
                                SentAt DATETIME DEFAULT GETDATE()
);
GO

-- Reviews Table
CREATE TABLE Reviews (
                         ReviewID INT IDENTITY(1,1) PRIMARY KEY,
                         BookingID INT FOREIGN KEY REFERENCES Bookings(BookingID),
                         Rating INT CHECK (Rating BETWEEN 1 AND 5),
                         Comment TEXT,
                         IsEdited BIT DEFAULT 0,
                         CreatedAt DATETIME DEFAULT GETDATE(),
                         UpdatedAt DATETIME
);
GO

-- Discounts Table
CREATE TABLE Discounts (
                           DiscountID INT IDENTITY(1,1) PRIMARY KEY,
                           TourID INT FOREIGN KEY REFERENCES TourPackages(TourID),
                           Percentage DECIMAL(5,2) NOT NULL CHECK (Percentage BETWEEN 0 AND 100),
                           StartDate DATE NOT NULL,
                           EndDate DATE NOT NULL,
                           CreatedBy INT FOREIGN KEY REFERENCES Users(UserID),
                           CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- Optional: Logs Table (if wanting DB logs; else file-based)
CREATE TABLE SystemLogs (
                            LogID INT IDENTITY(1,1) PRIMARY KEY,
                            Component VARCHAR(50) NOT NULL, -- e.g., 'ADMIN', 'SUPPORT'
                            LogMessage TEXT NOT NULL,
                            LogLevel VARCHAR(10), -- INFO, ERROR
                            Timestamp DATETIME DEFAULT GETDATE()
);
GO