import java.util.*;

// ---- Interfaces ----
interface Cancellable { double cancel(); boolean isCancelled(); }
interface Printable   { void printDetails(); }

// ---- Custom Exceptions ----
class NotEnoughMoneyException extends Exception { public NotEnoughMoneyException(String m) { super(m); } }
class BadTicketException      extends Exception { public BadTicketException(String m)      { super(m); } }
class BadInputException       extends Exception { public BadInputException(String m)       { super(m); } }

// ---- Abstract Class: Ticket ----
abstract class Ticket implements Cancellable, Printable {
    private static int nextId = 100;
    private final int id;
    private final String airline, city, time;
    private final int seats;
    private boolean cancelled = false;

    public Ticket(String airline, String city, String time, int seats) {
        this.id = ++nextId;
        this.airline = airline; this.city = city;
        this.time = time; this.seats = seats;
    }

    public abstract double pricePerSeat();
    public abstract String seatClass();
    public double totalCost() { return pricePerSeat() * seats; }

    @Override public double cancel() {
        if (!cancelled) { cancelled = true; return totalCost(); }
        return 0;
    }
    @Override public boolean isCancelled() { return cancelled; }

    @Override public void printDetails() {
        System.out.println("  --------------------------------------------------");
        System.out.println("  Ticket No   : #" + id);
        System.out.println("  Flight      : " + airline + " going to " + city);
        System.out.println("  Seat Type   : " + seatClass());
        System.out.println("  Departure   : " + time);
        System.out.println("  Seats       : " + seats);
        System.out.printf ("  Total Price : Rs. %,.0f%n", totalCost());
        System.out.println("  Status      : " + (cancelled ? "Cancelled" : "Confirmed"));
        System.out.println("  --------------------------------------------------");
    }

    public int    getId()        { return id; }
    public String getAirline()   { return airline; }
    public int    getSeats()     { return seats; }
}

// ---- Child Classes: Inheritance + Polymorphism ----
class FirstClass    extends Ticket {
    private final double p;
    public FirstClass(String a, String c, String t, int s, double p)    { super(a,c,t,s); this.p=p; }
    @Override public double pricePerSeat() { return p; }
    @Override public String seatClass()    { return "First Class"; }
}
class BusinessClass extends Ticket {
    private final double p;
    public BusinessClass(String a, String c, String t, int s, double p) { super(a,c,t,s); this.p=p; }
    @Override public double pricePerSeat() { return p; }
    @Override public String seatClass()    { return "Business Class"; }
}
class EconomyClass  extends Ticket {
    private final double p;
    public EconomyClass(String a, String c, String t, int s, double p)  { super(a,c,t,s); this.p=p; }
    @Override public double pricePerSeat() { return p; }
    @Override public String seatClass()    { return "Economy Class"; }
}

// ---- Passenger: Encapsulation ----
class Passenger implements Printable {
    private String name, age, passport, email;

    public void setName(String v)     throws BadInputException { if(v==null||v.trim().isEmpty()) throw new BadInputException("Please enter your name.");            name=v.trim(); }
    public void setAge(String v)      throws BadInputException { if(v==null||v.trim().isEmpty()) throw new BadInputException("Please enter your age.");             age=v.trim(); }
    public void setPassport(String v) throws BadInputException { if(v==null||v.trim().isEmpty()) throw new BadInputException("Passport number cannot be blank.");   passport=v.trim(); }
    public void setEmail(String v)    throws BadInputException { if(v==null||!v.contains("@"))   throw new BadInputException("That doesn't look like a valid email."); email=v.trim(); }

    public String getName() { return name; }

    @Override public void printDetails() {
        System.out.println("  Name     : " + name);
        System.out.println("  Age      : " + age);
        System.out.println("  Passport : " + passport);
        System.out.println("  Email    : " + email);
    }
}

// ---- Airline: Encapsulation ----
class Airline implements Printable {
    private final String name, time, city;
    private final double first, business, economy;

    public Airline(String name, String time, String city, double f, double b, double e) {
        this.name=name; this.time=time; this.city=city;
        this.first=f; this.business=b; this.economy=e;
    }

