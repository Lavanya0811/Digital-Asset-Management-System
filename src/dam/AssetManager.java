package dam;

import com.mongodb.client.*;
import com.mongodb.client.gridfs.*;
import com.mongodb.client.gridfs.model.*;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.awt.Desktop;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class AssetManager {

    private final MongoCollection<Document> collection;
    private final GridFSBucket gridFSBucket;

    // Colors for console
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";

    private final Scanner scanner;
    private final String username;

    public AssetManager(Scanner scanner, String username) {
        this.collection = MongoDBConnection.getCollection("assets");
        this.gridFSBucket = MongoDBConnection.getGridFSBucket();
        this.scanner = scanner;
        this.username = username;
    }

    private String getAssetType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".mpeg") || lower.endsWith(".mpeasy") || lower.endsWith(".m4a"))
            return "audio";
        if (lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".avi"))
            return "video";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".gif"))
            return "image";
        if (lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx") || lower.endsWith(".txt") || lower.endsWith(".xls") || lower.endsWith(".xlsx"))
            return "document";
        return "other";
    }

    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        return sdf.format(date);
    }

    private void displayAsset(Document doc) {
        System.out.println(CYAN + "ID: " + doc.getObjectId("_id") + RESET);
        System.out.println(YELLOW + "Name: " + doc.getString("name") + RESET);
        System.out.println("Type: " + doc.getString("type"));
        System.out.println("Tags: " + doc.get("tags"));
        System.out.println("Upload Date: " + formatDate(doc.getDate("uploadDate")));
        System.out.println("---------------------------------");
    }

    public void uploadAsset() {
        try {
            System.out.print("Enter the file path to upload: ");
            String filePath = scanner.nextLine().trim();
            filePath = filePath.replace("\"", "").replace("'", ""); // remove quotes

            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println(RED + "File does not exist!" + RESET);
                return;
            }

            String fileName = file.getName();

            // Check if already exists in GridFS
            GridFSFindIterable existing = gridFSBucket.find(new Document("filename", fileName));
            if (existing.first() != null) {
                System.out.println(YELLOW + "File already exists in GridFS, skipping copy." + RESET);
            } else {
                try (InputStream in = new FileInputStream(file)) {
                    GridFSUploadOptions options = new GridFSUploadOptions().chunkSizeBytes(358400);
                    gridFSBucket.uploadFromStream(fileName, in, options);
                }
            }

            System.out.print("Enter tags (comma separated, optional): ");
            String tagsInput = scanner.nextLine().trim();
            List<String> tags = new ArrayList<>();
            if (!tagsInput.isEmpty()) {
                tags = Arrays.stream(tagsInput.split(","))
                        .map(String::trim).filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            }

            String type = getAssetType(fileName);

            Document doc = new Document("name", fileName)
                    .append("type", type)
                    .append("tags", tags)
                    .append("uploadDate", new Date());

            collection.insertOne(doc);

            System.out.println(GREEN + "Asset uploaded successfully!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "Error uploading asset: " + e.getMessage() + RESET);
        }
    }

    public void viewAllAssets() {
        try {
            List<String> typesOrder = Arrays.asList("image", "audio", "video", "document", "other");
            for (String type : typesOrder) {
                List<Document> docs = collection.find(new Document("type", type)).into(new ArrayList<>());
                if (!docs.isEmpty()) {
                    System.out.println("\n--- " + type.substring(0,1).toUpperCase() + type.substring(1) + " Assets ---");
                    for (Document doc : docs) {
                        displayAsset(doc);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(RED + "Error viewing assets: " + e.getMessage() + RESET);
        }
    }

    public void searchAsset() {
        try {
            System.out.println("Choose asset type:");
            System.out.println("1. Video");
            System.out.println("2. Audio");
            System.out.println("3. Image");
            System.out.println("4. Document");
            System.out.println("5. All");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();
            List<Document> docs = new ArrayList<>();
            switch (choice) {
                case "1" -> docs = collection.find(new Document("type", "video")).into(new ArrayList<>());
                case "2" -> docs = collection.find(new Document("type", "audio")).into(new ArrayList<>());
                case "3" -> docs = collection.find(new Document("type", "image")).into(new ArrayList<>());
                case "4" -> docs = collection.find(new Document("type", "document")).into(new ArrayList<>());
                case "5" -> docs = collection.find().into(new ArrayList<>());
                default -> { System.out.println(RED + "Invalid choice!" + RESET); return; }
            }

            if (docs.isEmpty()) {
                System.out.println(RED + "No assets found!" + RESET);
                return;
            }

            for (int i = 0; i < docs.size(); i++) {
                Document doc = docs.get(i);
                System.out.println((i+1) + ". " + doc.getString("name") + " [Tags: " + doc.get("tags") + "]");
            }

            System.out.print("Select asset number to open (or press Enter to skip): ");
            String numInput = scanner.nextLine().trim();
            if (!numInput.isEmpty()) {
                try {
                    int num = Integer.parseInt(numInput);
                    if (num >= 1 && num <= docs.size()) {
                        Document selected = docs.get(num-1);
                        openAsset(selected.getString("name"));
                    } else {
                        System.out.println(RED + "Invalid number!" + RESET);
                    }
                } catch (NumberFormatException e) {
                    System.out.println(RED + "Invalid input!" + RESET);
                }
            }

        } catch (Exception e) {
            System.out.println(RED + "Error searching assets: " + e.getMessage() + RESET);
        }
    }

    private void openAsset(String fileName) {
        try {
            GridFSFile file = gridFSBucket.find(new Document("filename", fileName)).first();
            if (file == null) {
                System.out.println(RED + "File not found in GridFS!" + RESET);
                return;
            }

            Path tempFile = Files.createTempFile("dam_", "_" + fileName);
            try (OutputStream os = Files.newOutputStream(tempFile)) {
                gridFSBucket.downloadToStream(file.getObjectId(), os);
            }

            Desktop.getDesktop().open(tempFile.toFile());
        } catch (IOException e) {
            System.out.println(RED + "Cannot open file: " + e.getMessage() + RESET);
        }
    }

    public void updateAssetMetadata() {
        try {
            List<Document> docs = collection.find().into(new ArrayList<>());
            if (docs.isEmpty()) { System.out.println(RED + "No assets to update!" + RESET); return; }

            for (int i = 0; i < docs.size(); i++) {
                Document doc = docs.get(i);
                System.out.println((i+1) + ". " + doc.getString("name") + " [Tags: " + doc.get("tags") + "]");
            }

            System.out.print("Select asset number to update: ");
            String numInput = scanner.nextLine().trim();
            if (numInput.isEmpty()) { System.out.println(YELLOW + "No changes made." + RESET); return; }

            int num = Integer.parseInt(numInput);
            if (num < 1 || num > docs.size()) { System.out.println(RED + "Invalid number!" + RESET); return; }

            Document selected = docs.get(num-1);

            System.out.print("Enter new tags (comma separated, leave empty to keep): ");
            String tagsInput = scanner.nextLine().trim();
            if (!tagsInput.isEmpty()) {
                List<String> newTags = Arrays.stream(tagsInput.split(","))
                        .map(String::trim).collect(Collectors.toList());
                collection.updateOne(new Document("_id", selected.getObjectId("_id")),
                        new Document("$set", new Document("tags", newTags)));
                System.out.println(GREEN + "Tags updated successfully!" + RESET);
            } else {
                System.out.println(YELLOW + "No changes made." + RESET);
            }

        } catch (Exception e) {
            System.out.println(RED + "Error updating asset: " + e.getMessage() + RESET);
        }
    }

    public void deleteAsset() {
        try {
            List<Document> docs = collection.find().into(new ArrayList<>());
            if (docs.isEmpty()) { System.out.println(RED + "No assets to delete!" + RESET); return; }

            for (int i = 0; i < docs.size(); i++) {
                Document doc = docs.get(i);
                System.out.println((i+1) + ". " + doc.getString("name") + " [Tags: " + doc.get("tags") + "]");
            }

            System.out.print("Select asset number to delete: ");
            String numInput = scanner.nextLine().trim();
            if (numInput.isEmpty()) { System.out.println(YELLOW + "Delete cancelled." + RESET); return; }

            int num = Integer.parseInt(numInput);
            if (num < 1 || num > docs.size()) { System.out.println(RED + "Invalid number!" + RESET); return; }

            Document selected = docs.get(num-1);
            System.out.print(YELLOW + "Are you sure you want to delete '" + selected.getString("name") + "'? (y/n): " + RESET);
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (!confirm.equals("y")) { System.out.println(YELLOW + "Delete cancelled." + RESET); return; }

            // Remove from GridFS
            GridFSFile file = gridFSBucket.find(new Document("filename", selected.getString("name"))).first();
            if (file != null) {
                gridFSBucket.delete(file.getObjectId());
            }

            // Remove metadata
            collection.deleteOne(new Document("_id", selected.getObjectId("_id")));
            System.out.println(GREEN + "Asset deleted successfully!" + RESET);

        } catch (Exception e) {
            System.out.println(RED + "Error deleting asset: " + e.getMessage() + RESET);
        }
    }
}
