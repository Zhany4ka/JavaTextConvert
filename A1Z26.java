import java.util.Objects;
import java.util.StringJoiner;

/**
 * A1Z26 codec: every letter is replaced by its 1-based position in the alphabet.
 */
public final class A1Z26 {

    private A1Z26() {
    }

    public static String encode(String text) {
        Objects.requireNonNull(text, "text");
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

    public static String decode(String text) {
        Objects.requireNonNull(text, "text");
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
}
