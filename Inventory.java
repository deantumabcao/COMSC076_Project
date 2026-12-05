/* 
Author: Kristy Thai, Gregorio Pena, Jesse Hawkes, Leyi Jing, Dean Tumabcao
Course: COMSC76
Creation Date: 12/1/2026
*/

import java.util.Scanner;

public class Inventory {
    private static Scanner scanner = new Scanner(System.in);// user input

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
                    addProduct();
                    break;
                case "del":
                    deleteProduct();
                    break;
                case "find":
                    searchProduct();
                    break;
                case "sell":
                    sellProduct();
                    break;
                case "restock":
                    restockProduct();
                    break;
                case "view":
                    viewProducts();
                    break;
                case "cat":
                    changeProductCategory();
                    break;
                case "load":
                    loadData();
                    break;
                case "save":
                    saveData();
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
    public static void addProduct() {

    }

    /**
     * Authors:
     */
    public static void deleteProduct() {

    }

    /**
     * Authors:
     */
    public static void searchProduct() {

    }

    /**
     * Authors:
     */
    public static void sellProduct() {

    }

    /**
     * Authors:
     */
    public static void restockProduct() {

    }

    /**
     * Authors:
     */
    public static void viewProducts() {

    }

    /**
     * Authors:
     */
    public static void loadData() {

    }

    /**
     * Authors:
     */
    public static void saveData() {

    }

    /**
     * Authors: Dean
     */
    public static void changeProductCategory() {
        System.out.print("Enter product ID: ");
        String id=scanner.nextLine();
        try{
            int id2 = Integer.parseInt(id);
            //Product product = getProduct(id2);
            System.out.print("Enter new product category: ");
            String category=scanner.nextLine().trim().toLowerCase();
            //product.setCategory(category);
        }catch(NumberFormatException e){
            System.out.println("Error: Product ID not found. "+e.getMessage());
        }
    }
}