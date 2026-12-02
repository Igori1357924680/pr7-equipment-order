package ru.edu.pr07;

public class OrderService {
    public Order createOrder(Employee employee) {
        return new Order(employee);
    }
}