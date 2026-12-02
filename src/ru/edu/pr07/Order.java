package ru.edu.pr07;

import java.util.*;

public class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee);
    }

    public void addProduct(Product product, int quantity) {
        // R8: Запрет изменения CONFIRMED
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot add product to confirmed order");
        }
        // R7: Объединение повторов
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.increase(quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    public void removeProduct(String productId) {
        // R8: Запрет изменения CONFIRMED
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot remove product from confirmed order");
        }
        items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public double total() {
        // R9: Пересчет при каждом вызове
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    public void confirm() {
        // R8: Запрет повторного подтверждения
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order is already confirmed");
        }
        // R10: Запрет подтверждения пустого заказа
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm empty order");
        }
        status = OrderStatus.CONFIRMED;
    }

    public List<OrderItem> getItems() {
        // R11: Неизменяемая копия
        return List.copyOf(items);
    }

    public OrderStatus getStatus() { return status; }
}
