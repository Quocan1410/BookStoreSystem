package Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ImageUtils {
    private static final String BASE_DIRECTORY = "src/img/";
    private static final String USER_IMAGES_DIR = BASE_DIRECTORY + "users/";
    private static final String BOOK_IMAGES_DIR = BASE_DIRECTORY + "books/";
    
    static {
        createDirectories();
    }
    
    private static void createDirectories() {
        try {
            Files.createDirectories(Paths.get(USER_IMAGES_DIR));
            Files.createDirectories(Paths.get(BOOK_IMAGES_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String saveBookImage(File sourceFile, Integer bookId) {
        String fileName = "book_" + bookId + getFileExtension(sourceFile.getName());
        return saveImage(sourceFile, BOOK_IMAGES_DIR, fileName);
    }

    public static String saveUserImage(File sourceFile, String username) {
        String fileName = "user_" + username + getFileExtension(sourceFile.getName());
        return saveImage(sourceFile, USER_IMAGES_DIR, fileName);
    }

    private static String saveImage(File sourceFile, String directory, String fileName) {
        try {
            Path targetPath = Paths.get(directory + fileName);
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : ".jpg";
    }
    
    public static String getImageUrl(String imagePath) {
        if (imagePath == null) return null;
        return new File(imagePath).toURI().toString();
    }

    public static void deleteImage(String imagePath) {
        if (imagePath != null) {
            try {
                Files.deleteIfExists(Paths.get(imagePath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}