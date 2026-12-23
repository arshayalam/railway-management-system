import java.io.*;
import java.util.*;

class Train
{
    String trainNumber, trainName, sourceCity, destinationCity;
    String departure, arrival, nonACFare, acFare;

    // Format: TrainNumber,TrainName,SourceCity,DestinationCity,Departure,Arrival,NonAC_Fare,AC_Fare
    Train(String csvLine)
    {
        String[] p = Arrays.copyOf(csvLine.split(",", -1), 8);
        for (int i = 0; i < p.length; i++)
            p[i] = (p[i] == null) ? "N/A" : p[i].trim();
        trainNumber = p[0];
        trainName = p[1];
        sourceCity = p[2].toUpperCase();
        destinationCity = p[3].toUpperCase();
        departure = p[4];
        arrival = p[5];
        nonACFare = p[6];
        acFare = p[7];
    }
}

class Passenger
{
    String name, age, aadhar, dob, phone;

    Passenger(String name, String age, String aadhar, String dob, String phone)
    {
        this.name = name;
        this.age = age;
        this.aadhar = aadhar;
        this.dob = dob;
        this.phone = phone;
    }

    // Remove separator characters so the saved record doesn't break
    static String clean(String s)
    {
        return s.replace(",", "").replace("|", "").replace(";", "");
    }

    String csv()
    {
        return clean(name) + "|" + clean(age) + "|" + clean(aadhar) + "|" + clean(dob) + "|" + clean(phone);
    }
}

// Everything to do with the look of the screens
class Screen
{
    static final int WIDTH = 60;

    static void line(char c)
    {
        char[] bar = new char[WIDTH + 2];
        Arrays.fill(bar, c);
        System.out.println("+" + new String(bar) + "+");
    }

    static void row(String text)
    {
        System.out.println(String.format("| %-" + WIDTH + "s |", text));
    }

    static void title(String text)
    {
        System.out.println();
        line('=');
        int left = (WIDTH - text.length()) / 2;
        row(String.format("%" + (left + text.length()) + "s", text));
        line('=');
    }

    static void box(String heading, String... rows)
    {
        title(heading);
        for (String r : rows)
            row(r);
        line('-');
    }

    static void field(String label, String value)
    {
        row(String.format("%-14s : %s", label, value));
    }

    static void success(String message)
    {
        System.out.println("\n  [OK] " + message);
    }

    static void error(String message)
    {
        System.out.println("\n  [!] " + message);
    }
}

public class RailwayManagement
{
    static final String TRAIN_FILE = "Info.txt";
    static final String TICKETS_FILE = "Tickets.txt";
    static final int MAX_PASSENGERS = 6;

    ArrayList<Train> trains = new ArrayList<Train>();
    Scanner sc = new Scanner(System.in);

    public static void main(String[] args)
    {
        RailwayManagement app = new RailwayManagement();
        app.loadTrains();
        app.mainMenuLoop();
    }

    String ask(String question)
    {
        System.out.print("  > " + question + ": ");
        return sc.nextLine().trim();
    }

    void loadTrains()
    {
        try (BufferedReader br = new BufferedReader(new FileReader(TRAIN_FILE)))
        {
            String line;
            while ((line = br.readLine()) != null)
            {
                if (line.trim().length() > 0 && !line.toLowerCase().contains("trainnumber"))
                    trains.add(new Train(line));
            }
            if (trains.isEmpty())
                Screen.error("Train file is empty.");
        }
        catch (FileNotFoundException e)
        {
            Screen.error(TRAIN_FILE + " not found. Please place it in the program folder.");
        }
        catch (IOException e)
        {
            Screen.error("Error reading trains: " + e.getMessage());
        }
    }

    void mainMenuLoop()
    {
        while (true)
        {
            Screen.box("RAILWAY MANAGEMENT SYSTEM",
                    "  [1]  Inspect about a train",
                    "  [2]  Check your bookings",
                    "  [3]  Need help",
                    "  [4]  Exit");
            String choice = ask("Choose an option (1-4)");

            if (choice.equals("1"))
                inspectTrainsFlow();
            else if (choice.equals("2"))
                checkBookingFlow();
            else if (choice.equals("3"))
                printHelp();
            else if (choice.equals("4"))
                exitProgram();
            else
                Screen.error("Invalid choice. Enter 1, 2, 3 or 4.");
        }
    }

