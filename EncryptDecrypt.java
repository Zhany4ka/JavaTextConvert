import java.util.Scanner;

public class EncryptDecrypt {

    public static String encrypt(String text) {
        return A1Z26.encode(text);
    }

    public static String decrypt(String text) {
        return A1Z26.decode(text);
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
