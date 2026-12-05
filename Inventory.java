/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.Scanner;

public class Inventory<T> {
    private static Scanner scanner = new Scanner(System.in);// user input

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
                case "del":
                    inventory.deleteProduct();
                    break;
                case "find":
                    inventory.searchProduct();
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
                    inventory.changeProductCategory(inventory);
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
                            del\tDelete product from inventory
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
     * Authors:
     */
    public void addProduct() {

    }

    /**
     * Authors:
     */
    public void deleteProduct() {

    }

    /**
     * Authors:
     */
    public Product searchProduct() {
        return new Product();
    }

    /**
     * Authors:
     */
    public void sellProduct() {

    }

    /**
     * Authors:
     */
    public void restockProduct() {

    }

    /**
     * Authors:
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
     * Authors: Dean
     */
    public void changeProductCategory(Inventory<Product> inventory) {
        System.out.print("Enter admin password: ");
        String key = scanner.nextLine();
        if (key.equals(password)) {
            try {
                Product product = inventory.searchProduct();
                System.out.print("Enter new product category: ");
                String category = scanner.nextLine().trim().toLowerCase();
                product.setCategory(category);
            } catch (NumberFormatException e) {
                System.out.println("Error: Product ID not found. " + e.getMessage());
            }
        }
    }
}