    void exitProgram()
    {
        Screen.box("THANK YOU", "Thank you for using our system.", "Have a safe and happy journey!");
        System.exit(0);
    }

    void inspectTrainsFlow()
    {
        TreeSet<String> stations = new TreeSet<String>();
        for (Train t : trains)
        {
            stations.add(t.sourceCity);
            stations.add(t.destinationCity);
        }

        Screen.title("SEARCH TRAINS");
        String text = "Stations:";
        for (String s : stations)
        {
            if (text.length() + s.length() + 2 > Screen.WIDTH)
            {
                Screen.row(text);
                text = "         ";
            }
            text += " " + s;
        }
        Screen.row(text);
        Screen.line('-');

        String start = ask("STARTING destination").toUpperCase();
        String end = ask("FINAL destination").toUpperCase();

        ArrayList<Train> results = new ArrayList<Train>();
        for (Train t : trains)
        {
            if (t.sourceCity.equals(start) && t.destinationCity.equals(end))
                results.add(t);
        }

        if (results.isEmpty())
            Screen.error("No trains available from " + start + " to " + end + ".");
        else
            printTrainTable(results, start, end);

        while (true)
        {
            boolean canBook = !results.isEmpty();
            System.out.println("\n  [1] Main menu" + (canBook ? "    [2] Book tickets" : "") + "    [3] Exit");
            String sub = ask("Choose an option");

            if (sub.equals("1"))
                return;
            else if (sub.equals("2") && canBook)
            {
                bookTickets(results);
                return;
            }
            else if (sub.equals("3"))
                exitProgram();
            else
                Screen.error("Invalid choice.");
        }
    }

    void printTrainTable(ArrayList<Train> list, String start, String end)
    {
        String format = "| %-6s | %-35s | %-5s | %-5s | %8s | %9s |%n";
        String bar = "+--------+-------------------------------------+-------+-------+----------+-----------+";

        System.out.println("\n  " + start + "  -->  " + end + "   (" + list.size() + " found)");
        System.out.println(bar);
        System.out.printf(format, "NUMBER", "TRAIN NAME", "DEP", "ARR", "NON-AC", "AC");
        System.out.println(bar);
        for (Train t : list)
            System.out.printf(format, t.trainNumber, t.trainName, t.departure, t.arrival,
                    money(t.nonACFare), money(t.acFare));
        System.out.println(bar);
    }

    String money(String fare)
    {
        return fare.equals("N/A") ? "--" : "Rs." + fare;
    }

    void bookTickets(ArrayList<Train> candidates)
    {
        Screen.title("TICKET BOOKING");
        String number = ask("Train number");
        Train chosen = null;
        for (Train t : candidates)
        {
            if (t.trainNumber.equals(number))
                chosen = t;
        }
        if (chosen == null)
        {
            Screen.error("That train number is not in the list.");
            return;
        }

        System.out.println("\n  [1] Non-AC (" + money(chosen.nonACFare) + ")    [2] AC (" + money(chosen.acFare) + ")");
        String tclass = ask("Ticket type");
        if (!tclass.equals("1") && !tclass.equals("2"))
        {
            Screen.error("Invalid ticket type.");
            return;
        }
        String className = tclass.equals("2") ? "AC" : "Non-AC";
        if ((tclass.equals("2") ? chosen.acFare : chosen.nonACFare).equals("N/A"))
        {
            Screen.error(className + " is not available on this train.");
            return;
        }

        int pcount;
        try
        {
            pcount = Integer.parseInt(ask("Number of passengers (max " + MAX_PASSENGERS + ")"));
        }
        catch (NumberFormatException e)
        {
            Screen.error("Invalid number.");
            return;
        }
        if (pcount <= 0 || pcount > MAX_PASSENGERS)
        {
            Screen.error("Passenger count must be between 1 and " + MAX_PASSENGERS + ".");
            return;
        }

        ArrayList<Passenger> passengers = new ArrayList<Passenger>();
        for (int i = 1; i <= pcount; i++)
        {
            System.out.println("\n  --- Passenger " + i + " of " + pcount + " ---");
            String name = ask("Name");
            String age = ask("Age");
            String aadhar = ask("Aadhar number");
            String dob = ask("Date of birth (DD-MM-YYYY)");
            String phone = ask("Phone number");
            passengers.add(new Passenger(name, age, aadhar, dob, phone));
        }

        String ticketId = generateUniqueTicketID();
        String record = String.join(",", ticketId, chosen.trainNumber, chosen.trainName,
                chosen.sourceCity, chosen.destinationCity, chosen.departure, chosen.arrival,
                className, String.valueOf(pcount)) + ",";
        for (int i = 0; i < pcount; i++)
            record += (i > 0 ? ";" : "") + passengers.get(i).csv();

        if (saveBooking(record))
        {
            printTicket("BOOKING CONFIRMED", record.split(",", -1));
            Screen.success("Thank you for booking! Your ticket ID is " + ticketId);
        }
    }

