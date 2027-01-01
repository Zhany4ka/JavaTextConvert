import java.util.Scanner;
import java.util.StringJoiner;

public class EncryptDecrypt {

    public static String encrypt(String text) {
        StringJoiner result = new StringJoiner(" ");
        for (char letter : text.toCharArray()) {
            if (letter >= 'A' && letter <= 'Z') {
                result.add(Integer.toString(letter - 'A' + 1));
            } else if (letter >= 'a' && letter <= 'z') {
                result.add(Integer.toString(letter - 'a' + 1));
            }
        }
        return result.toString();
    }

    public static String decrypt(String text) {
        String encoded = text.trim();
        if (encoded.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        for (String token : encoded.split("\\s+")) {
            if (!token.matches("[1-9]|1[0-9]|2[0-6]")) {
                throw new IllegalArgumentException("Expected numbers from 1 to 26 separated by spaces.");
            }
            result.append((char) ('A' + Integer.parseInt(token) - 1));
        }
        return result.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter text to encrypt or decrypt: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String text = scanner.nextLine();

        System.out.print("Enter 'encrypt' or 'decrypt': ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String action = scanner.nextLine().trim();

        try {
            if (action.equalsIgnoreCase("encrypt")) {
                System.out.println(encrypt(text));
            } else if (action.equalsIgnoreCase("decrypt")) {
                System.out.println(decrypt(text));
            } else {
                System.err.println("Invalid action. Enter 'encrypt' or 'decrypt'.");
            }
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
        }
    }
}
