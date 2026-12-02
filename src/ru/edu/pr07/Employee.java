package ru.edu.pr07;

public record Employee(String id, String fullName) {
    public Employee {
        if (id == null || id.isBlank() || fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Employee data is invalid");
        }
    }
}
