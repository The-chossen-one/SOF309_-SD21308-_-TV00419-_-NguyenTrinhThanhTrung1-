package com.demo.repository;

import com.demo.model.Bike;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String BIKES_CSV = "/data/bikes.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Bike> bikes = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger bikeIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        bikes.clear();
        loadUsers();
        loadBikes();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadBikes() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(BIKES_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + BIKES_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    Bike bike = new Bike(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    bikes.add(bike);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + BIKES_CSV, e);
        }
        bikeIdGenerator.set(maxId);
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            user.setId(userIdGenerator.incrementAndGet());
        }
        users.add(user);
        return user;
    }

    public synchronized List<Bike> findAllBikes() {
        return new ArrayList<>(bikes);
    }

    public synchronized Bike findBikeById(int id) {
        for (Bike b : bikes) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    public synchronized Bike findBikeByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Bike b : bikes) {
            if (b.getCode().equalsIgnoreCase(code)) {
                return b;
            }
        }
        return null;
    }

    public synchronized Bike saveBike(Bike bike) {
        if (bike.getId() <= 0) {
            bike.setId(bikeIdGenerator.incrementAndGet());
            bikes.add(bike);
            return bike;
        }
        for (int i = 0; i < bikes.size(); i++) {
            if (bikes.get(i).getId() == bike.getId()) {
                bikes.set(i, bike);
                return bike;
            }
        }
        bikes.add(bike);
        return bike;
    }

    public synchronized boolean deleteBike(int id) {
        return bikes.removeIf(b -> b.getId() == id);
    }
}