    public Ticket makeTicket(int cls, int seats) throws BadTicketException {
        if (cls==1) return new FirstClass   (name, city, time, seats, first);
        if (cls==2) return new BusinessClass(name, city, time, seats, business);
        if (cls==3) return new EconomyClass (name, city, time, seats, economy);
        throw new BadTicketException("Oops! That class option does not exist.");
    }

    public double getPrice(int cls) throws BadTicketException {
        if(cls==1) return first; if(cls==2) return business; if(cls==3) return economy;
        throw new BadTicketException("Oops! That class option does not exist.");
    }

    public String getName() { return name; }

    @Override public void printDetails() {
        System.out.printf("  %-22s %-8s %-13s %,10.0f %,14.0f %,14.0f%n",
            name, time, city, first, business, economy);
    }
}

// ---- Wallet: Exception Handling ----
class Wallet {
    private double balance;

    public Wallet(double amt) throws NotEnoughMoneyException {
        if (amt < 23000) throw new NotEnoughMoneyException(
            "Sorry, you need at least Rs. 23,000 to book a ticket. You added Rs. " + amt);
        this.balance = amt;
    }

    public void pay(double amt) throws NotEnoughMoneyException {
        if (amt > balance) throw new NotEnoughMoneyException(
            String.format("Not enough balance! You need Rs. %,.0f but only have Rs. %,.0f.", amt, balance));
        balance -= amt;
    }

    public void refund(double amt) { balance += amt; }
    public void showBalance()      { System.out.printf("  Your current balance : Rs. %,.0f%n", balance); }
}

// ---- Booking System: Collections + Core Logic ----
class BookingSystem {
    private final Airline[] airlines;
    private final ArrayList<Ticket> myTickets = new ArrayList<>();
    private final Passenger passenger;
    private Wallet wallet;
    private final Scanner sc;

    public BookingSystem(Airline[] airlines, Passenger p, Scanner sc) {
        this.airlines=airlines; this.passenger=p; this.sc=sc;
    }

    public void addMoney() {
        while (true) {
            try {
                System.out.print("\nHow much money do you want to add to your wallet? Rs. ");
                wallet = new Wallet(Double.parseDouble(sc.nextLine().trim()));
                System.out.println("  Great! Money added successfully.\n");
                break;
            } catch (NotEnoughMoneyException | NumberFormatException e) {
                System.out.println("  Hmm, " + e.getMessage() + " Please try again.");
            }
        }
    }

    public void bookTicket() {
        int pick;
        do {
            System.out.println("\n--- Which airline do you want to fly with? ---");
            for (int i=0; i<airlines.length; i++)
                System.out.println("  " + (i+1) + ". " + airlines[i].getName());
            System.out.print("  Your choice (0 to go back): ");
            pick = readInt();
            if (pick==0) break;
            if (pick<1 || pick>airlines.length) { System.out.println("  That option doesn't exist, try again!"); continue; }

            System.out.println("\n  Which seat class do you prefer?");
            System.out.println("  1. First Class   2. Business Class   3. Economy Class");
            System.out.print("  Your choice: ");
            int cls = readInt();

            System.out.print("  How many seats do you need? ");
            int qty = readInt();
            if (qty <= 0) { System.out.println("  Please enter a valid number of seats."); continue; }

            try {
                double cost = airlines[pick-1].getPrice(cls) * qty;
                System.out.printf("  Total cost will be Rs. %,.0f. Confirming...%n", cost);
                wallet.pay(cost);
                Ticket t = airlines[pick-1].makeTicket(cls, qty);
                myTickets.add(t);
                System.out.println("  Your ticket is booked! Here are your details:");
                t.printDetails();
                wallet.showBalance();
            } catch (NotEnoughMoneyException | BadTicketException e) {
                System.out.println("  Sorry! " + e.getMessage());
            }
        } while (pick != 0);
    }

