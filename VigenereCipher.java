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

    /**
     * Encrypts text with the Latin alphabet.
     *
     * @param text text to encrypt
     * @param key non-empty key made of Latin letters
     * @return encrypted text
     * @see #encrypt(String, String, Alphabet)
     */
    public static String encrypt(String text, String key) {
        return encrypt(text, key, Alphabet.LATIN);
    }

    /**
     * Encrypts each alphabet letter using the next key letter's zero-based
     * position as a Caesar shift. The key advances only on alphabet letters;
     * case and non-alphabet characters are preserved.
     *
     * @param text text to encrypt
     * @param key non-empty key made of alphabet letters
     * @param alphabet alphabet that defines the letters and key positions
     * @return encrypted text with the same layout and letter case
     * @throws IllegalArgumentException when the key is empty or contains a
     *         character outside the alphabet
     * @throws NullPointerException when an argument is null
     */
    public static String encrypt(String text, String key, Alphabet alphabet) {
        return transform(text, key, alphabet, false);
    }

    /**
     * Decrypts text with the Latin alphabet.
     *
     * @param text text to decrypt
     * @param key non-empty key made of Latin letters
     * @return decrypted text
     * @see #decrypt(String, String, Alphabet)
     */
    public static String decrypt(String text, String key) {
        return decrypt(text, key, Alphabet.LATIN);
    }

    /**
     * Reverses {@link #encrypt(String, String, Alphabet)} for the same key,
     * alphabet and text layout.
     *
     * @param text text to decrypt
     * @param key non-empty key made of alphabet letters
     * @param alphabet alphabet that defines the letters and key positions
     * @return decrypted text with the same layout and letter case
     * @throws IllegalArgumentException when the key is empty or contains a
     *         character outside the alphabet
     * @throws NullPointerException when an argument is null
     */
    public static String decrypt(String text, String key, Alphabet alphabet) {
        return transform(text, key, alphabet, true);
    }

    /**
     * Checks that the key is non-empty and contains only letters of the given
     * alphabet, throwing the same errors as encrypt and decrypt would.
     *
     * @param key key to check
     * @param alphabet alphabet that the key letters must belong to
     * @throws IllegalArgumentException when the key is empty or contains a
     *         character outside the alphabet
     * @throws NullPointerException when an argument is null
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
