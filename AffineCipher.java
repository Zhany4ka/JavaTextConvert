import java.util.Objects;

/**
 * Affine cipher over an {@link Alphabet}: {@code E(x) = (a * x + b) mod n} and
 * {@code D(y) = a^-1 * (y - b) mod n}, where n is the alphabet size. Case and
 * non-alphabet characters are preserved.
 *
 * <p>The multiplier {@code a} must be coprime with the alphabet size so that
 * the mapping is invertible; {@code b} may be any integer.
 */
public final class AffineCipher {

    private AffineCipher() {
    }

    /**
     * Encrypts text with the Latin alphabet.
     *
     * @param text text to encrypt
     * @param a multiplier, coprime with 26
     * @param b additive shift
     * @return encrypted text
     * @see #encrypt(String, int, int, Alphabet)
     */
    public static String encrypt(String text, int a, int b) {
        return encrypt(text, a, b, Alphabet.LATIN);
    }

    /**
     * Encrypts each alphabet letter at zero-based position {@code x} as
     * {@code (a * x + b) mod n}. Case and non-alphabet characters are
     * preserved.
     *
     * @param text text to encrypt
     * @param a multiplier, coprime with the alphabet size
     * @param b additive shift; may be any integer
     * @param alphabet alphabet that defines the letter order and size
     * @return encrypted text with the same layout and letter case
     * @throws IllegalArgumentException when {@code a} is not coprime with the
     *         alphabet size
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
    public static String encrypt(String text, int a, int b, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        validateKey(a, alphabet);
        int size = alphabet.size();
        int multiplier = Math.floorMod(a, size);
        int shift = Math.floorMod(b, size);
        return AlphabetTransform.mapLetters(text, alphabet,
                (index, ordinal) -> (multiplier * index + shift) % size);
    }

    /**
     * Decrypts text with the Latin alphabet.
     *
     * @param text text to decrypt
     * @param a multiplier, coprime with 26
     * @param b additive shift used during encryption
     * @return decrypted text
     * @see #decrypt(String, int, int, Alphabet)
     */
    public static String decrypt(String text, int a, int b) {
        return decrypt(text, a, b, Alphabet.LATIN);
    }

    /**
     * Decrypts each alphabet letter at zero-based position {@code y} as
     * {@code a^-1 * (y - b) mod n}. Case and non-alphabet characters are
     * preserved.
     *
     * @param text text to decrypt
     * @param a multiplier, coprime with the alphabet size
     * @param b additive shift used during encryption
     * @param alphabet alphabet that defines the letter order and size
     * @return decrypted text with the same layout and letter case
     * @throws IllegalArgumentException when {@code a} is not coprime with the
     *         alphabet size
     * @throws NullPointerException when {@code text} or {@code alphabet} is null
     */
    public static String decrypt(String text, int a, int b, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        validateKey(a, alphabet);
        int size = alphabet.size();
        int multiplier = Math.floorMod(a, size);
        int shift = Math.floorMod(b, size);
        int inverse = modularInverse(multiplier, size);
        return AlphabetTransform.mapLetters(text, alphabet,
                (index, ordinal) -> Math.floorMod(inverse * (index - shift), size));
    }

    /**
     * Checks that {@code a} can be inverted modulo the alphabet size.
     *
     * @param a multiplier to check; reduced modulo the alphabet size
     * @param alphabet alphabet that defines the modulus
     * @throws IllegalArgumentException when {@code a} and the alphabet size
     *         are not coprime
     * @throws NullPointerException when {@code alphabet} is null
     */
    public static void validateKey(int a, Alphabet alphabet) {
        Objects.requireNonNull(alphabet, "alphabet");
        int size = alphabet.size();
        if (greatestCommonDivisor(Math.floorMod(a, size), size) != 1) {
            throw new IllegalArgumentException("Invalid affine key 'a' = " + a
                    + ": it must be coprime with the alphabet size " + size + ".");
        }
    }

    private static int modularInverse(int value, int modulus) {
        for (int candidate = 1; candidate < modulus; candidate++) {
            if ((value * candidate) % modulus == 1) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("Affine key is not invertible modulo " + modulus + ".");
    }

    private static int greatestCommonDivisor(int left, int right) {
        while (right != 0) {
            int remainder = left % right;
            left = right;
            right = remainder;
        }
        return left;
    }
}
