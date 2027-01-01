import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/**
 * A1Z26 codec: every letter is replaced by its 1-based position in the alphabet.
 */
public final class A1Z26 {

    private static final Pattern TOKEN_SEPARATORS = Pattern.compile("[\\s,;/]+");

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
        for (String token : TOKEN_SEPARATORS.split(encoded)) {
            if (token.isEmpty()) {
                continue;
            }
            int position = parsePosition(token, alphabet);
            result.append(alphabet.letterAt(position - 1));
        }
        return result.toString();
    }

    private static int parsePosition(String token, Alphabet alphabet) {
        boolean digitsOnly = !token.isEmpty() && token.length() <= 9;
        for (int index = 0; digitsOnly && index < token.length(); index++) {
            char digit = token.charAt(index);
            if (digit < '0' || digit > '9') {
                digitsOnly = false;
            }
        }
        if (digitsOnly) {
            int position = Integer.parseInt(token);
            if (position >= 1 && position <= alphabet.size()) {
                return position;
            }
        }
        throw new IllegalArgumentException(
                "Invalid token '" + token + "': expected a number from 1 to " + alphabet.size() + ".");
    }
}
