package org.example;

import org.example.model.*;
import org.example.repository.*;
import java.io.*;
import java.net.Socket;
import java.util.Optional;

public class ClientHandler extends Thread {
    private Socket socket;
    private EmployeeDBrepo employeeRepo;
    private FlightDBrepo flightRepo;
    private TicketDBrepo ticketRepo;
    private CustomerDBrepo customerRepo;
    //list of listeners, adica modificanti actvi ai aplicatiei
    public static java.util.List<PrintWriter> activeListeners = new java.util.ArrayList<>();

    public ClientHandler(Socket s, EmployeeDBrepo e, FlightDBrepo f, TicketDBrepo t, CustomerDBrepo c) {
        this.socket = s;
        this.employeeRepo = e;
        this.flightRepo = f;
        this.ticketRepo = t;
        this.customerRepo = c;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String request;
            while ((request = in.readLine()) != null) {
                String[] parts = request.trim().split("\\|");
                System.out.println("SERVER RECEIVED: [" + request + "]");
                String command = parts[0];

                switch (command) {
                    case "LOGIN":
                        Optional<Employee> emp = employeeRepo.findByUsernameAndPassword(parts[1], parts[2]);
                        if (emp.isPresent()) out.println("OK|" + emp.get().getId());
                        else out.println("ERROR|Invalid");
                        break;

                    case "GET_FLIGHTS":
                        StringBuilder fsb = new StringBuilder("OK|");
                        for (Flight f : flightRepo.findAll()) {
                            fsb.append(f.getId()).append(",").append(",")
                                    .append(f.getDepartureTime()).append(",").append(f.getDestination()).append(",")
                                    .append(f.getAvailableSeats()).append("#");
                        }
                        out.println(fsb.toString());
                        break;

                    case "GET_CUSTOMERS":
                        StringBuilder csb = new StringBuilder("OK|");
                        for (Customer c : customerRepo.findAll()) {
                            csb.append(c.getId()).append(",").append(c.getName()).append(",")
                                    .append(c.getAddress()).append("#");
                        }
                        out.println(csb.toString());
                        break;

                    case "BUY_TICKET":
                        ticketRepo.save(new Ticket(0L, Long.parseLong(parts[1]), Long.parseLong(parts[2]), Integer.parseInt(parts[3])));
                        out.println("OK|Saved");
                        break;

                    case "ADD_CUSTOMER":
                        customerRepo.save(new Customer(0L, parts[1], parts[2]));
                        out.println("OK|Saved");
                        break;

                    case "FIND_FLIGHTS":
                        StringBuilder fSearch = new StringBuilder("OK|");
                        for (Flight f : flightRepo.findAll()) {
                            if (f.getDestination().equalsIgnoreCase(parts[1]) &&
                                    f.getDepartureTime().toString().contains(parts[2])) {
                                fSearch.append(f.getId()).append(",").append(",")
                                        .append(f.getDepartureTime()).append(",").append(f.getDestination()).append(",")
                                        .append(f.getAvailableSeats()).append("#");
                            }
                        }
                        out.println(fSearch.toString());
                        break;

                    case "GET_FLIGHT":
                        Optional<Flight> fOpt = flightRepo.findOne(Long.parseLong(parts[1]));
                        if (fOpt.isPresent()) {
                            Flight f = fOpt.get();
                            out.println("OK|" + f.getId() + ","  + ","
                                    + f.getDepartureTime() + "," + f.getDestination() + ","
                                    + f.getAvailableSeats());
                        } else {
                            out.println("ERROR|Not found");
                        }
                        break;

                    case "UPDATE_FLIGHT":
                        Optional<Flight> flightToUpdOpt = flightRepo.findOne(Long.parseLong(parts[1]));
                        if (flightToUpdOpt.isPresent()) {
                            Flight flightToUpdate = flightToUpdOpt.get();
                            flightToUpdate.setAvailableSeats(Integer.parseInt(parts[2]));
                            flightRepo.update(flightToUpdate);
                            // Loop through listeners and shout
                            System.out.println(">>> BROADCASTING to " + activeListeners.size() + " listeners!");
                            for (PrintWriter listener : activeListeners) {
                                listener.println("NOTIFY_UPDATE");
                            }
                            out.println("OK|Updated");
                        } else {
                            out.println("ERROR|Not found");
                        }
                        break;

                    case "LISTEN":
                        // Add this client's output to our list of listeners
                        activeListeners.add(out);
                        System.out.println("A client connected for notifications!");
                        break;


                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected.");
        }
    }
}