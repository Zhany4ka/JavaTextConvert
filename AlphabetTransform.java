import java.util.Objects;
import java.util.function.IntUnaryOperator;

/**
 * Maps alphabet letters through an index transformation while preserving case
 * and leaving every other character untouched.
 */
final class AlphabetTransform {

    private AlphabetTransform() {
    }

    static String mapLetters(String text, Alphabet alphabet, IntUnaryOperator positionMapper) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(alphabet, "alphabet");
        Objects.requireNonNull(positionMapper, "positionMapper");
        StringBuilder result = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); ) {
            int codePoint = text.codePointAt(index);
            int charCount = Character.charCount(codePoint);
            if (charCount == 1) {
                char character = (char) codePoint;
                int letterIndex = alphabet.indexOf(character);
                if (letterIndex >= 0) {
                    char mapped = alphabet.letterAt(positionMapper.applyAsInt(letterIndex));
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
