package org.example;

import org.example.repository.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Flight Booking Server...");

        // Initialize all Repositories
        EmployeeDBrepo employeeRepo = new EmployeeDBrepo();
        FlightDBrepo flightRepo = new FlightDBrepo();
        TicketDBrepo ticketRepo = new TicketDBrepo();
        CustomerDBrepo customerRepo = new CustomerDBrepo();

        try (ServerSocket serverSocket = new ServerSocket(5555)) {
            System.out.println("Server listening on port 5555...");

            while (true) {
                // Accept multiple clients
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected from: " + clientSocket.getInetAddress());

                // Start a new thread for each client
                ClientHandler worker = new ClientHandler(clientSocket, employeeRepo, flightRepo, ticketRepo, customerRepo);
                worker.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}