import java.io.*;
import java.nio.file.*;

/**
 * Simple fail-safe file reader demonstrating defensive programming
 */
public class SafeFileReader {
    
    private static final String DEFAULT_CONTENT = "# Default configuration loaded";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    
    /**
     * Safely reads a file with fallback to default content
     * 
     * @param filePath Path to the file to read
     * @return File content or default content if reading fails
     */
    public static String readFileSafely(String filePath) {
        // Input validation
        if (filePath == null || filePath.trim().isEmpty()) {
            System.err.println("Invalid file path provided");
            return DEFAULT_CONTENT;
        }
        
        try {
            Path path = Paths.get(filePath).normalize();
            
            // Basic security check - prevent path traversal
            if (path.toString().contains("..")) {
                throw new SecurityException("Path traversal detected");
            }
            
            // File validation
            if (!Files.exists(path)) {
                throw new FileNotFoundException("File not found: " + filePath);
            }
            
            if (!Files.isReadable(path)) {
                throw new IOException("File not readable: " + filePath);
            }
            
            // Size check to prevent memory issues
            long size = Files.size(path);
            if (size > MAX_FILE_SIZE) {
                throw new IOException("File too large: " + size + " bytes");
            }
            
            // Read file safely
            return Files.readString(path);
            
        } catch (Exception e) {
            System.err.println("Failed to read file '" + filePath + "': " + e.getMessage());
            return DEFAULT_CONTENT;
        }
    }
    
    /**
     * Demo showing fail-safe behavior
     */
    public static void main(String[] args) {
        // Test with valid file (create temporary file)
        try {
            Path tempFile = Files.createTempFile("test", ".txt");
            Files.writeString(tempFile, "Hello, World!\nThis is a test file.");
            
            String content1 = readFileSafely(tempFile.toString());
            System.out.println("Valid file content:\n" + content1);
            
            Files.delete(tempFile);
        } catch (IOException e) {
            System.err.println("Could not create test file");
        }
        
        System.out.println("\n" + "=".repeat(40) + "\n");
        
        // Test with non-existent file - should fail safely
        String content2 = readFileSafely("nonexistent.txt");
        System.out.println("Non-existent file result:\n" + content2);
        
        System.out.println("\n" + "=".repeat(40) + "\n");
        
        // Test with null input - should fail safely
        String content3 = readFileSafely(null);
        System.out.println("Null input result:\n" + content3);
        
        System.out.println("\n" + "=".repeat(40) + "\n");
        
        // Test with path traversal attempt - should fail safely
        String content4 = readFileSafely("../../../etc/passwd");
        System.out.println("Path traversal attempt result:\n" + content4);
    }
}