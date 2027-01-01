import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/**
 * A1Z26 codec: every letter is replaced by its 1-based position in the alphabet.
 *
 * <p>Encoding is case-insensitive and skips characters outside the chosen
 * alphabet. Decoding produces uppercase letters and accepts numbers separated
 * by whitespace, commas, semicolons or slashes.
 */
public final class A1Z26 {

    private static final Pattern TOKEN_SEPARATORS = Pattern.compile("[\\s,;/]+");

    private A1Z26() {
    }

    /**
     * Encodes letters with the Latin alphabet.
     *
     * @param text text whose Latin letters are encoded
     * @return space-separated positions, or an empty string when no letters
     *         are found
     * @see #encode(String, Alphabet)
     */
    public static String encode(String text) {
        return encode(text, Alphabet.LATIN);
    }

    /**
     * Replaces each letter that belongs to the alphabet with its 1-based
     * position. Positions are separated by single spaces; other characters
     * are skipped. Both cases of a letter map to the same number.
     *
     * @param text text whose alphabet letters are encoded
     * @param alphabet alphabet that defines the letter positions
     * @return space-separated positions, or an empty string when no letters
     *         are found
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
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

    /**
     * Decodes numbers with the Latin alphabet.
     *
     * @param text numbers separated by whitespace, commas, semicolons or
     *        slashes
     * @return decoded uppercase letters
     * @see #decode(String, Alphabet)
     */
    public static String decode(String text) {
        return decode(text, Alphabet.LATIN);
    }

    /**
     * Converts numbers from 1 through the alphabet size to uppercase letters.
     * Repeated, leading and trailing separators are ignored and numbers may
     * have leading zeros. Empty or blank text decodes to an empty string.
     *
     * @param text numbers separated by whitespace, commas, semicolons or
     *        slashes
     * @param alphabet alphabet whose letters the numbers select
     * @return decoded uppercase letters
     * @throws IllegalArgumentException when a token is not a number inside
     *         the valid range for the alphabet
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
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
