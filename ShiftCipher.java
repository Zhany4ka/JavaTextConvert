import java.util.Objects;

/**
 * Caesar shift over an {@link Alphabet}. Letters are shifted by a key reduced
 * modulo the alphabet size; case and non-alphabet characters are preserved.
 */
public final class ShiftCipher {

    private ShiftCipher() {
    }

    public static String shift(String text, int key) {
        return shift(text, key, Alphabet.LATIN);
    }

    public static String shift(String text, int key, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        int size = alphabet.size();
        int offset = Math.floorMod(key, size);
        return AlphabetTransform.mapLetters(text, alphabet, (index, ordinal) -> (index + offset) % size);
    }

    public static String unshift(String text, int key) {
        return unshift(text, key, Alphabet.LATIN);
    }

    public static String unshift(String text, int key, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        int size = alphabet.size();
        int offset = Math.floorMod(key, size);
        int inverse = offset == 0 ? 0 : size - offset;
        return AlphabetTransform.mapLetters(text, alphabet, (index, ordinal) -> (index + inverse) % size);
    }
}
