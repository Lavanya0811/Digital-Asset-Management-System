package dam;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String username = sc.nextLine().trim();
        System.out.println("Welcome " + username + "!");

        AssetManager assetManager = new AssetManager(sc, username);

        while (true) {
            System.out.println("\nDigital Asset Management System");
            System.out.println("1. Upload Asset");
            System.out.println("2. View All Assets");
            System.out.println("3. Search Asset");
            System.out.println("4. Update Asset Metadata");
            System.out.println("5. Delete Asset");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> assetManager.uploadAsset();
                case "2" -> assetManager.viewAllAssets();
                case "3" -> assetManager.searchAsset();
                case "4" -> assetManager.updateAssetMetadata();
                case "5" -> assetManager.deleteAsset();
                case "6" -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
