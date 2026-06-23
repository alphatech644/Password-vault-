import java.io.File;
import java.io.FileWriter;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Vault {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== LOCAL PASSWORD VAULT ===");
        System.out.print("Enter your Master Password: ");
        String masterPassword = scanner.nextLine();
        
        // Generates the 256-bit AES key in RAM from your master password
        SecretKeySpec secretKey = deriveKey(masterPassword);
        
        System.out.println("\n--- MENU ---");
        System.out.println("1. Save a new password");
        System.out.println("2. View saved passwords");
        System.out.print("Choose an option (1 or 2): ");
        
        int choice = scanner.nextInt();
        scanner.nextLine(); // Clear buffer
        
        if (choice == 1) {
            System.out.print("Enter the website name: ");
            String website = scanner.nextLine();
            
            System.out.print("Enter the password to save: ");
            String password = scanner.nextLine();
            
            String encryptedWebsite = encrypt(website, secretKey);
            String encryptedPassword = encrypt(password, secretKey);
            
            try (FileWriter writer = new FileWriter("passwords.txt", true)) {
                writer.write(encryptedWebsite + " : " + encryptedPassword + "\n");
                System.out.println("\n[Success] Data scrambled and saved securely!");
            }
            
        } else if (choice == 2) {
            // --- NEW OPTION 2 CODE: DECRYPTION AND VIEWING ---
            File file = new File("passwords.txt");
            
            if (!file.exists()) {
                System.out.println("No passwords file found yet. Save a password first!");
            } else {
                System.out.println("\n--- YOUR DECRYPTED VAULT ---");
                try (Scanner fileScanner = new Scanner(file)) {
                    while (fileScanner.hasNextLine()) {
                        String line = fileScanner.nextLine();
                        // Split the line at the " : " separator we created
                        String[] parts = line.split(" : "); 
                        
                        if (parts.length == 2) {
                            try {
                                // Decrypt both parts using the key generated at startup
                                String decryptedWebsite = decrypt(parts[0], secretKey);
                                String decryptedPassword = decrypt(parts[1], secretKey);
                                System.out.println("Website: " + decryptedWebsite + " | Password: " + decryptedPassword);
                            } catch (Exception e) {
                                // If the master password doesn't match the data, it fails here
                                System.out.println("[ERROR] Failed to decrypt. Wrong Master Password!");
                                break;
                            }
                        }
                    }
                }
            }
            // --- END OF NEW CODE ---
        } else {
            System.out.println("Invalid choice!");
        }
        
        scanner.close();
    }

    // 1. Key Derivation Function (KDF) using SHA-256
    public static SecretKeySpec deriveKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(password.getBytes("UTF-8"));
        return new SecretKeySpec(keyBytes, "AES");
    }

    // 2. AES Encryption Method
    public static String encrypt(String plainText, SecretKeySpec secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // 3. NEW HELPER METHOD: AES Decryption Method
    public static String decrypt(String cipherText, SecretKeySpec secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        // Initialize the cipher engine in DECRYPT mode instead of ENCRYPT
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        
        // Reverse Base64 encoding back into raw encrypted bytes
        byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
        // Run the AES math backwards to unlock the data bytes
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        
        // Convert the clean bytes back into a standard readable String
        return new String(decryptedBytes);
    }
}