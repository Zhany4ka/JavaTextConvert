import java.util.Objects;
import java.util.StringJoiner;

/**
 * A1Z26 codec: every letter is replaced by its 1-based position in the alphabet.
 */
public final class A1Z26 {

    private A1Z26() {
    }

    public static String encode(String text) {
        return encode(text, Alphabet.LATIN);
    }

    public static String encode(String text, Alphabet alphabet) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(alphabet, "alphabet");
        StringJoiner result = new StringJoiner(" ");
        for (int index = 0; index < text.length(); index++) {
            int position = alphabet.indexOf(text.charAt(index));
            if (position >= 0) {
                result.add(Integer.toString(position + 1));
            }
        }
        return result.toString();
    }

    public static String decode(String text) {
        return decode(text, Alphabet.LATIN);
    }

    public static String decode(String text, Alphabet alphabet) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(alphabet, "alphabet");
        String encoded = text.trim();
        if (encoded.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        for (String token : encoded.split("\\s+")) {
            int position = parsePosition(token, alphabet);
            if (position < 0) {
                throw new IllegalArgumentException(
                        "Expected numbers from 1 to " + alphabet.size() + " separated by spaces.");
            }
            result.append(alphabet.letterAt(position - 1));
        }
        return result.toString();
    }

    private static int parsePosition(String token, Alphabet alphabet) {
        if (token.isEmpty() || token.length() > 9) {
            return -1;
        }
        for (int index = 0; index < token.length(); index++) {
            char digit = token.charAt(index);
            if (digit < '0' || digit > '9') {
                return -1;
            }
        }
        int position = Integer.parseInt(token);
        return position >= 1 && position <= alphabet.size() ? position : -1;
    }
}
