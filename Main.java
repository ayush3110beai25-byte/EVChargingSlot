import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Scanner;

class Charger {
    final String id;
    final String station;
    final String connector;
    final int rate;

    Charger(String id, String station, String connector, int rate) {
        this.id = id;
        this.station = station;
        this.connector = connector;
        this.rate = rate;
    }
}

class Booking {
    final String vehicle;
    final Charger charger;
    final int start;
    final int end;

    Booking(String vehicle, Charger charger, int start, int end) {
        this.vehicle = vehicle;
        this.charger = charger;
        this.start = start;
        this.end = end;
    }

    int hours() {
        return end - start;
    }

    int cost() {
        return hours() * charger.rate;
    }

    boolean overlaps(int newStart, int newEnd) {
        return newStart < end && start < newEnd;
    }
}

class Hub {
    private final ArrayList<Charger> chargers = new ArrayList<>();
    private final HashMap<String, String> vehicles = new HashMap<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();

    Hub() {
        chargers.add(new Charger("C1", "Sector 17", "CCS2", 60));
        chargers.add(new Charger("C2", "Sector 17", "TYPE2", 40));
        chargers.add(new Charger("C3", "Sector 35", "CCS2", 80));
    }

    void register(String vehicle, String connector) {
        if (vehicle.isEmpty()) {
            System.out.println("Enter a vehicle number.");
            return;
        }

        if (vehicles.containsKey(vehicle)) {
            System.out.println("Vehicle already registered.");
            return;
        }

        if (!connector.equals("CCS2") && !connector.equals("TYPE2")) {
            System.out.println("Choose CCS2 or TYPE2.");
            return;
        }

        vehicles.put(vehicle, connector);
        System.out.println("Vehicle registered.");
    }

    boolean isFree(Charger charger, int start, int end) {
        for (Booking b : bookings) {
            if (b.charger.id.equals(charger.id) && b.overlaps(start, end)) {
                return false;
            }
        }
        return true;
    }

    void showChargers() {
        for (Charger c : chargers) {
            System.out.println(c.id + " | " + c.station + " | " + c.connector
                    + " | Rs." + c.rate + " per hour");

            System.out.print("Free one-hour slots:");
            boolean found = false;

            for (int hour = 9; hour < 17; hour++) {
                if (isFree(c, hour, hour + 1)) {
                    System.out.print(" " + hour + "-" + (hour + 1));
                    found = true;
                }
            }

            if (!found) {
                System.out.print(" None");
            }
            System.out.println();
        }
    }

    synchronized void reserve(String vehicle, String chargerId, int start, int end) {
        if (!vehicles.containsKey(vehicle)) {
            System.out.println("Register your vehicle first.");
            return;
        }

        if (start < 9 || end > 17 || start >= end) {
            System.out.println("Choose hours between 9 and 17, with start before end.");
            return;
        }

        Charger selected = null;

        for (Charger c : chargers) {
            if (c.id.equals(chargerId)) {
                selected = c;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Charger ID does not exist.");
            return;
        }

        String vehicleConnector = vehicles.get(vehicle);

        if (!selected.connector.equals(vehicleConnector)) {
            System.out.println("This charger does not support your vehicle connector.");
            return;
        }

        if (!isFree(selected, start, end)) {
            System.out.println("This charger is already booked for that time.");
            return;
        }

        for (Booking b : bookings) {
            if (b.vehicle.equals(vehicle) && b.overlaps(start, end)) {
                System.out.println("Your vehicle already has a booking at that time.");
                return;
            }
        }

        Booking booking = new Booking(vehicle, selected, start, end);
        bookings.add(booking);
        System.out.println("Booking confirmed. Estimated cost = Rs." + booking.cost());
    }

    void stationReport(String station) {
        int revenue = 0;
        int count = 0;

        System.out.println("\nStation: " + station);

        for (Charger c : chargers) {
            if (c.station.equals(station)) {
                int bookedHours = bookings.stream()
                        .filter(b -> b.charger.id.equals(c.id))
                        .mapToInt(b -> b.hours())
                        .sum();

                double utilization = bookedHours * 100.0 / 8;
                System.out.println(c.id + " | Booked hours: " + bookedHours
                        + " | Utilization: " + utilization + "%");
            }
        }

        for (Booking b : bookings) {
            if (b.charger.station.equals(station)) {
                System.out.println(b.vehicle + " | " + b.charger.id + " | "
                        + b.start + "-" + b.end + " | Rs." + b.cost());
                count++;
                revenue += b.cost();
            }
        }

        System.out.println("Total reservations: " + count);
        System.out.println("Estimated revenue: Rs." + revenue);
    }
}

public class Main {
    static final Scanner input = new Scanner(System.in);

    static String ask(String question) {
        System.out.print(question + " ");
        return input.nextLine().trim().toUpperCase(Locale.ROOT);
    }

    public static void main(String[] args) {
        Hub hub = new Hub();

        while (true) {
            System.out.println("\nEV Charging Slot Reservation Hub");
            System.out.println("1. Show chargers and free slots");
            System.out.println("2. Register vehicle");
            System.out.println("3. Book charger");
            System.out.println("4. Show station reports");
            System.out.println("5. Exit");

            String choice = ask("Enter choice:");

            switch (choice) {
                case "1":
                    hub.showChargers();
                    break;

                case "2":
                    String plate = ask("Vehicle number:");
                    String connector = ask("Connector (CCS2 or TYPE2):");
                    hub.register(plate, connector);
                    break;

                case "3":
                    String vehicle = ask("Vehicle number:");
                    String chargerId = ask("Charger ID:");

                    try {
                        int start = Integer.parseInt(ask("Start hour:"));
                        int end = Integer.parseInt(ask("End hour:"));
                        hub.reserve(vehicle, chargerId, start, end);
                    } catch (NumberFormatException e) {
                        System.out.println("Enter whole hours, for example 10 and 12.");
                    }
                    break;

                case "4":
                    hub.stationReport("Sector 17");
                    hub.stationReport("Sector 35");
                    break;

                case "5":
                    System.out.println("Session ended.");
                    return;

                default:
                    System.out.println("Choose a number from 1 to 5.");
            }
        }
    }
}