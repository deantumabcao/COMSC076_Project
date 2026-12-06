/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.HashMap;
import java.util.Scanner;

public class Inventory<T> {
    private static Scanner scanner = new Scanner(System.in);// user input

    private static HashMap<String, Product> productMap = new HashMap<>(); // Hashmap for products
    private static Inventory<Product> inventory = new Inventory<>();
    private String password = "codingrocks";

    public static void main(String[] args) {
        System.out.println("Inventory Management System".toUpperCase());
        System.out.println();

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
                    inventory.removeProduct();
                    break;
                case "find":
                    inventory.searchProduct(productMap);
                    break;
                case "sell":
                    inventory.sellProduct();
                    break;
                case "restock":
                    inventory.restockProduct();
                    break;
                case "view":
                    inventory.viewProducts();
                    break;
                case "cat":
                    inventory.changeProductCategory(productMap);
                    break;
                case "load":
                    inventory.loadData();
                    break;
                case "save":
                    inventory.saveData();
                    break;
                case "help":
                    System.out.println("""
                            Commands:
                            view\tView product of inventory
                            add\tAdd product to inventory
                            remove\tRemoves product from inventory
                            find\tSearch for product in inventory
                            sell\tSell product from inventory
                            restock\tRestock product of inventory
                            cat\tChange product category
                            exit\tExit program
                            """);
                    break;
                case "exit":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown command: '" + command + "'. Try help for commands.");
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
        double price = -1;
        while (price < 0) {
            System.out.print("Enter Price: $");
            try {
                price = Double.parseDouble(scanner.nextLine().trim());
                if (price < 0) {
                    System.out.println("Error: Price cannot be negative");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Input can only contain numbers");
                price = -1;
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

        System.out.println("Item '" + name + "' successfully added to inventory");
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
                System.out.println("Product '" + removedProduct.getName()
                        + "' has successfully been removed");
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
                System.out.println("Product '" + nameSearch
                        + "' has successfully been removed");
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
        System.out.print("Enter product ID to search in format '####-###': ");
        String id = scanner.nextLine().trim().toUpperCase();
        Product p = productMap.get(id);
        System.out.println("Product: " + p.getId() + " | " + p.getName() + " | " + p.getCategory() + " | "
                + p.getPrice() + " | " + p.getQuantity());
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

    }

    /**
     * Authors: Jesse Hawkes
     */
    public void viewProducts() {

    }

    /**
     * Authors:
     */
    public void loadData() {

    }

    /**
     * Authors:
     */
    public void saveData() {

    }

    /**
     * Authors: Dean Tumabcao
     */
    public void changeProductCategory(HashMap<String, Product> productMap) {
        System.out.print("Enter admin password: ");
        String key = scanner.nextLine();
        if (key.equals(password)) {
            try {
                System.out.print("Enter product ID to search: ");
                String id = scanner.nextLine().trim();
                Product product = productMap.get(id);
                System.out.print("Enter new product category: ");
                String category = scanner.nextLine().trim().toLowerCase();
                product.setCategory(category);
            } catch (NumberFormatException e) {
                System.out.println("Error: Product ID not found. " + e.getMessage());
            }
        }
    }
}
