import java.util.HashSet;
import java.util.Set;

public final class AlphabetTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("Alphabet");

        runner.test("reports the supported alphabet sizes", () -> {
            TestRunner.assertEquals("Latin", 26, Alphabet.LATIN.size());
            TestRunner.assertEquals("Cyrillic", 33, Alphabet.CYRILLIC.size());
        });

        runner.test("contains no duplicate letters", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                Set<Character> seen = new HashSet<>();
                for (int index = 0; index < alphabet.size(); index++) {
                    TestRunner.assertTrue("duplicate at index " + index, seen.add(alphabet.letterAt(index)));
                }
                TestRunner.assertEquals("number of distinct letters", alphabet.size(), seen.size());
            }
        });

        runner.test("looks up both cases of every letter", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int index = 0; index < alphabet.size(); index++) {
                    char upper = alphabet.letterAt(index);
                    char lower = Character.toLowerCase(upper);
                    TestRunner.assertTrue("upper letter is uppercase", Character.isUpperCase(upper));
                    TestRunner.assertTrue("lower case differs from upper case", upper != lower);
                    TestRunner.assertEquals("uppercase lookup of " + upper, index, alphabet.indexOf(upper));
                    TestRunner.assertEquals("lowercase lookup of " + lower, index, alphabet.indexOf(lower));
                }
            }
        });

        runner.test("ignores characters from another script or outside alphabets", () -> {
            TestRunner.assertEquals("Latin in Cyrillic", -1, Alphabet.CYRILLIC.indexOf('A'));
            TestRunner.assertEquals("Cyrillic in Latin", -1, Alphabet.LATIN.indexOf('А'));
            TestRunner.assertEquals("Ё is absent from Latin", -1, Alphabet.LATIN.indexOf('Ё'));
            TestRunner.assertEquals("accented Latin", -1, Alphabet.LATIN.indexOf('é'));
            TestRunner.assertEquals("Greek letter", -1, Alphabet.CYRILLIC.indexOf('Α'));
            TestRunner.assertEquals("digit", -1, Alphabet.LATIN.indexOf('1'));
            TestRunner.assertEquals("space", -1, Alphabet.LATIN.indexOf(' '));
            TestRunner.assertEquals("dotless i", -1, Alphabet.LATIN.indexOf('ı'));
            TestRunner.assertEquals("long s", -1, Alphabet.LATIN.indexOf('ſ'));
            TestRunner.assertEquals("surrogate half", -1, Alphabet.LATIN.indexOf('\uD83D'));
        });

        runner.test("maps the edges of each alphabet", () -> {
            TestRunner.assertEquals("Latin first", 0, Alphabet.LATIN.indexOf('A'));
            TestRunner.assertEquals("Latin last", 25, Alphabet.LATIN.indexOf('z'));
            TestRunner.assertEquals("Cyrillic first", 0, Alphabet.CYRILLIC.indexOf('А'));
            TestRunner.assertEquals("Cyrillic Ё", 6, Alphabet.CYRILLIC.indexOf('Ё'));
            TestRunner.assertEquals("Cyrillic last", 32, Alphabet.CYRILLIC.indexOf('я'));
            TestRunner.assertEquals("Cyrillic letter at 32", 'Я', Alphabet.CYRILLIC.letterAt(32));
            TestRunner.assertEquals("Cyrillic letter at 6", 'Ё', Alphabet.CYRILLIC.letterAt(6));
        });

        runner.test("rejects indexes outside the alphabet", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> Alphabet.LATIN.letterAt(-1));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> Alphabet.LATIN.letterAt(26));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> Alphabet.CYRILLIC.letterAt(33));
        });

        System.exit(runner.summary());
    }
}
