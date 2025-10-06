package JAVAASSIGN;

import java.util.*;

// ====================== CLASS: Room ======================
class Room {
    private int roomNumber;
    private String roomType;
    private boolean available;
    private double pricePerNight;

    public Room(int roomNumber, String roomType, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.available = true;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public boolean isAvailable() { return available; }
    public double getPricePerNight() { return pricePerNight; }

    public void setAvailable(boolean available) { this.available = available; }

    public void displayRoomInfo() {
        System.out.println("Room " + roomNumber + " | Type: " + roomType +
                " | Price: ₹" + pricePerNight + " | Available: " + (available ? "Yes" : "No"));
    }
}

// ====================== CLASS: Customer ======================
class Customer {
    protected int customerId;
    protected String name;
    protected String contactNumber;

    public Customer(int customerId, String name, String contactNumber) {
        this.customerId = customerId;
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }

    public double applyDiscount(double amount) {
        return amount; // Normal customers get no discount
    }

    public void displayInfo() {
        System.out.println("Customer ID: " + customerId + " | Name: " + name + " | Contact: " + contactNumber);
    }
}

// ====================== CLASS: PremiumCustomer ======================
class PremiumCustomer extends Customer {
    private double discountRate;
    private int loyaltyPoints;

    public PremiumCustomer(int customerId, String name, String contactNumber, double discountRate) {
        super(customerId, name, contactNumber);
        this.discountRate = discountRate;
        this.loyaltyPoints = 0;
    }

    @Override
    public double applyDiscount(double amount) {
        double discounted = amount - (amount * discountRate);
        loyaltyPoints += 10;
        return discounted;
    }

    @Override
    public void displayInfo() {
        System.out.println("Premium Customer ID: " + customerId + " | Name: " + name +
                " | Contact: " + contactNumber + " | Discount: " + (discountRate * 100) + "% | Points: " + loyaltyPoints);
    }
}

// ====================== CLASS: Booking ======================
class Booking {
    private static int nextId = 1;
    private int bookingId;
    private Customer customer;
    private Room room;
    private String checkInDate;
    private String checkOutDate;
    private boolean confirmed;

    public Booking(Customer customer, Room room, String checkInDate, String checkOutDate) {
        this.bookingId = nextId++;
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.confirmed = false;
    }

    public int getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public boolean isConfirmed() { return confirmed; }

    public void confirmBooking() {
        if (room.isAvailable()) {
            room.setAvailable(false);
            confirmed = true;
            System.out.println("✅ Booking Confirmed! Booking ID: " + bookingId);
        } else {
            System.out.println("❌ Room not available!");
        }
    }

    public void cancelBooking() {
        if (confirmed) {
            room.setAvailable(true);
            confirmed = false;
            System.out.println("❌ Booking Cancelled. Room " + room.getRoomNumber() + " is now available.");
        } else {
            System.out.println("⚠️ Booking not confirmed, cannot cancel.");
        }
    }

    public double calculateTotal() {
        return room.getPricePerNight();
    }

    public void displayBooking() {
        System.out.println("Booking ID: " + bookingId + " | Customer: " + customer.getName() +
                " | Room: " + room.getRoomNumber() + " | Confirmed: " + confirmed);
    }
}

// ====================== CLASS: Payment ======================
class Payment {
    private static int nextId = 1;
    private int paymentId;
    private double amount;
    private String method;

    public Payment(double amount, String method) {
        this.paymentId = nextId++;
        this.amount = amount;
        this.method = method;
    }

    public boolean processPayment() {
        System.out.println("💳 Payment of ₹" + amount + " done using " + method);
        return true;
    }
}

// ====================== CLASS: Bill ======================
class Bill {
    private static int nextId = 1;
    private int billId;
    private double totalAmount;
    private double taxRate = 0.12; // 12% GST
    private double finalAmount;

    public Bill(double totalAmount) {
        this.billId = nextId++;
        this.totalAmount = totalAmount;
        this.finalAmount = calculateFinalAmount();
    }