    boolean saveBooking(String record)
    {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TICKETS_FILE, true)))
        {
            pw.println(record);
            if (!pw.checkError())
                return true;
            Screen.error("Failed to save booking.");
        }
        catch (IOException e)
        {
            Screen.error("Error saving booking: " + e.getMessage());
        }
        return false;
    }

    // Used for both the confirmation and "Check your bookings"
    void printTicket(String heading, String[] parts)
    {
        Screen.title(heading);
        Screen.field("Ticket ID", parts[0]);
        Screen.field("Train", parts[1] + " - " + parts[2]);
        Screen.field("Route", parts[3] + " --> " + parts[4]);
        Screen.field("Departure", parts[5]);
        Screen.field("Arrival", parts[6]);
        Screen.field("Class", parts[7]);
        Screen.field("Passengers", parts[8]);

        String[] people = parts[9].split(";");
        String[] labels = {"Name", "Age", "Aadhar", "Date of birth", "Phone"};
        for (int i = 0; i < people.length; i++)
        {
            Screen.line('-');
            Screen.row("PASSENGER " + (i + 1));
            String[] details = people[i].split("\\|", -1);
            for (int j = 0; j < details.length && j < labels.length; j++)
                Screen.field(labels[j], details[j]);
        }
        Screen.line('=');
    }

    String generateUniqueTicketID()
    {
        HashSet<String> existing = new HashSet<String>();
        try (BufferedReader br = new BufferedReader(new FileReader(TICKETS_FILE)))
        {
            String line;
            while ((line = br.readLine()) != null)
                existing.add(line.split(",", -1)[0].trim());
        }
        catch (FileNotFoundException e)
        {
            // fine: no bookings yet
        }
        catch (IOException e)
        {
            Screen.error("Error reading existing tickets: " + e.getMessage());
        }

        Random rnd = new Random();
        String id;
        do
        {
            id = "T" + (10000 + rnd.nextInt(90000));
        }
        while (existing.contains(id));
        return id;
    }

    void checkBookingFlow()
    {
        Screen.title("CHECK YOUR BOOKING");
        String tid = ask("Enter the ticket ID");

        try (BufferedReader br = new BufferedReader(new FileReader(TICKETS_FILE)))
        {
            String line;
            while ((line = br.readLine()) != null)
            {
                String[] parts = line.split(",", -1);
                if (parts.length >= 10 && parts[0].equalsIgnoreCase(tid))
                {
                    printTicket("TICKET DETAILS", parts);
                    return;
                }
            }
            Screen.error("Ticket ID not found. Please check and try again.");
        }
        catch (FileNotFoundException e)
        {
            Screen.error("No bookings found yet.");
        }
        catch (IOException e)
        {
            Screen.error("Error reading bookings: " + e.getMessage());
        }
    }

    void printHelp()
    {
        Screen.box("INDIAN RAILWAYS HELP DESK",
                "Rail Madad helpline         : 139",
                "National emergency number   : 112",
                "Child helpline              : 1098",
                "",
                "Complaints : railmadad.indianrailways.gov.in",
                "Enquiry    : www.indianrail.gov.in",
                "Booking    : www.irctc.co.in");
    }
}
