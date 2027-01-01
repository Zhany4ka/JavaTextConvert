/**
 * Alphabets supported by the text conversion tools.
 *
 * <p>Letters are always stored in uppercase; lookup is case-insensitive and
 * returns a zero-based index.
 */
public enum Alphabet {

    /** The 26 letters of the English alphabet. */
    LATIN("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),

    /** The 33 letters of the Russian alphabet, including Ё. */
    CYRILLIC("АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ");

    private final String uppercaseLetters;

    Alphabet(String uppercaseLetters) {
        this.uppercaseLetters = uppercaseLetters;
    }

    /**
     * Returns the number of letters in this alphabet.
     *
     * @return 26 for Latin and 33 for Cyrillic
     */
    public int size() {
        return uppercaseLetters.length();
    }

    /**
     * Returns the zero-based index of a letter, or -1 when the character is
     * not part of this alphabet.
     *
     * @param character the letter to look up in either case
     * @return zero-based position of the letter, or -1 for a non-member
     */
    public int indexOf(char character) {
        for (int index = 0; index < uppercaseLetters.length(); index++) {
            char upper = uppercaseLetters.charAt(index);
            if (character == upper || character == Character.toLowerCase(upper)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * Returns the uppercase letter at a zero-based index.
     *
     * @param index zero-based letter position
     * @return the uppercase letter at that position
     * @throws IllegalArgumentException when the index is negative or is not
     *         smaller than {@link #size()}
     */
    public char letterAt(int index) {
        if (index < 0 || index >= uppercaseLetters.length()) {
            throw new IllegalArgumentException("Alphabet index out of range: " + index);
        }
        return uppercaseLetters.charAt(index);
    }
}
