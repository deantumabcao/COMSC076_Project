/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Inventory<T> {
    private static Scanner scanner = new Scanner(System.in);// user input

    private HashMap<String, Product> productMap = new HashMap<>(); // key, value pairs for product inventory
    private String adminPassword = "codingrocks";

    /**
     * Authors: Dean Tumabcao, Gregorio Pena
     */
    public static void main(String[] args) {
        System.out.println("=== INVENTORY MANAGEMENT SYSTEM ===");

        Inventory<Product> inventory = new Inventory<>();
        String inventoryFile = "inventory.txt";
        try {
            inventory.loadData(inventoryFile);
        } catch (IOException e) {
            System.out
                    .println("[ERROR] Failed to load inventory file '" + inventoryFile + "': " + e.getMessage() + ".");
        }

        System.out.println("""
                Commands:
                1 Add product | 2 Remove product | 3 Search for product | 4 Sell product
                5 Restock product | 6 View inventory | 7 Change product category
                8 Save inventory file | 9 Clear inventory | 0 Exit""");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.print(">> Enter command: ");// prompt command

            String command = scanner.nextLine().strip().toLowerCase();
            switch (command) {// commands
                case "1":
                    System.out.println();
                    inventory.addProduct();
                    break;
                case "2":
                    System.out.println();
                    inventory.removeProduct();
                    break;
                case "3":
                    System.out.println();
                    inventory.searchProduct();
                    break;
                case "4":
                    System.out.println();
                    try {
                        inventory.sellProduct();
                    } catch (IllegalArgumentException e) {
                        System.out.println("[ERROR] Requested quantity exceeds available stock.");
                    }
                    break;
                case "5":
                    System.out.println();
                    inventory.restockProduct();
                    break;
                case "6":
                    System.out.println();
                    inventory.viewProducts();
                    break;
                case "7":
                    System.out.println();
                    inventory.changeProductCategory();
                    break;
                case "8":
                    System.out.println();
                    try {
                        inventory.saveData(inventoryFile);
                    } catch (IOException e) {
                        System.out.println(
                                "[ERROR] Failed to save inventory file 'inventory.txt': " + e.getMessage() + ".");
                    }
                    break;
                case "9":
                    System.out.println();
                    inventory.clearInventory();
                    break;
                case "help":
                    System.out.println("""
                            Commands:
                            1\tAdd product
                            2\tRemove product
                            3\tSearch for product
                            4\tSell product
                            5\tRestock product
                            6\tView inventory
                            7\tChange product category
                            8\tSave inventory file
                            9\tClear inventory
                            0\tExit program
                            """);
                    break;
                case "0":
                    running = false;
                    break;
                case "":
                    System.out.println("Empty command. Try 'help' for commands.");
                    break;
                default:
                    System.out.println("Unknown command. Try 'help' for commands.");
                    break;
            }
        }
        System.out.println("EXIT PROGRAM");
        scanner.close();
    }

    /**
     * Authors: Kristy Thai
     */
    public void addProduct() {
        System.out.println("--- ADD PRODUCT ---");

        // Product name input (add)
        System.out.print("Enter product name: ");
        String nameInput = scanner.nextLine().strip();
        if (nameInput.isEmpty()) {
            System.out.println("[ERROR] Product name cannot be blank.");
            return;
        }

        String[] words = nameInput.split("\\s+");
        String name = "";
        for (String w : words) {
            if (w.length() > 0) {
                name += w.substring(0, 1).toUpperCase()
                        + w.substring(1).toLowerCase() + " ";
            }
        }
        name = name.strip();

        // Product 4-letter code input (add)
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().strip().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("[ERROR] Input cannot have numbers.");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("[ERROR] Input has to be exactly 4 letters.");
            } else {
                break;
            }
        }

        // Product 3-digit code input (add)
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().strip();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("[ERROR] Input cannot have letters.");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("[ERROR] Input has to be exactly 3 digits.");
            } else {
                break;
            }
        }

        // Finalized ID (LETTER-DIGIT)
        String id = idLetters + "-" + idNumbers;

        // Inventory ID check
        if (productMap.containsKey(id)) {
            System.out.println("[ERROR] Product ID '" + id
                    + "' is already in inventory.");
            return;
        }

        // Product category input
        String category = "";
        while (true) {
            System.out.print("Enter category: ");
            String categoryInput = scanner.nextLine().strip();

            if (categoryInput.matches(".*\\d.*")) {
                System.out.println("[ERROR] Category cannot contain numbers.");
            } else if (categoryInput.isEmpty()) {
                System.out.println("[ERROR] Category cannot be blank.");
            } else {
                category = categoryInput.substring(0, 1).toUpperCase()
                        + categoryInput.substring(1).toLowerCase();
                break;
            }
        }

        // Product price input
        BigDecimal price = BigDecimal.valueOf(-1);
        while (price.compareTo(BigDecimal.ZERO) < 0) {
            System.out.print("Enter price: $");
            try {
                price = new BigDecimal(scanner.nextLine().strip());
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("[ERROR] Price cannot be negative.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Input can only contain numbers.");
                price = BigDecimal.valueOf(-1);
            }
        }

        // Product quantity input
        int quantity = -1;
        while (quantity < 0) {
            System.out.print("Enter quantity in stock: ");
            try {
                quantity = Integer.parseInt(scanner.nextLine().strip());
                if (quantity < 0) {
                    System.out.println("[ERROR] Quantity cannot be negative.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Input can only contain numbers.");
                quantity = -1;
            }
        }

        // Save product to hashmap
        Product newProduct = new Product(name, id, category, price, quantity);
        productMap.put(id, newProduct);

        System.out
                .println("[OK] Added product (" + id + " | " + name + " | " + category + " | $" + price + " | "
                        + quantity
                        + " units).");
    }

    /**
     * Authors: Kristy Thai
     */
    public void removeProduct() {
        System.out.println("--- REMOVE PRODUCT ---");
        System.out.println("1. Remove by Product ID");
        System.out.println("2. Remove by Product Name");
        System.out.print("Option: ");

        String option = scanner.nextLine().strip();

        if (option.equals("1")) {

            // Product 4-letter code input (remove)
            String idLetters = "";
            while (true) {
                System.out.print("Enter ID 4-letter code (ex. OFFC): ");
                idLetters = scanner.nextLine().strip().toUpperCase();

                if (idLetters.matches(".*\\d.*")) {
                    System.out.println("[ERROR] Input cannot have numbers.");
                } else if (idLetters.matches(".*[^A-Z].*")) {
                    System.out.println("[ERROR] Input cannot have symbols/spaces.");
                } else if (!idLetters.matches("^[A-Z]{4}$")) {
                    System.out.println("[ERROR] Input has to be exactly 4 letters.");
                } else {
                    break;
                }
            }

            // Product 3-digit code input (remove)
            String idNumbers = "";
            while (true) {
                System.out.print("Enter ID 3-digit code (ex. 017): ");
                idNumbers = scanner.nextLine().strip();

                if (idNumbers.matches(".*[a-zA-Z].*")) {
                    System.out.println("[ERROR] Input cannot have letters.");
                } else if (idNumbers.matches(".*[^0-9].*")) {
                    System.out.println("[ERROR] Input cannot have symbols/spaces.");
                } else if (!idNumbers.matches("^\\d{3}$")) {
                    System.out.println("[ERROR] Input has to be exactly 3 digits.");
                } else {
                    break;
                }
            }

            String id = idLetters + "-" + idNumbers;

            // Remove product from map
            if (productMap.containsKey(id)) {
                Product removedProduct = productMap.remove(id);
                System.out.println(
                        "[OK] Removed product (" + id + " | " + removedProduct.getName() + " | "
                                + removedProduct.getCategory() + " | $" + removedProduct.getPrice() + " | "
                                + removedProduct.getQuantity()
                                + " units).");
            } else {
                System.out.println("[ERROR] Product ID '" + id
                        + "' cannot be found.");
            }

        } else if (option.equals("2")) {

            // Product name input (remove)
            System.out.print("Enter product name to remove: ");
            String nameSearch = scanner.nextLine().strip();

            if (nameSearch.isEmpty()) {
                System.out.println("[ERROR] Product name cannot be blank.");
                return;
            }

            // Loop to find ID name match
            String idSearch = null;
            for (Product p : productMap.values()) {
                if (p.getName().equalsIgnoreCase(nameSearch)) {
                    idSearch = p.getId();
                    break;
                }
            }

            if (idSearch != null) {
                Product removedProduct = productMap.remove(idSearch);
                System.out.println(
                        "[OK] Removed product (" + idSearch + "| " + removedProduct.getName() + " | "
                                + removedProduct.getCategory() + " | $" + removedProduct.getPrice() + " | "
                                + removedProduct.getQuantity()
                                + "units ).");
            } else {
                System.out.println("[ERROR] Product name '" + nameSearch
                        + "' cannot be found.");
            }

        } else {
            System.out.println("[ERROR] Please enter 1 or 2.");
        }
    }

    /**
     * Authors: Dean Tumabcao
     */
    public void clearInventory() {
        System.out.println("--- CLEAR INVENTORY ---");
        System.out.println("[WARNING] Clearing inventory cannot be undone.");
        System.out.print("Confirm remove all products? (y/n): ");
        String input = scanner.nextLine().strip().toLowerCase();
        if (input.equals("y")) {
            int stock = productMap.size();
            productMap.clear();
            System.out.println("[OK] Removed all " + stock + " products.");
        }
    }

    /**
     * Authors: Gregorio Pena, Dean Tumabcao
     */
    public void searchProduct() {
        System.out.println("--- SEARCH PRODUCT ---");
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().strip().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("[ERROR] Input cannot have numbers.");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("[ERROR] Input has to be exactly 4 letters.");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().strip();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("[ERROR] Input cannot have letters.");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("[ERROR] Input has to be exactly 3 digits.");
            } else {
                break;
            }
        }

        String id = idLetters + "-" + idNumbers;
        Product product = productMap.get(id);
        if (product != null) {
            System.out.println("[OK] Found product: (" + product.getId() + " | " + product.getName() + " | "
                    + product.getCategory() + " | $" + product.getPrice() + " | "
                    + product.getQuantity()
                    + " units).");
        } else {
            System.out.println("[ERROR] Product ID not found.");
        }
    }

    /**
     * Authors: Dean Tumabcao
     */
    public Product searchProduct(HashMap<String, Product> productMap) {
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().strip().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("[ERROR] Input cannot have numbers.");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("[ERROR] Input has to be exactly 4 letters.");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().strip();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("[ERROR] Input cannot have letters.");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("[ERROR] Input has to be exactly 3 digits.");
            } else {
                break;
            }
        }

        String id = idLetters + "-" + idNumbers;
        return productMap.get(id);
    }

    /**
     * Authors: Dean Tumabcao
     */
    public void printProduct(HashMap<String, Product> productMap, String id) {
        id = id.strip().toUpperCase();
        Product p = productMap.get(id);
        if (p != null) {
            System.out.println("Product (" + p.getId() + " | " + p.getName() + " | " + p.getCategory() + " | $"
                    + p.getPrice() + " | " + p.getQuantity() + " units");
        }
    }

    /**
     * Authors: Gregorio Pena
     */
    private Product replace(Product original, String category, int quantity) {
        Product updated = new Product(original.getId(), original.getName(), category, original.getPrice(), quantity);
        productMap.put(original.getId(), updated);
        return updated;
    }

    /**
     * Authors: Gregorio Pena, Dean Tumabcao
     */
    public void sellProduct() {
        System.out.println("--- SELL PRODUCT ---");
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().strip().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("[ERROR] Input cannot have numbers.");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("[ERROR] Input has to be exactly 4 letters.");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().strip();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("[ERROR] Input cannot have letters.");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("[ERROR] Input has to be exactly 3 digits.");
            } else {
                break;
            }
        }

        String id = idLetters + "-" + idNumbers;
        System.out.print("Enter product units to sell: ");
        int amount = Integer.parseInt(scanner.nextLine().strip());

        if (amount > 0) {
            Product product = productMap.get(id);
            if (product != null) {
                if (amount > product.getQuantity()) {
                    throw new IllegalArgumentException("Only " + product.getQuantity() + " unit(s) available.");
                }
                Product updatedProduct = replace(product, product.getCategory(), product.getQuantity() - amount);

                System.out
                        .println("[OK] Sold product (" + id + " | " + updatedProduct.getName() + " | "
                                + updatedProduct.getCategory()
                                + " | $" + updatedProduct.getPrice() + " | " + updatedProduct.getQuantity()
                                + " units | -" + amount + " units).");
            } else {
                System.out.println("[ERROR] Product ID '" + id + "' cannot be found.");
            }
        } else {
            System.out.println("[ERROR] Units cannot be negative.");
        }
    }

    /**
     * Authors: Jesse Hawkes
     */
    public void restockProduct() {
        System.out.println("--- RESTOCK PRODUCT ---");

        // Ask for product ID
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().strip().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("[ERROR] Input cannot have numbers.");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("[ERROR] Input has to be exactly 4 letters.");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().strip();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("[ERROR] Input cannot have letters.");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("[ERROR] Input cannot have symbols/spaces.");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("[ERROR] Input has to be exactly 3 digits.");
            } else {
                break;
            }
        }
        String id = idLetters + "-" + idNumbers;

        // Check if product exists
        Product product = productMap.get(id);

        if (product == null) {
            System.out.println("[ERROR] Product ID '" + id + "' cannot be found.");
            return;
        }

        // Ask for restock quantity
        int amount = 0;

        while (amount <= 0) {
            System.out.print("Enter quantity to restock: ");

            try {
                amount = Integer.parseInt(scanner.nextLine().strip());

                if (amount <= 0) {
                    System.out.println("[ERROR] Restock quantity must be greater than 0.");
                } else if ((long) product.getQuantity() + amount > Integer.MAX_VALUE) {
                    System.out.println("[ERROR] Restock quantity is too large.");
                    amount = 0;
                }

            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid whole number.");
                amount = 0;
            }
        }

        // Update product quantity
        product.setQuantity(product.getQuantity() + amount);

        System.out.println("[OK] Restocked product (" + id + " | " + product.getName() + " | " + product.getCategory()
                + " | $" + product.getPrice() + " | " + product.getQuantity()
                + " units | +" + amount + " units).");
    }

    /**
     * Authors: Jesse Hawkes
     */
    public void viewProducts() {
        System.out.println("--- INVENTORY PRODUCTS ---");

        // Store products that are currently in stock
        ArrayList<Product> products = new ArrayList<>();

        int totalUnits = 0;

        for (Product p : productMap.values()) {
            if (p.getQuantity() > 0) {
                products.add(p);
                totalUnits += p.getQuantity();
            }
        }

        // Check if inventory is empty
        if (products.isEmpty()) {
            System.out.println("No products currently in stock.");
            return;
        }

        // Sort products by ID
        Collections.sort(products, Comparator.comparing(Product::getId));

        // Display inventory summary
        System.out.println("Products currently in stock: " + products.size());
        System.out.println("Total units available: " + totalUnits);
        System.out.println();

        // Display products in pages of 10
        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) products.size() / pageSize);

        for (int i = 0; i < products.size(); i++) {

            // Display table header at the beginning of each page
            if (i % pageSize == 0) {
                int currentPage = (i / pageSize) + 1;

                System.out.println("Page " + currentPage + " of " + totalPages);
                System.out.printf("%-12s %-35s %-22s %-10s %-10s%n",
                        "Product ID", "Name", "Category", "Price", "Quantity");

                System.out.println(
                        "------------------------------------------------------------------------------------------");
            }

            Product p = products.get(i);

            System.out.printf("%-12s %-35s %-22s $%-9.2f %-10d%n",
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getPrice(),
                    p.getQuantity());

            // Pause after every 10 products
            if ((i + 1) % pageSize == 0 && i + 1 < products.size()) {
                System.out.println();
                System.out.print("Press Enter to view the next page (or Q to quit): ");

                String input = scanner.nextLine().strip();

                if (input.equalsIgnoreCase("q")) {
                    System.out.println("[INFO] Inventory display closed.");
                    return;
                }

                System.out.println();
            }
        }

        System.out.println();
        System.out.println("End of inventory.");
        System.out.println("Total products displayed: " + products.size());
    }

    /**
     * Authors: Gregorio Pena
     * Returns list of strings from line
     */
    private static List<String> parseRow(String line) {
        List<String> fields = new ArrayList<>();
        int index = 0;
        while (true) {
            StringBuilder field = new StringBuilder();
            if (index < line.length() && line.charAt(index) == '"') {
                index++;
                boolean closed = false;
                while (index < line.length()) {
                    char character = line.charAt(index++);
                    if (character == '"') {
                        if (index == line.length() || line.charAt(index) != '"') {
                            closed = true;
                            break;
                        }
                        index++;
                    }
                    field.append(character);
                }
                if (!closed || (index < line.length() && line.charAt(index) != '|')) {
                    throw new IllegalArgumentException("Malformed quoted BSV field.");
                }
            } else {
                while (index < line.length() && line.charAt(index) != '|') {
                    char character = line.charAt(index++);
                    if (character == '"') {
                        throw new IllegalArgumentException("Unexpected quotation mark in BSV field.");
                    }
                    field.append(character);
                }
            }
            fields.add(field.toString());
            if (index == line.length()) {
                return fields;
            }
            index++; // Skip the bar, including when the next field is empty.
        }
    }

    /**
     * Authors: Leyi Jing, Gregorio Pena, Dean Tumabcao
     */
    public void loadData(String pathStr) throws IOException {
        /**
         * create BufferedReader
         * while readline not null, read
         */
        HashMap<String, Product> loadedProducts = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(pathStr))) {// use BufferedReader over
                                                                                 // FileReader/PrintReader as
                                                                                 // handling bulk data

            int lineNumber = 0;
            for (String line; (line = reader.readLine()) != null;) {// read lines
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    continue;
                }
                try {
                    List<String> fields = parseRow(line);// get string values delimited by |
                    if (fields.size() != 5) {
                        throw new IllegalArgumentException("Expected five fields");
                    }
                    Product p = new Product(fields.get(1), fields.get(0), fields.get(2),
                            new BigDecimal(fields.get(3).strip()), Integer.parseInt(fields.get(4).strip()));
                    loadedProducts.put(fields.get(0), p);
                } catch (IllegalArgumentException error) {
                    throw new IOException("Line " + lineNumber + ": " + error.getMessage(), error);
                }
            }
        }
        productMap = loadedProducts;
        System.out.println("[OK] Loaded inventory file " + pathStr + " (" + productMap.size() + " products).");
    }

    /**
     * Authors: Leyi Jing, Dean Tumabcao
     */
    public void saveData(String pathStr) throws IOException {
        /**
         * create BufferedWriter
         * while readline not null, write
         */
        System.out.println("--- SAVE DATA ---");
        Path path = Path.of(pathStr);

        boolean save = false;
        if (Files.exists(path)) {
            System.out.print("Replace existing file? (y/n): ");
            String input = scanner.nextLine().strip().toLowerCase();
            if (input.equals("y")) {
                save = true;
            }
        } else {
            save = true;
        }

        if (save) {
            Path target = path.toAbsolutePath();
            Path directory = target.getParent();
            if (directory == null || !Files.isDirectory(directory)) {
                throw new IOException("Choose a save file inside an existing directory.");
            }
            if (Files.isDirectory(target)) {
                throw new IOException("Choose a file name. That path is a directory.");
            }
            Path temporary = Files.createTempFile(directory, "inventory-", ".tmp");
            try {
                try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                    for (Product product : productMap.values()) {
                        writer.write(product.getId() + "|" + product.getName() + "|"
                                + product.getCategory() + "|" + product.getPrice() + "|" + product.getQuantity());
                        writer.newLine();
                    }
                }
                try {
                    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException error) {
                    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
                }
                System.out
                        .println("[OK] Saved inventory as inventory file " + pathStr + ".");
            } finally {
                Files.deleteIfExists(temporary);
            }
        }
    }

    /**
     * Authors: Dean Tumabcao
     */
    public void changeProductCategory() {
        System.out.println("--- CHANGE PRODUCT CATEGORY ---");
        System.out.print("Enter admin password: ");
        String key = scanner.nextLine();
        if (key.equals(adminPassword)) {
            Product product = searchProduct(productMap);
            if (product != null) {
                System.out.println("Product '" + product.getName() + "' (" + product.getId() + ") belongs to category '"
                        + product.getCategory() + "'.");
                String category = "";
                while (true) {
                    System.out.print("Enter new product category: ");
                    String categoryInput = scanner.nextLine().strip();

                    if (categoryInput.matches(".*\\d.*")) {
                        System.out.println("[ERROR] Category cannot contain numbers.");
                    } else if (categoryInput.isEmpty()) {
                        System.out.println("[ERROR] Category cannot be blank.");
                    } else {
                        category = categoryInput.substring(0, 1).toUpperCase()
                                + categoryInput.substring(1).toLowerCase();
                        break;
                    }
                }
                product.setCategory(category);
                System.out
                        .println("[OK] Changed category of product (" + product.getId() + " | " + product.getName() + " | " + product.getCategory() + " | $" + product.getPrice() + " | "
                                + product.getQuantity()
                                + " units).");
            }
        } else {
            System.out.println("[INFO] Incorrect password.");
        }
    }
}
