/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.io.File;
import java.util.HashMap;
import java.util.Scanner;

public class Inventory<T> {
    private static Scanner scanner = new Scanner(System.in);// user input

    private static HashMap<String, Product> productMap = new HashMap<>(); // Hashmap for products
    private static Inventory<Product> inventory = new Inventory<>();
    private String password = "codingrocks";

    /**
     * Authors: Dean Tumabcao
     */
    public static void main(String[] args) {
        System.out.println("INVENTORY MANAGEMENT SYSTEM");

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
                    inventory.searchProduct(productMap);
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
                    inventory.changeProductCategory(productMap);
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

        System.out
                .println("Successfully added to inventory item '" + name + "' (" + id + ") of quantity " + quantity
                        + ".");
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
        System.out.println("SEARCH PRODUCT: ");
        System.out.print("Enter product ID to search (ex. OFFC-017): ");
        String id = scanner.nextLine().trim().toUpperCase();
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
        System.out.print("Enter product ID to search (ex. OFFC-017): ");
        String id = scanner.nextLine().trim().toUpperCase();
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

    }

    /**
     * Authors: Jesse Hawkes
     */
    public void viewProducts() {

    }

    /**
     * Authors: Leyi Jing, Dean Tumabcao
     */
    public void loadData() {

    }

    /**
     * Authors: Leyi Jing, Dean Tumabcao
     */
    public void saveData() {
        File f = new File("inventory.txt");
    }

    /**
     * Authors: Dean Tumabcao
     */
    public void changeProductCategory(HashMap<String, Product> productMap) {
        System.out.print("Enter admin password: ");
        String key = scanner.nextLine();
        if (key.equals(password)) {
            System.out.println("CHANGE PRODUCT CATEGORY: ");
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
