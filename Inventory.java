/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.nio.file.Path;

public class Inventory<T> {
    private static Scanner scanner = new Scanner(System.in);// user input

    private HashMap<String, Product> productMap = new HashMap<>(); // Hashmap for products
    private String password = "codingrocks";

    /**
     * Authors: Dean Tumabcao
     */
    public static void main(String[] args) {
        System.out.println("INVENTORY MANAGEMENT SYSTEM");

        Inventory<Product> inventory = new Inventory<>();
        try {
            inventory.loadData();
            System.out.println("Successfully loaded data file 'inventory.txt'");
        } catch (IOException e) {
            System.out.println("Error: Failed to load data file 'inventory.txt': " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.print("Enter command: ");// prompt command

            String command = scanner.nextLine().trim().toLowerCase();
            switch (command) {
                case "add":
                    System.out.println();
                    inventory.addProduct();
                    break;
                case "remove":
                    System.out.println();
                    inventory.removeProduct();
                    break;
                case "search":
                    System.out.println();
                    inventory.searchProduct(inventory.productMap);
                    break;
                case "sell":
                    System.out.println();
                    inventory.sellProduct();
                    break;
                case "restock":
                    System.out.println();
                    inventory.restockProduct();
                    break;
                case "view":
                    System.out.println();
                    inventory.viewProducts();
                    break;
                case "cat":
                    System.out.println();
                    inventory.changeProductCategory(inventory.productMap);
                    break;
                case "save":
                    System.out.println();
                    inventory.saveData();
                    break;
                case "help":
                    System.out.println("""
                            Commands:
                            view\tView product of inventory
                            add\tAdd product to inventory
                            remove\tRemoves product from inventory
                            search\tSearch for product in inventory
                            sell\tSell product from inventory
                            restock\tRestock product of inventory
                            cat\tChange product category
                            exit\tExit program
                            """);
                    break;
                case "exit":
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
        System.out.println("PROGRAM EXIT");
        scanner.close();
    }

    /**
     * Authors: Kristy Thai
     */
    public void addProduct() {
        System.out.println("ADD PRODUCT: ");

        // Product name input (add)
        System.out.print("Enter Product Name: ");
        String nameInput = scanner.nextLine().trim();
        if (nameInput.isEmpty()) {
            System.out.println("Error: Product name cannot be blank");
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
        name = name.trim();

        // Product 4-letter code input (add)
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().trim().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("Error: Input cannot have numbers");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("Error: Input has to be exactly 4 letters");
            } else {
                break;
            }
        }

        // Product 3-digit code input (add)
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().trim();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("Error: Input cannot have letters");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("Error: Input has to be exactly 3 digits");
            } else {
                break;
            }
        }

        // Finalized ID (LETTER-DIGIT)
        String id = idLetters + "-" + idNumbers;

        // Inventory ID check
        if (productMap.containsKey(id)) {
            System.out.println("Error: Product ID '" + id
                    + "' is already in inventory");
            return;
        }

        // Product category input
        String category = "";
        while (true) {
            System.out.print("Enter Category: ");
            String categoryInput = scanner.nextLine().trim();

            if (categoryInput.matches(".*\\d.*")) {
                System.out.println("Error: Category cannot contain numbers");
            } else if (categoryInput.isEmpty()) {
                System.out.println("Error: Category cannot be blank");
            } else {
                category = categoryInput.substring(0, 1).toUpperCase()
                        + categoryInput.substring(1).toLowerCase();
                break;
            }
        }

        // Product price input
        BigDecimal price = BigDecimal.valueOf(-1);
        while (price.compareTo(BigDecimal.ZERO) < 0) {
            System.out.print("Enter Price: $");
            try {
                price = new BigDecimal(scanner.nextLine().trim());
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Error: Price cannot be negative");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Input can only contain numbers");
                price = BigDecimal.valueOf(-1);
            }
        }

        // Product quantity input
        int quantity = -1;
        while (quantity < 0) {
            System.out.print("Enter Quantity in Stock: ");
            try {
                quantity = Integer.parseInt(scanner.nextLine().trim());
                if (quantity < 0) {
                    System.out.println("Error: Quantity cannot be negative.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Input can only contain numbers");
                quantity = -1;
            }
        }

        // Save product to hashmap
        Product newProduct = new Product(name, id, category, price, quantity);
        productMap.put(id, newProduct);

        System.out
                .println("Successfully added to inventory product '" + name + "' (" + id + ") of quantity " + quantity);
    }

