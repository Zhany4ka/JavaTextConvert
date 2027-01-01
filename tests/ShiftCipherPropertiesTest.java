import java.util.Random;

public final class ShiftCipherPropertiesTest {

    private static final String SAMPLE =
            "AaBbZzЁёЯяПриветмирHelloWorld0123456789 !?.,;:/-_()[]{}"
                    + "\u00e9\u00df\u0131\u017f\u0391\uD83D\uDE00";

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("ShiftCipher properties");

        runner.test("unshift is the inverse of shift for seeded random text", () -> {
            Random random = new Random(20260102L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 150; iteration++) {
                    String text = randomText(random);
                    int key = random.nextInt(2001) - 1000;
                    TestRunner.assertEquals("unshift after shift for " + alphabet + " key " + key,
                            text, ShiftCipher.unshift(ShiftCipher.shift(text, key, alphabet), key, alphabet));
                    TestRunner.assertEquals("shift after unshift for " + alphabet + " key " + key,
                            text, ShiftCipher.shift(ShiftCipher.unshift(text, key, alphabet), key, alphabet));
                }
            }
        });

        runner.test("keys are periodic for every alphabet", () -> {
            Random random = new Random(20260103L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 40; iteration++) {
                    String text = randomText(random);
                    int key = random.nextInt(2001) - 1000;
                    TestRunner.assertEquals("key plus one turn", ShiftCipher.shift(text, key, alphabet),
                            ShiftCipher.shift(text, key + alphabet.size(), alphabet));
                    TestRunner.assertEquals("key minus two turns", ShiftCipher.shift(text, key, alphabet),
                            ShiftCipher.shift(text, key - 2 * alphabet.size(), alphabet));
                }
            }
        });

        runner.test("shifting by k equals k single shifts", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                String stepped = SAMPLE;
                for (int key = 0; key < alphabet.size(); key++) {
                    TestRunner.assertEquals("key " + key + " over " + alphabet,
                            ShiftCipher.shift(SAMPLE, key, alphabet), stepped);
                    stepped = ShiftCipher.shift(stepped, 1, alphabet);
                }
                TestRunner.assertEquals("a full turn is the identity", SAMPLE, stepped);
            }
        });

        runner.test("preserves case and every non-alphabet character", () -> {
            Random random = new Random(20260104L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 60; iteration++) {
                    String text = randomText(random);
                    String shifted = ShiftCipher.shift(text, random.nextInt(2001) - 1000, alphabet);
                    TestRunner.assertEquals("length is preserved", text.length(), shifted.length());
                    for (int index = 0; index < text.length(); index++) {
                        char original = text.charAt(index);
                        if (alphabet.indexOf(original) < 0) {
                            TestRunner.assertEquals("non-letter at " + index, original, shifted.charAt(index));
                        } else {
                            TestRunner.assertEquals("upper case at " + index,
                                    Character.isUpperCase(original), Character.isUpperCase(shifted.charAt(index)));
                            TestRunner.assertEquals("lower case at " + index,
                                    Character.isLowerCase(original), Character.isLowerCase(shifted.charAt(index)));
                            TestRunner.assertTrue("still a letter at " + index,
                                    alphabet.indexOf(shifted.charAt(index)) >= 0);
                        }
                    }
                }
            }
        });

        runner.test("unshift by a key equals shift by its negation", () -> {
            int[] keys = {0, 1, 5, 25, 26, 33, -1, -5, -26};
            for (Alphabet alphabet : Alphabet.values()) {
                for (int key : keys) {
                    TestRunner.assertEquals("key " + key + " over " + alphabet,
                            ShiftCipher.shift(SAMPLE, -key, alphabet),
                            ShiftCipher.unshift(SAMPLE, key, alphabet));
                }
            }
        });

        System.exit(runner.summary());
    }

    private static String randomText(Random random) {
        int length = random.nextInt(33);
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < length; index++) {
            builder.append(SAMPLE.charAt(random.nextInt(SAMPLE.length())));
        }
        return builder.toString();
    }
}
