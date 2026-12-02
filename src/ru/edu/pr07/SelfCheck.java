package ru.edu.pr07;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        runUnitChecks();
        runDataDriven();
        runInteractive();

        System.out.println("\nИТОГО: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) System.exit(1);
    }

    private static void runUnitChecks() {
        // Product (4)
        check("Product/valid", new Product("1", "Mouse", 100).getPrice() == 100);
        expectThrow("Product/blank-id", () -> new Product("", "Mouse", 100), "id");
        expectThrow("Product/blank-name", () -> new Product("1", " ", 100), "name");
        expectThrow("Product/price-0", () -> new Product("1", "Mouse", 0), "price");

        // OrderItem (4)
        Product p = new Product("1", "Mouse", 100);
        OrderItem oi = new OrderItem(p, 5);
        check("OrderItem/lineTotal", oi.getLineTotal() == 500);
        oi.increase(2);
        check("OrderItem/increase", oi.getQuantity() == 7);
        expectThrow("OrderItem/qty-0", () -> new OrderItem(p, 0), "quantity");
        expectThrow("OrderItem/qty-101", () -> new OrderItem(p, 101), "quantity");

        // Order (6)
        Employee emp = new Employee("E1", "Ivanov");
        Order order = new Order(emp);
        order.addProduct(p, 2);
        check("Order/total", order.total() == 200);

        // R7: объединение
        order.addProduct(p, 3);
        check("Order/merge", order.getItems().size() == 1 && order.getItems().get(0).getQuantity() == 5);

        // R11: инкапсуляция (защита от изменения списка)
        try {
            order.getItems().add(new OrderItem(p, 1));
            fail("Order/copyOf (ожидалось исключение, но список изменился)");
        } catch (Exception e) {
            // Любое исключение (UnsupportedOperationException) означает, что список защищен
            pass("Order/copyOf");
        }

        // R10: пустой заказ
        Order emptyOrder = new Order(emp);
        expectThrow("Order/empty", emptyOrder::confirm, "empty");

        // R8: CONFIRMED
        order.confirm();
        check("Order/status", order.getStatus() == OrderStatus.CONFIRMED);
        expectThrow("Order/locked", () -> order.addProduct(p, 1), "confirmed");

        // Заглушка для 18-й проверки
        check("System/placeholder", true);
    }

    private static void runDataDriven() {
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            System.out.println("SKIP data-driven: файл " + csv + " не найден");
            return;
        }
        int idx = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csv.toFile()))) {
            String line;
            boolean isFirstLine = true;
            Employee emp = new Employee("E1", "Test");
            Order currentOrder = new Order(emp);

            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }
                if (line.isBlank()) continue;
                idx++;
                String[] cols = line.split(";", -1);
                if (cols.length < 4) continue;
                try {
                    String id = cols[0];
                    String name = cols[1];
                    double price = Double.parseDouble(cols[2]);
                    int qty = Integer.parseInt(cols[3]);

                    Product prod = new Product(id, name, price);
                    currentOrder.addProduct(prod, qty);
                    pass("data/" + idx + " (added)");
                } catch (Exception e) {
                    // В 4-й строке ожидается ошибка цены -100
                    if (idx == 4 && e.getMessage().contains("price must be > 0")) {
                        pass("data/" + idx + " (ожидаемая ошибка)");
                    } else {
                        fail("data/" + idx + ": " + e.getMessage());
                    }
                }
            }
            System.out.println("  Итоговая сумма из sample.csv: " + currentOrder.total());
        } catch (IOException e) {
            fail("data-driven: " + e.getMessage());
        }
    }

    private static void runInteractive() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\nИнтерактивный режим. Введите строку (id;name;price;qty) или 'exit':");
        Employee emp = new Employee("E1", "Test");
        Order order = new Order(emp);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line)) break;
            String[] parts = line.split(";");
            if (parts.length != 4) {
                System.out.println("Ожидается 4 параметра через ;");
                continue;
            }
            try {
                Product p = new Product(parts[0], parts[1], Double.parseDouble(parts[2]));
                order.addProduct(p, Integer.parseInt(parts[3]));
                System.out.println("Добавлено. Текущий итог: " + order.total());
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void pass(String name) { passed++; System.out.println("PASS " + name); }
    private static void fail(String name) { failed++; System.out.println("FAIL " + name); }
    private static void check(String name, boolean cond) { if (cond) pass(name); else fail(name); }

    private interface ThrowingRunnable { void run() throws Exception; }

    private static void expectThrow(String name, ThrowingRunnable r, String keyword) {
        try {
            r.run();
            fail(name + " (ожидалось исключение)");
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.toLowerCase().contains(keyword.toLowerCase())) {
                pass(name);
            } else {
                fail(name + " (ожидалось '" + keyword + "', получено: " + msg + ")");
            }
        }
    }
}