    /**
     * Authors: Kristy Thai
     */
    public void removeProduct() {
        System.out.println("REMOVE PRODUCT: ");
        System.out.println("1. Remove by Product ID");
        System.out.println("2. Remove by Product Name");
        System.out.print("Option: ");

        String option = scanner.nextLine().trim();

        if (option.equals("1")) {

            // Product 4-letter code input (remove)
            String idLetters = "";
            while (true) {
                System.out.print("Enter ID 4-letter code (ex. OFFC): ");
                idLetters = scanner.nextLine().trim().toUpperCase();

                if (idLetters.matches(".*\\d.*")) {
                    System.out.println("Error: Input cannot have numbers");
                } else if (idLetters.matches(".*[^A-Z].*")) {
                    System.out.println("Error: Input cannot have symbols/spaces");
                } else if (!idLetters.matches("^[A-Z]{4}$")) {
                    System.out.println("Error: Input has to be exactly 4 letters");
                } else {
                    break;
                }
            }

            // Product 3-digit code input (remove)
            String idNumbers = "";
            while (true) {
                System.out.print("Enter ID 3-digit code (ex. 017): ");
                idNumbers = scanner.nextLine().trim();

                if (idNumbers.matches(".*[a-zA-Z].*")) {
                    System.out.println("Error: Input cannot have letters");
                } else if (idNumbers.matches(".*[^0-9].*")) {
                    System.out.println("Error: Input cannot have symbols/spaces");
                } else if (!idNumbers.matches("^\\d{3}$")) {
                    System.out.println("Error: Input has to be exactly 3 digits");
                } else {
                    break;
                }
            }

            String id = idLetters + "-" + idNumbers;

            // Remove product from map
            if (productMap.containsKey(id)) {
                Product removedProduct = productMap.remove(id);
                System.out.println(
                        "Successfully removed product '" + removedProduct.getName() + "' (" + id + ") from inventory");
            } else {
                System.out.println("Error: Product ID '" + id
                        + "' cannot be found");
            }

        } else if (option.equals("2")) {

            // Product name input (remove)
            System.out.print("Enter product name to remove: ");
            String nameSearch = scanner.nextLine().trim();

            if (nameSearch.isEmpty()) {
                System.out.println("Error: Product name cannot be blank");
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
                productMap.remove(idSearch);
                System.out
                        .println("Successfully removed product '" + nameSearch + "' (" + idSearch + ") from inventory");
            } else {
                System.out.println("Error: Product name '" + nameSearch
                        + "' cannot be found");
            }

        } else {
            System.out.println("Error: Please enter 1 or 2");
        }
    }