    public void cancelTicket() {
        ArrayList<Ticket> active = new ArrayList<>();
        for (Ticket t : myTickets) if (!t.isCancelled()) active.add(t);
        if (active.isEmpty()) { System.out.println("  You have no active tickets to cancel."); return; }

        System.out.println("\n--- Your active tickets ---");
        for (int i=0; i<active.size(); i++) {
            System.out.println("  Option " + (i+1) + ":");
            active.get(i).printDetails();
        }
        System.out.print("  Which ticket do you want to cancel? (0 to go back): ");
        int ch = readInt();
        if (ch<1 || ch>active.size()) { System.out.println("  That option doesn't exist."); return; }

        double refund = active.get(ch-1).cancel();
        wallet.refund(refund);
        System.out.printf("  Done! We have refunded Rs. %,.0f to your wallet.%n", refund);
        wallet.showBalance();
    }

    public void showSummary() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("               YOUR BOOKING SUMMARY");
        System.out.println("=".repeat(70));
        System.out.println("  Passenger Info:");
        passenger.printDetails();
        System.out.println("\n  Your Tickets:");
        if (myTickets.isEmpty()) { System.out.println("  You did not book any tickets."); }
        else {
            int total=0; double spent=0;
            for (Ticket t : myTickets) {
                t.printDetails();
                if (!t.isCancelled()) { total+=t.getSeats(); spent+=t.totalCost(); }
            }
            System.out.println("  Total seats booked : " + total);
            System.out.printf ("  Total amount spent : Rs. %,.0f%n", spent);
        }
        wallet.showBalance();
        System.out.println("=".repeat(70));
    }

    private int readInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("  Please type a number: "); }
        }
    }
}

// ---- Main ----
public class FlightBookingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=".repeat(70));
        System.out.println("         Welcome to Nikta Airlines Booking System!");
        System.out.println("=".repeat(70));

        Passenger p = new Passenger();
        boolean ok = false;
        while (!ok) {
            try {
                System.out.print("Your full name   : "); p.setName(sc.nextLine());
                System.out.print("Your age         : "); p.setAge(sc.nextLine());
                System.out.print("Passport number  : "); p.setPassport(sc.nextLine());
                System.out.print("Email address    : "); p.setEmail(sc.nextLine());
                ok = true;
            } catch (BadInputException e) { System.out.println("  Oops! " + e.getMessage() + " Let's try again.\n"); }
        }

        Airline[] airlines = {
            new Airline("FRENCH AIRLINES",  "09:00", "Paris",    55000, 45000, 35000),
            new Airline("DUBAI AIRLINES",   "10:00", "Baku",     50000, 40000, 30000),
            new Airline("UNITED AIRWAYS",   "11:00", "New York", 48000, 38000, 28000),
            new Airline("FLY EMIRATES",     "12:00", "Dubai",    45000, 35000, 25000),
            new Airline("TURKISH AIRLINES", "13:00", "Istanbul", 43000, 33000, 23000),
        };

        System.out.println("\n  Here are today's available flights:\n");
        System.out.printf("  %-22s %-8s %-13s %10s %14s %14s%n","Airline","Departs","Destination","First","Business","Economy");
        System.out.println("  " + "-".repeat(68));
        for (Airline a : airlines) a.printDetails();

        BookingSystem sys = new BookingSystem(airlines, p, sc);
        System.out.println("\nHello, " + p.getName() + "! Let's get started.");
        sys.addMoney();

        int ch;
        do {
            System.out.println("\nWhat would you like to do?");
            System.out.println("  1. Book a ticket");
            System.out.println("  2. Cancel a ticket");
            System.out.println("  3. View my booking summary");
            System.out.println("  4. Exit");
            System.out.print("Your choice: ");
            ch = -1;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a number!"); }
            if      (ch==1) sys.bookTicket();
            else if (ch==2) sys.cancelTicket();
            else if (ch==3) sys.showSummary();
            else if (ch==4) { sys.showSummary(); System.out.println("\nThank you for using Nikta Airlines. Safe travels!"); }
            else System.out.println("  That's not a valid option, please try 1 to 4.");
        } while (ch != 4);

        sc.close();
    }
}