    public double calculateFinalAmount() {
        return totalAmount + (totalAmount * taxRate);
    }

    public void printBill() {
        System.out.println("===== 🧾 BILL #" + billId + " =====");
        System.out.println("Room Charge: ₹" + totalAmount);
        System.out.println("Tax (12%): ₹" + (totalAmount * taxRate));
        System.out.println("Total Payable: ₹" + finalAmount);
        System.out.println("============================");
    }

    public double getFinalAmount() {
        return finalAmount;
    }
}

class Hotel {
    private String hotelName;
    private List<Room> rooms;
    private List<Customer> customers;
    private List<Booking> bookings;

    public Hotel(String hotelName) {
        this.hotelName = hotelName;
        this.rooms = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    public void addRoom(Room room) {
        rooms.add(room);
        System.out.println("✅ Room " + room.getRoomNumber() + " added successfully!");
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
        System.out.println("✅ Customer " + customer.getName() + " added successfully!");
    }

    public void displayRooms() {
        System.out.println("==== ROOM LIST ====");
        if (rooms.isEmpty()) {
            System.out.println("No rooms available in the system yet!");
        } else {
            for (Room room : rooms) {
                room.displayRoomInfo();
            }
        }
    }

    public void makeReservation(int custId, int roomNo, String checkIn, String checkOut) {
        Customer c = findCustomerById(custId);
        Room r = findRoomByNumber(roomNo);

        if (c != null && r != null) {
            Booking b = new Booking(c, r, checkIn, checkOut);
            b.confirmBooking();
            if (b.isConfirmed()) {
                bookings.add(b);
                double total = c.applyDiscount(b.calculateTotal());
                Bill bill = new Bill(total);
                bill.printBill();
                Payment p = new Payment(bill.getFinalAmount(), "Credit Card");
                p.processPayment();
            }
        } else {
            System.out.println("⚠️ Invalid Customer ID or Room Number!");
        }
    }

    public void cancelReservation(int bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                b.cancelBooking();
                return;
            }
        }
        System.out.println("⚠️ Booking not found!");
    }

    private Customer findCustomerById(int id) {
        for (Customer c : customers) {
            if (c.getCustomerId() == id)
                return c;
        }
        return null;
    }

    private Room findRoomByNumber(int no) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == no)
                return r;
        }
        return null;
    }
}

// ====================== MAIN CLASS ======================
public class HotelReservationSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotel hotel = new Hotel("OceanView");

        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. Add Room");
            System.out.println("2. Add Customer");
            System.out.println("3. Make Reservation");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Display Rooms");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter Room Number: ");
                    int rno = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Room Type: ");
                    String type = sc.nextLine();
                    System.out.print("Enter Price per Night: ");
                    double price = sc.nextDouble();
                    hotel.addRoom(new Room(rno, type, price));
                    break;

                case 2:
                    System.out.print("Enter Customer ID: ");
                    int cid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Contact: ");
                    String contact = sc.nextLine();
                    System.out.print("Premium Customer? (y/n): ");
                    char p = sc.next().charAt(0);
                    if (p == 'y' || p == 'Y')
                        hotel.addCustomer(new PremiumCustomer(cid, name, contact, 0.1));
                    else
                        hotel.addCustomer(new Customer(cid, name, contact));
                    break;

                case 3:
                    System.out.print("Enter Customer ID: ");
                    int cust = sc.nextInt();
                    System.out.print("Enter Room Number: ");
                    int room = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Check-in Date: ");
                    String cin = sc.nextLine();
                    System.out.print("Enter Check-out Date: ");
                    String cout = sc.nextLine();
                    hotel.makeReservation(cust, room, cin, cout);
                    break;

                case 4:
                    System.out.print("Enter Booking ID: ");
                    int bid = sc.nextInt();
                    hotel.cancelReservation(bid);
                    break;

                case 5:
                    hotel.displayRooms();
                    break;

                case 6:
                    System.out.println("👋 Thank you for using Hotel Reservation System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}