    /**
     * Authors: Gregorio Pena, Dean Tumabcao
     */
    public void searchProduct(HashMap<String, Product> productMap) {
        System.out.println("SEARCH PRODUCT: ");
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().trim().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("Error: Input cannot have numbers");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("Error: Input has to be exactly 4 letters");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().trim();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("Error: Input cannot have letters");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("Error: Input has to be exactly 3 digits");
            } else {
                break;
            }
        }

        String id = idLetters + "-" + idNumbers;
        Product p = productMap.get(id);
        if (p != null) {
            System.out.println("Product: " + p.getId() + " | " + p.getName() + " | " + p.getCategory() + " | "
                    + p.getPrice() + " | " + p.getQuantity());
        }
    }

    /**
     * Authors: Gregorio Pena, Dean Tumabcao
     */
    public void searchProduct(HashMap<String, Product> productMap, String id) {
        id = id.trim().toUpperCase();
        Product p = productMap.get(id);
        if (p != null) {
            System.out.println("Product: " + p.getId() + " | " + p.getName() + " | " + p.getCategory() + " | "
                    + p.getPrice() + " | " + p.getQuantity());
        }
    }

    /**
     * Authors: Gregorio Pena, Dean Tumabcao
     */
    public Product findProduct(HashMap<String, Product> productMap) {
        System.out.println("SEARCH PRODUCT: ");
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().trim().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("Error: Input cannot have numbers");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("Error: Input has to be exactly 4 letters");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().trim();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("Error: Input cannot have letters");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("Error: Input has to be exactly 3 digits");
            } else {
                break;
            }
        }

        String id = idLetters + "-" + idNumbers;
        return productMap.get(id);
    }

    /**
     * Authors: Gregorio Pena
     */
    public void sellProduct() {

    }

    /**
     * Authors: Jesse Hawkes
     */
    public void restockProduct() {
        System.out.println("RESTOCK PRODUCT:");

        // Ask for product ID
        String idLetters = "";
        while (true) {
            System.out.print("Enter ID 4-letter code (ex. OFFC): ");
            idLetters = scanner.nextLine().trim().toUpperCase();

            if (idLetters.matches(".*\\d.*")) {
                System.out.println("Error: Input cannot have numbers");
            } else if (idLetters.matches(".*[^A-Z].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idLetters.matches("^[A-Z]{4}$")) {
                System.out.println("Error: Input has to be exactly 4 letters");
            } else {
                break;
            }
        }
        String idNumbers = "";
        while (true) {
            System.out.print("Enter ID 3-digit code (ex. 017): ");
            idNumbers = scanner.nextLine().trim();

            if (idNumbers.matches(".*[a-zA-Z].*")) {
                System.out.println("Error: Input cannot have letters");
            } else if (idNumbers.matches(".*[^0-9].*")) {
                System.out.println("Error: Input cannot have symbols/spaces");
            } else if (!idNumbers.matches("^\\d{3}$")) {
                System.out.println("Error: Input has to be exactly 3 digits");
            } else {
                break;
            }
        }
        String id = idLetters + "-" + idNumbers;

        // Check if product exists
        Product product = productMap.get(id);

        if (product == null) {
            System.out.println("Error: Product ID '" + id + "' cannot be found.");
            return;
        }

        // Ask for restock quantity
        int amount = 0;

        while (amount <= 0) {
            System.out.print("Enter quantity to restock: ");

            try {
                amount = Integer.parseInt(scanner.nextLine().trim());

                if (amount <= 0) {
                    System.out.println("Error: Restock quantity must be greater than 0.");
                } else if ((long) product.getQuantity() + amount > Integer.MAX_VALUE) {
                    System.out.println("Error: Restock quantity is too large.");
                    amount = 0;
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid whole number.");
                amount = 0;
            }
        }

        // Update product quantity
        product.setQuantity(product.getQuantity() + amount);

        System.out.println("Successfully restocked '" + product.getName() + "'.");
        System.out.println("Quantity added: " + amount);
        System.out.println("Updated stock: " + product.getQuantity());
    }

    /**
     * Authors: Jesse Hawkes
     */
    public void viewProducts() {
        System.out.println("INVENTORY PRODUCTS:");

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

                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("q")) {
                    System.out.println("Inventory display closed.");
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
                    throw new IllegalArgumentException("Malformed quoted CSV field.");
                }
            } else {
                while (index < line.length() && line.charAt(index) != '|') {
                    char character = line.charAt(index++);
                    if (character == '"') {
                        throw new IllegalArgumentException("Unexpected quotation mark in CSV field.");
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
    public void loadData() throws IOException {
        /**
         * create BufferedReader
         * while readline not null, read
         */
        Inventory<Product> loaded = new Inventory<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of("inventory.txt"))) {// use BufferedReader over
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
                    List<String> fields = parseRow(line);// get string values
                    if (fields.size() != 5) {
                        throw new IllegalArgumentException("Expected five CSV fields.");
                    }
                    if (loaded.productMap.containsKey(fields.get(1))) {
                        loaded.productMap.put(fields.get(1), new Product(fields.get(1), fields.get(0), fields.get(2),
                                new BigDecimal(fields.get(3).strip()), Integer.parseInt(fields.get(4).strip())));
                    }
                } catch (IllegalArgumentException error) {
                    throw new IOException("Line " + lineNumber + ": " + error.getMessage(), error);
                }
            }
        }
        productMap = loaded.productMap;
        System.out.println(productMap);
    }

    /**
     * Authors: Leyi Jing, Dean Tumabcao
     */
    public void saveData() {
        /**
         * create BufferedWriter
         * while readline not null, write
         */
    }

    /**
     * Authors: Dean Tumabcao
     */
    public void changeProductCategory(HashMap<String, Product> productMap) {
        System.out.println("CHANGE PRODUCT CATEGORY: ");
        System.out.print("Enter admin password: ");
        String key = scanner.nextLine();
        if (key.equals(password)) {
            Product p = findProduct(productMap);
            if (p != null) {
                System.out.println("Product '" + p.getName() + "' (" + p.getId() + ") belongs to category '"
                        + p.getCategory() + "'.");
                String category = "";
                while (true) {
                    System.out.print("Enter new product Category: ");
                    String categoryInput = scanner.nextLine().trim();

                    if (categoryInput.matches(".*\\d.*")) {
                        System.out.println("Error: Category cannot contain numbers");
                    } else if (categoryInput.isEmpty()) {
                        System.out.println("Error: Category cannot be blank");
                    } else {
                        category = categoryInput.substring(0, 1).toUpperCase()
                                + categoryInput.substring(1).toLowerCase();
                        break;
                    }
                }
                p.setCategory(category);
                searchProduct(productMap, p.getId());
            }
        } else {
            System.out.println("Wrong password.");
        }
    }
}
