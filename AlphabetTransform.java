import java.util.Objects;

/**
 * Maps alphabet letters through an index transformation while preserving case
 * and leaving every other character untouched.
 */
final class AlphabetTransform {

    /**
     * Maps the zero-based index of a letter. The ordinal is the number of
     * earlier letters of the same alphabet in the text, which lets stateful
     * mappings such as a repeating key advance only on letters.
     */
    @FunctionalInterface
    interface LetterMapper {
        int map(int letterIndex, int letterOrdinal);
    }

    private AlphabetTransform() {
    }

    static String mapLetters(String text, Alphabet alphabet, LetterMapper mapper) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(alphabet, "alphabet");
        Objects.requireNonNull(mapper, "mapper");
        StringBuilder result = new StringBuilder(text.length());
        int letterOrdinal = 0;
        for (int index = 0; index < text.length(); ) {
            int codePoint = text.codePointAt(index);
            int charCount = Character.charCount(codePoint);
            if (charCount == 1) {
                char character = (char) codePoint;
                int letterIndex = alphabet.indexOf(character);
                if (letterIndex >= 0) {
                    char mapped = alphabet.letterAt(mapper.map(letterIndex, letterOrdinal));
                    letterOrdinal++;
                    result.append(Character.isLowerCase(character) ? Character.toLowerCase(mapped) : mapped);
                } else {
                    result.append(character);
                }
            } else {
                result.appendCodePoint(codePoint);
            }
            index += charCount;
        }
        return result.toString();
    }
}
