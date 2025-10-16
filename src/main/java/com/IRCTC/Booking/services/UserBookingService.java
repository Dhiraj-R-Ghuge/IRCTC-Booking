package com.IRCTC.Booking.services;

import com.IRCTC.Booking.util.UserServiceUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.IRCTC.Booking.entities.Train;
import com.IRCTC.Booking.entities.user;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserBookingService {
    private user us;
    private List<user> userList;

    private ObjectMapper objectmapper = new ObjectMapper();

    private static final String USERS_PATH = "E:\\javaback\\IRCTC_Grad\\src\\main\\java\\com\\IRCTC\\Booking\\localDB\\user.json";

    public UserBookingService(user us) throws IOException {
        this.us = us;
        loaduser();
    }

    public Boolean loginUser() {
        Optional<user> foundUser = userList.stream().filter(us -> {
            return us.getName().equals(us.getName()) && UserServiceUtil.checkPassword(us.getPassword(), us.getHashpassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(user us) {
        try {
            userList.add(us);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USERS_PATH);
        objectmapper.writeValue(usersFile, userList);
    }

    public UserBookingService() throws IOException {

        loaduser();

    }

    public List<user> loaduser() throws IOException {

        File user = new File(USERS_PATH);
        return objectmapper.readValue(user, new TypeReference<List<user>>() {
        });
    }

    public void fetchBookings() {
        Optional<user> userFetched = userList.stream().filter(us -> {
            return us.getName().equals(us.getName()) && UserServiceUtil.checkPassword(us.getPassword(), us.getHashpassword());
        }).findFirst();
        if (userFetched.isPresent()) {
            userFetched.get().printTickts();
        }
    }

    // todo: Complete this function
    public Boolean cancelBooking(String ticketId) {

        Scanner s = new Scanner(System.in);
        System.out.println("Enter the ticket id to cancel");
        ticketId = s.next();

        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be null or empty.");
            return Boolean.FALSE;
        }

        String finalTicketId1 = ticketId;  //Because strings are immutable
        boolean removed = us.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(finalTicketId1));

        String finalTicketId = ticketId;
        us.getTicketsBooked().removeIf(Ticket -> Ticket.getTicketId().equals(finalTicketId));
        if (removed) {
            System.out.println("Ticket with ID " + ticketId + " has been canceled.");
            return Boolean.TRUE;
        } else {
            System.out.println("No ticket found with ID " + ticketId);
            return Boolean.FALSE;
        }
    }


    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true; // Booking successful
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }
}

