import java.util.Objects;

/**
 * Caesar shift over an {@link Alphabet}. Letters are shifted by a key reduced
 * modulo the alphabet size; case and non-alphabet characters are preserved.
 */
public final class ShiftCipher {

    private ShiftCipher() {
    }

    /**
     * Shifts letters with the Latin alphabet.
     *
     * @param text text to shift
     * @param key number of positions to add
     * @return shifted text
     * @see #shift(String, int, Alphabet)
     */
    public static String shift(String text, int key) {
        return shift(text, key, Alphabet.LATIN);
    }

    /**
     * Adds the key to every letter position modulo the alphabet size. Keys
     * outside one alphabet turn are reduced with {@link Math#floorMod}, case
     * is preserved, and characters outside the alphabet (including
     * supplementary Unicode code points) are left unchanged.
     *
     * @param text text to shift
     * @param key number of positions to add; reduced modulo the alphabet size
     * @param alphabet alphabet that defines the letter order
     * @return shifted text with the same layout and letter case
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
    public static String shift(String text, int key, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        int size = alphabet.size();
        int offset = Math.floorMod(key, size);
        return AlphabetTransform.mapLetters(text, alphabet, (index, ordinal) -> (index + offset) % size);
    }

    /**
     * Shifts letters with the Latin alphabet in the opposite direction.
     *
     * @param text text to unshift
     * @param key number of positions to subtract
     * @return unshifted text
     * @see #unshift(String, int, Alphabet)
     */
    public static String unshift(String text, int key) {
        return unshift(text, key, Alphabet.LATIN);
    }

    /**
     * Subtracts the key from every letter position modulo the alphabet size,
     * reversing {@link #shift(String, int, Alphabet)} for the same key.
     * Case and non-alphabet characters are preserved.
     *
     * @param text text to unshift
     * @param key number of positions to subtract; reduced modulo the alphabet size
     * @param alphabet alphabet that defines the letter order
     * @return unshifted text with the same layout and letter case
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
    public static String unshift(String text, int key, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        int size = alphabet.size();
        int offset = Math.floorMod(key, size);
        int inverse = offset == 0 ? 0 : size - offset;
        return AlphabetTransform.mapLetters(text, alphabet, (index, ordinal) -> (index + inverse) % size);
    }
}
