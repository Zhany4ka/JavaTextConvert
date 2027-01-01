import java.util.Random;

public final class VigenereCipherPropertiesTest {

    private static final String SAMPLE =
            "AaBbZzЁёЯяПриветмирHelloWorld0123456789 !?.,;:/-_()[]{}"
                    + "\u00e9\u00df\u0131\u017f\u0391\uD83D\uDE00";

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("VigenereCipher properties");

        runner.test("encrypt and decrypt are inverses for seeded random text and keys", () -> {
            Random random = new Random(20260108L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 150; iteration++) {
                    String text = randomText(random);
                    String key = randomKey(random, alphabet);
                    String encrypted = VigenereCipher.encrypt(text, key, alphabet);
                    TestRunner.assertEquals("decrypt after encrypt with key " + key + " over " + alphabet,
                            text, VigenereCipher.decrypt(encrypted, key, alphabet));
                    TestRunner.assertEquals("encrypt after decrypt with key " + key + " over " + alphabet,
                            text, VigenereCipher.encrypt(VigenereCipher.decrypt(text, key, alphabet), key, alphabet));
                }
            }
        });

        runner.test("non-alphabet characters neither consume the key nor change", () -> {
            Random random = new Random(20260109L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 60; iteration++) {
                    String text = randomText(random);
                    String key = randomKey(random, alphabet);
                    String encrypted = VigenereCipher.encrypt(text, key, alphabet);
                    TestRunner.assertEquals("length is preserved", text.length(), encrypted.length());
                    TestRunner.assertEquals("letters-only ciphertext matches a letters-only plaintext",
                            VigenereCipher.encrypt(lettersOnly(text, alphabet), key, alphabet),
                            lettersOnly(encrypted, alphabet));
                    for (int index = 0; index < text.length(); index++) {
                        char original = text.charAt(index);
                        if (alphabet.indexOf(original) < 0) {
                            TestRunner.assertEquals("non-letter at " + index, original, encrypted.charAt(index));
                        } else {
                            TestRunner.assertEquals("upper case at " + index,
                                    Character.isUpperCase(original), Character.isUpperCase(encrypted.charAt(index)));
                            TestRunner.assertEquals("lower case at " + index,
                                    Character.isLowerCase(original), Character.isLowerCase(encrypted.charAt(index)));
                        }
                    }
                }
            }
        });

        runner.test("repeating the key does not change the result", () -> {
            Random random = new Random(20260110L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 40; iteration++) {
                    String text = randomText(random);
                    String key = randomKey(random, alphabet);
                    String expected = VigenereCipher.encrypt(text, key, alphabet);
                    TestRunner.assertEquals("key repeated twice", expected,
                            VigenereCipher.encrypt(text, key + key, alphabet));
                    TestRunner.assertEquals("key repeated three times", expected,
                            VigenereCipher.encrypt(text, key + key + key, alphabet));
                }
            }
        });

        runner.test("key letter case does not matter", () -> {
            Random random = new Random(20260111L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 40; iteration++) {
                    String key = randomKey(random, alphabet);
                    String text = randomText(random);
                    String upper = VigenereCipher.encrypt(text, key.toUpperCase(), alphabet);
                    String lower = VigenereCipher.encrypt(text, key.toLowerCase(), alphabet);
                    TestRunner.assertEquals("upper and lower key", upper, lower);
                    TestRunner.assertEquals("decrypt with a mixed case key", text,
                            VigenereCipher.decrypt(upper, key, alphabet));
                }
            }
        });

        runner.test("a single-letter key behaves like the matching Caesar shift", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int shift = 0; shift < alphabet.size(); shift++) {
                    String key = String.valueOf(alphabet.letterAt(shift));
                    TestRunner.assertEquals("encrypt shift " + shift + " over " + alphabet,
                            ShiftCipher.shift(SAMPLE, shift, alphabet),
                            VigenereCipher.encrypt(SAMPLE, key, alphabet));
                    TestRunner.assertEquals("decrypt shift " + shift + " over " + alphabet,
                            ShiftCipher.unshift(SAMPLE, shift, alphabet),
                            VigenereCipher.decrypt(SAMPLE, key, alphabet));
                }
            }
        });

        System.exit(runner.summary());
    }

    private static String randomText(Random random) {
        int length = random.nextInt(40);
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < length; index++) {
            builder.append(SAMPLE.charAt(random.nextInt(SAMPLE.length())));
        }
        return builder.toString();
    }

    private static String randomKey(Random random, Alphabet alphabet) {
        int length = 1 + random.nextInt(6);
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < length; index++) {
            char letter = alphabet.letterAt(random.nextInt(alphabet.size()));
            builder.append(random.nextBoolean() ? letter : Character.toLowerCase(letter));
        }
        return builder.toString();
    }

    private static String lettersOnly(String text, Alphabet alphabet) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (alphabet.indexOf(character) >= 0) {
                builder.append(character);
            }
        }
        return builder.toString();
    }
}
