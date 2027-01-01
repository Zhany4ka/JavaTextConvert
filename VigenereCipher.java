import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/**
 * Vigenère cipher over an {@link Alphabet}. The key is a non-empty sequence of
 * letters from the same alphabet; each key letter supplies a shift equal to
 * its zero-based alphabet position. The key advances only on alphabet
 * letters, so spaces, punctuation and digits do not consume key characters.
 *
 * <p>The case of the text and all non-alphabet characters are preserved.
 */
public final class VigenereCipher {

    private VigenereCipher() {
    }

    public static String encrypt(String text, String key) {
        return encrypt(text, key, Alphabet.LATIN);
    }

    public static String encrypt(String text, String key, Alphabet alphabet) {
        return transform(text, key, alphabet, false);
    }

    public static String decrypt(String text, String key) {
        return decrypt(text, key, Alphabet.LATIN);
    }

    public static String decrypt(String text, String key, Alphabet alphabet) {
        return transform(text, key, alphabet, true);
    }

    /**
     * Checks that the key is non-empty and contains only letters of the given
     * alphabet, throwing the same errors as encrypt and decrypt would.
     */
    public static void validateKey(String key, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        keyShifts(key, alphabet);
    }

    private static String transform(String text, String key, Alphabet alphabet, boolean reverse) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(alphabet, "alphabet");
        int[] keyShifts = keyShifts(key, alphabet);
        int size = alphabet.size();
        return AlphabetTransform.mapLetters(text, alphabet, (index, ordinal) -> {
            int shift = keyShifts[ordinal % keyShifts.length];
            return Math.floorMod(reverse ? index - shift : index + shift, size);
        });
    }

    private static int[] keyShifts(String key, Alphabet alphabet) {
        Objects.requireNonNull(key, "key");
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Vigenere key must not be empty.");
        }
        int[] shifts = new int[key.length()];
        int keyLength = 0;
        for (int index = 0; index < key.length(); ) {
            int codePoint = key.codePointAt(index);
            int charCount = Character.charCount(codePoint);
            int position = charCount == 1 ? alphabet.indexOf((char) codePoint) : -1;
            if (position < 0) {
                String character = new String(Character.toChars(codePoint));
                throw new IllegalArgumentException("Invalid Vigenere key character '" + character
                        + "' at key position " + keyLength
                        + ": the key must contain only letters of the "
                        + alphabet.name().toLowerCase(Locale.ROOT) + " alphabet.");
            }
            shifts[keyLength++] = position;
            index += charCount;
        }
        return Arrays.copyOf(shifts, keyLength);
    }
}
