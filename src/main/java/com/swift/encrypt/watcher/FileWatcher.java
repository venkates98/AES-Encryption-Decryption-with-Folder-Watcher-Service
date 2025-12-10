package com.swift.encrypt.watcher;

import com.swift.encrypt.crypto.AESGCM;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.file.*;

@Component("swiftFileWatcher")
public class FileWatcher {

    @Value("${input.folder}")
    private String inputFolder;

    @Value("${output.folder}")
    private String outputFolder;

    @Value("${decrypt.folder}")
    private String decryptFolder;

    @Value("${encrypt.key}")
    private String secretKey;

    private final AESGCM aesgcm = new AESGCM();

    public FileWatcher() {
        System.out.println("\n🔧🔧🔧 FileWatcher constructor called - Component is being created! 🔧🔧🔧\n");
    }

    @PostConstruct
    public void startWatch() {
        System.out.println("\n========================================");
        System.out.println("🚀🚀🚀 FileWatcher @PostConstruct TRIGGERED! 🚀🚀🚀");
        System.out.println("========================================");
        
        // Verify properties are loaded
        if (inputFolder == null || inputFolder.isEmpty()) {
            System.err.println("❌ CRITICAL: input.folder property is NULL or EMPTY!");
            System.err.println("   Check application.properties file!");
            return;
        }
        
        if (outputFolder == null || outputFolder.isEmpty()) {
            System.err.println("❌ CRITICAL: output.folder property is NULL or EMPTY!");
            System.err.println("   Check application.properties file!");
            return;
        }
        
        if (decryptFolder == null || decryptFolder.isEmpty()) {
            System.err.println("❌ CRITICAL: decrypt.folder property is NULL or EMPTY!");
            System.err.println("   Check application.properties file!");
            return;
        }
        
        if (secretKey == null || secretKey.isEmpty()) {
            System.err.println("❌ CRITICAL: encrypt.key property is NULL or EMPTY!");
            System.err.println("   Check application.properties file!");
            return;
        }
        
        System.out.println("📋 Configuration loaded:");
        System.out.println("   Input Folder  : " + inputFolder);
        System.out.println("   Encrypt Folder: " + outputFolder);
        System.out.println("   Decrypt Folder: " + decryptFolder);
        System.out.println("   Encryption Key: ***LOADED***");
        System.out.println("========================================\n");

        // Create folders IMMEDIATELY (not in thread)
        try {
            System.out.println("📁 Creating folders...");
            
            // Normalize paths for Windows (handle both / and \)
            String normalizedInputPath = inputFolder.replace('/', File.separatorChar).replace('\\', File.separatorChar);
            String normalizedOutputPath = outputFolder.replace('/', File.separatorChar).replace('\\', File.separatorChar);
            String normalizedDecryptPath = decryptFolder.replace('/', File.separatorChar).replace('\\', File.separatorChar);
            
            System.out.println("   Original Input Path: " + inputFolder);
            System.out.println("   Normalized Input Path: " + normalizedInputPath);
            
            // Create and verify input folder
            File inDir = new File(normalizedInputPath);
            String absoluteInputPath = inDir.getAbsolutePath();
            System.out.println("   Absolute Input Path: " + absoluteInputPath);
            
            // Check if parent directory exists
            File parentDir = inDir.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                System.out.println("   Creating parent directory: " + parentDir.getAbsolutePath());
                parentDir.mkdirs();
            }
            
            if (!inDir.exists()) {
                System.out.println("   Input folder does not exist, creating...");
                boolean created = inDir.mkdirs();
                if (created) {
                    System.out.println("✅ Created Input Folder: " + absoluteInputPath);
                } else {
                    System.err.println("❌ FAILED to create Input Folder!");
                    System.err.println("   Path: " + absoluteInputPath);
                    if (parentDir != null) {
                        System.err.println("   Parent exists: " + parentDir.exists());
                        System.err.println("   Parent writable: " + parentDir.canWrite());
                        System.err.println("   Parent path: " + parentDir.getAbsolutePath());
                    }
                    // Try to create with alternative method
                    try {
                        Path path = Paths.get(normalizedInputPath);
                        Files.createDirectories(path);
                        System.out.println("✅ Created using Paths.createDirectories: " + path.toAbsolutePath());
                    } catch (IOException ioEx) {
                        System.err.println("❌ Also failed with Paths.createDirectories: " + ioEx.getMessage());
                        return;
                    }
                }
            } else {
                System.out.println("ℹ️  Input Folder already exists: " + absoluteInputPath);
            }
            
            // Verify input folder is actually a directory
            if (!inDir.isDirectory()) {
                System.err.println("❌ Input path exists but is not a directory: " + absoluteInputPath);
                return;
            }
            System.out.println("   ✅ Input folder verified!");

            // Create and verify output folder
            System.out.println("   Original Output Path: " + outputFolder);
            System.out.println("   Normalized Output Path: " + normalizedOutputPath);
            
            File outDir = new File(normalizedOutputPath);
            String absoluteOutputPath = outDir.getAbsolutePath();
            System.out.println("   Absolute Output Path: " + absoluteOutputPath);
            
            // Check if parent directory exists
            File outParentDir = outDir.getParentFile();
            if (outParentDir != null && !outParentDir.exists()) {
                System.out.println("   Creating parent directory: " + outParentDir.getAbsolutePath());
                outParentDir.mkdirs();
            }
            
            if (!outDir.exists()) {
                System.out.println("   Output folder does not exist, creating...");
                boolean created = outDir.mkdirs();
                if (created) {
                    System.out.println("✅ Created Output Folder: " + absoluteOutputPath);
                } else {
                    System.err.println("❌ FAILED to create Output Folder!");
                    System.err.println("   Path: " + absoluteOutputPath);
                    if (outParentDir != null) {
                        System.err.println("   Parent exists: " + outParentDir.exists());
                        System.err.println("   Parent writable: " + outParentDir.canWrite());
                        System.err.println("   Parent path: " + outParentDir.getAbsolutePath());
                    }
                    // Try to create with alternative method
                    try {
                        Path path = Paths.get(normalizedOutputPath);
                        Files.createDirectories(path);
                        System.out.println("✅ Created using Paths.createDirectories: " + path.toAbsolutePath());
                    } catch (IOException ioEx) {
                        System.err.println("❌ Also failed with Paths.createDirectories: " + ioEx.getMessage());
                        return;
                    }
                }
            } else {
                System.out.println("ℹ️  Output Folder already exists: " + absoluteOutputPath);
            }
            
            // Verify output folder is actually a directory
            if (!outDir.isDirectory()) {
                System.err.println("❌ Output path exists but is not a directory: " + absoluteOutputPath);
                return;
            }
            System.out.println("   ✅ Output folder verified!");

            // Create and verify decrypt folder
            File decryptDir = new File(normalizedDecryptPath);
            if (!decryptDir.exists()) {
                decryptDir.mkdirs();
                System.out.println("✅ Created Decrypt Folder: " + decryptDir.getAbsolutePath());
            } else {
                System.out.println("ℹ️  Decrypt Folder already exists: " + decryptDir.getAbsolutePath());
            }
            
            // Update the paths to normalized versions for use in watch service
            inputFolder = normalizedInputPath;
            outputFolder = normalizedOutputPath;
            decryptFolder = normalizedDecryptPath;
            
            System.out.println("\n✅ All folders ready! Starting watch service...\n");
            
        } catch (Exception e) {
            System.err.println("❌ ERROR creating folders: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Now start the watch service in a thread
        new Thread(() -> {
            try {
                System.out.println("🔍 Initializing WatchService...");
                
                // Register watch service
                WatchService watchService = FileSystems.getDefault().newWatchService();
                Path folder = Paths.get(inputFolder);
                
                System.out.println("   Watch folder path: " + folder.toAbsolutePath());
                System.out.println("   Folder exists: " + Files.exists(folder));
                System.out.println("   Folder is directory: " + Files.isDirectory(folder));
                
                if (!Files.exists(folder)) {
                    System.err.println("❌ ERROR: Watch folder does not exist: " + folder.toAbsolutePath());
                    return;
                }
                
                if (!Files.isDirectory(folder)) {
                    System.err.println("❌ ERROR: Watch path is not a directory: " + folder.toAbsolutePath());
                    return;
                }
                
                folder.register(watchService, 
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY);

                System.out.println("✅ WatchService registered successfully!");
                System.out.println("👀 Watching folder: " + folder.toAbsolutePath());
                System.out.println("   Waiting for new files...\n");

                while (true) {
                    WatchKey key = watchService.take();
                    
                    // Check if key is valid
                    if (!key.isValid()) {
                        System.err.println("⚠️  WatchKey is invalid, resetting...");
                        key.reset();
                        continue;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();
                        
                        // Handle overflow
                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                            System.out.println("⚠️  WatchService overflow - some events may have been lost");
                            continue;
                        }
                        
                        Path fileName = (Path) event.context();
                        Path fullPath = folder.resolve(fileName);
                        File inputFile = fullPath.toFile();
                        
                        System.out.println("\n📥 Event detected:");
                        System.out.println("   Event type: " + kind);
                        System.out.println("   File name: " + fileName);
                        System.out.println("   Full path: " + fullPath.toAbsolutePath());
                        System.out.println("   File exists: " + inputFile.exists());
                        System.out.println("   Is file: " + inputFile.isFile());
                        System.out.println("   Is directory: " + inputFile.isDirectory());

                        // Skip if it's a directory
                        if (inputFile.isDirectory()) {
                            System.out.println("⏭️  Skipping directory: " + fileName);
                            continue;
                        }
                        
                        // Skip if not a file
                        if (!inputFile.isFile()) {
                            System.out.println("⏭️  Skipping (not a file): " + fileName);
                            continue;
                        }

                        System.out.println("✅ Processing file: " + fileName);

                        // Wait until file is fully copied
                        long sizeBefore, sizeAfter;
                        do {
                            sizeBefore = inputFile.length();
                            Thread.sleep(500);
                            sizeAfter = inputFile.length();
                        } while (sizeBefore != sizeAfter);

                        Thread.sleep(200); // extra safety

                        try {
                            // Check if file is encrypted (has IV structure: first 12 bytes)
                            boolean isEncrypted = isFileEncrypted(inputFile);
                            
                            if (isEncrypted) {
                                // File is encrypted - DECRYPT it
                                System.out.println("🔓 Detected ENCRYPTED file - Decrypting...");
                                
                                Path decryptPath = Paths.get(decryptFolder, fileName.toString());
                                
                                try (FileInputStream fis = new FileInputStream(inputFile);
                                     FileOutputStream fos = new FileOutputStream(decryptPath.toFile())) {
                                    
                                    aesgcm.decrypt(secretKey, fis, fos);
                                    
                                    System.out.println("✅ Decrypted file saved: " + decryptPath.toAbsolutePath());
                                    System.out.println("   File: " + fileName);
                                    System.out.println("   Status: 🔓 DECRYPTED - Readable XML");
                                    
                                    // Move (cut) file from input folder after processing
                                    Files.delete(fullPath);
                                    System.out.println("🗑️  Original encrypted file removed from input folder");
                                    
                                } catch (Exception ex) {
                                    System.err.println("❌ Decryption failed for " + fileName + ": " + ex.getMessage());
                                    ex.printStackTrace();
                                }
                                
                            } else {
                                // File is NOT encrypted - ENCRYPT it
                                System.out.println("🔐 Detected PLAIN file - Encrypting...");
                                
                                Path encryptPath = Paths.get(outputFolder, fileName.toString());
                                
                                try (FileInputStream fis = new FileInputStream(inputFile);
                                     FileOutputStream fos = new FileOutputStream(encryptPath.toFile())) {
                                    
                                    aesgcm.encrypt(secretKey, fis, fos);
                                    
                                    System.out.println("✅ Encrypted file saved: " + encryptPath.toAbsolutePath());
                                    System.out.println("   File: " + fileName);
                                    System.out.println("   Format: AES256-GCM (IV + Encrypted Payload + GCM Tag)");
                                    System.out.println("   Status: 🔒 ENCRYPTED - Binary format (not readable)");
                                    
                                    // Move (cut) file from input folder after processing
                                    Files.delete(fullPath);
                                    System.out.println("🗑️  Original plain file removed from input folder");
                                    
                                } catch (Exception ex) {
                                    System.err.println("❌ Encryption failed for " + fileName + ": " + ex.getMessage());
                                    ex.printStackTrace();
                                }
                            }

                        } catch (Exception ex) {
                            System.err.println("❌ Error processing " + fileName + ": " + ex.getMessage());
                            ex.printStackTrace();
                        }
                    }

                    key.reset();
                }

            } catch (InterruptedException e) {
                System.err.println("🔥 WatchService interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("🔥 Watcher Error: " + e.getMessage());
                System.err.println("   Error type: " + e.getClass().getName());
                e.printStackTrace();
            }
        }).start();
        
        System.out.println("✅ WatchService thread started successfully!");
    }
    
    /**
     * Check if file is encrypted by verifying it has AES256-GCM structure
     * Encrypted files start with IV (12 bytes), so file must be at least 12 bytes
     * and should not be readable as text/XML
     */
    private boolean isFileEncrypted(File file) {
        try {
            // Encrypted file must be at least 12 bytes (IV length)
            if (file.length() < 12) {
                return false;
            }
            
            // Try to read first few bytes and check if it looks like binary/encrypted
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] firstBytes = new byte[12];
                int bytesRead = fis.read(firstBytes);
                
                if (bytesRead < 12) {
                    return false;
                }
                
                // Try to read as text - if it's readable XML, it's not encrypted
                try {
                    String content = Files.readString(file.toPath());
                    // If we can read it as text and it contains XML tags, it's not encrypted
                    if (content.contains("<") && content.contains(">")) {
                        return false;
                    }
                } catch (Exception e) {
                    // If we can't read as text, it's likely encrypted
                    return true;
                }
                
                // Additional check: encrypted files are binary, not readable text
                // If first bytes don't look like XML/text, assume encrypted
                boolean looksLikeText = true;
                for (byte b : firstBytes) {
                    // Check if byte is printable ASCII (text range)
                    if (b < 32 && b != 9 && b != 10 && b != 13) {
                        looksLikeText = false;
                        break;
                    }
                }
                
                return !looksLikeText;
            }
        } catch (Exception e) {
            // If we can't determine, assume not encrypted (safer to try encryption)
            return false;
        }
    }
}
