/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.Scanner;

public class Inventory {
    public static void main(String[] args) {
        System.out.println("Inventory Management System".toUpperCase());
        System.out.println();

        Scanner scanner = new Scanner(System.in);// user input

        boolean running = true;
        while (running) {
            System.out.print("> ");// prompt command

            String command = scanner.nextLine().trim().toLowerCase();
            System.out.println();
            switch (command) {
                case "add":
                    System.out.println();
                    addProducts();
                    break;
                case "del":
                    deleteProducts();
                    break;
                case "find":
                    searchProducts();
                    break;
                case "sell":
                    sellProducts();
                    break;
                case "restock":
                    restockProducts();
                    break;
                case "view":
                    viewProducts();
                    break;
                case "cat":
                    changeCategory();
                    break;
                case "load":
                    load();
                    break;
                case "save":
                    save();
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

    // add products
    public static void addProducts() {

    }

    // delete products
    public static void deleteProducts() {

    }

    // search products
    public static void searchProducts() {

    }

    // sell products
    public static void sellProducts() {

    }

    // restock products
    public static void restockProducts() {

    }

    // view products
    public static void viewProducts() {

    }

    // load file
    public static void load() {

    }

    // save file
    public static void save() {

    }

    // change category
    public static void changeCategory() {

    }
}