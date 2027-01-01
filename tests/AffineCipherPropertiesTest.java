import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class AffineCipherPropertiesTest {

    private static final String SAMPLE =
            "AaBbZzЁёЯяПриветмирHelloWorld0123456789 !?.,;:/-_()[]{}"
                    + "\u00e9\u00df\u0131\u017f\u0391\uD83D\uDE00";

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("AffineCipher properties");

        runner.test("every valid multiplier maps every letter through a decryptable permutation", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int a : validMultipliers(alphabet)) {
                    for (int b = 0; b < alphabet.size(); b++) {
                        for (int index = 0; index < alphabet.size(); index++) {
                            String letter = String.valueOf(alphabet.letterAt(index));
                            String encrypted = AffineCipher.encrypt(letter, a, b, alphabet);
                            TestRunner.assertEquals("cipher letter for " + letter, 1, encrypted.length());
                            TestRunner.assertTrue("cipher letter belongs to the alphabet",
                                    alphabet.indexOf(encrypted.charAt(0)) >= 0);
                            TestRunner.assertEquals("decrypt(" + a + "," + b + ") of " + letter, letter,
                                    AffineCipher.decrypt(encrypted, a, b, alphabet));
                        }
                    }
                }
            }
        });

        runner.test("decrypt is the inverse of encrypt for seeded random text and keys", () -> {
            Random random = new Random(20260105L);
            for (Alphabet alphabet : Alphabet.values()) {
                List<Integer> multipliers = validMultipliers(alphabet);
                for (int iteration = 0; iteration < 150; iteration++) {
                    int a = multipliers.get(random.nextInt(multipliers.size()));
                    int b = random.nextInt(2001) - 1000;
                    String text = randomText(random);
                    String encrypted = AffineCipher.encrypt(text, a, b, alphabet);
                    TestRunner.assertEquals("decrypt after encrypt, a=" + a + " b=" + b,
                            text, AffineCipher.decrypt(encrypted, a, b, alphabet));
                    TestRunner.assertEquals("encrypt after decrypt, a=" + a + " b=" + b,
                            text, AffineCipher.encrypt(AffineCipher.decrypt(text, a, b, alphabet), a, b, alphabet));
                }
            }
        });

        runner.test("keys are periodic with the alphabet size", () -> {
            Random random = new Random(20260106L);
            for (Alphabet alphabet : Alphabet.values()) {
                List<Integer> multipliers = validMultipliers(alphabet);
                int size = alphabet.size();
                for (int iteration = 0; iteration < 40; iteration++) {
                    int a = multipliers.get(random.nextInt(multipliers.size()));
                    int b = random.nextInt(2 * size + 1) - size;
                    String text = randomText(random);
                    TestRunner.assertEquals("both keys raised by one turn",
                            AffineCipher.encrypt(text, a, b, alphabet),
                            AffineCipher.encrypt(text, a + size, b + size, alphabet));
                    TestRunner.assertEquals("b raised by two turns",
                            AffineCipher.encrypt(text, a, b, alphabet),
                            AffineCipher.encrypt(text, a, b + 2 * size, alphabet));
                    TestRunner.assertEquals("a lowered by one turn",
                            AffineCipher.encrypt(text, a, b, alphabet),
                            AffineCipher.encrypt(text, a - size, b, alphabet));
                }
            }
        });

        runner.test("a=1 matches the Caesar shift for every b", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int b = -alphabet.size(); b <= alphabet.size(); b++) {
                    String text = SAMPLE;
                    TestRunner.assertEquals("encrypt with b=" + b + " over " + alphabet,
                            ShiftCipher.shift(text, b, alphabet), AffineCipher.encrypt(text, 1, b, alphabet));
                    TestRunner.assertEquals("decrypt with b=" + b + " over " + alphabet,
                            ShiftCipher.unshift(text, b, alphabet), AffineCipher.decrypt(text, 1, b, alphabet));
                }
            }
        });

        runner.test("preserves case and non-alphabet characters", () -> {
            Random random = new Random(20260107L);
            for (Alphabet alphabet : Alphabet.values()) {
                List<Integer> multipliers = validMultipliers(alphabet);
                for (int iteration = 0; iteration < 60; iteration++) {
                    int a = multipliers.get(random.nextInt(multipliers.size()));
                    int b = random.nextInt(2001) - 1000;
                    String text = randomText(random);
                    String encrypted = AffineCipher.encrypt(text, a, b, alphabet);
                    TestRunner.assertEquals("length is preserved", text.length(), encrypted.length());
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

        runner.test("validates every multiplier around the alphabet size", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int a = -2 * alphabet.size(); a <= 2 * alphabet.size(); a++) {
                    boolean coprime = greatestCommonDivisor(Math.floorMod(a, alphabet.size()), alphabet.size()) == 1;
                    if (coprime) {
                        AffineCipher.validateKey(a, alphabet);
                    } else {
                        int multiplier = a;
                        TestRunner.assertThrows(IllegalArgumentException.class,
                                () -> AffineCipher.validateKey(multiplier, alphabet));
                        TestRunner.assertThrows(IllegalArgumentException.class,
                                () -> AffineCipher.encrypt("A", multiplier, 0, alphabet));
                    }
                }
            }
        });

        System.exit(runner.summary());
    }

    private static List<Integer> validMultipliers(Alphabet alphabet) {
        List<Integer> multipliers = new ArrayList<>();
        for (int a = 1; a < alphabet.size(); a++) {
            if (greatestCommonDivisor(a, alphabet.size()) == 1) {
                multipliers.add(a);
            }
        }
        return multipliers;
    }

    private static int greatestCommonDivisor(int left, int right) {
        while (right != 0) {
            int remainder = left % right;
            left = right;
            right = remainder;
        }
        return left;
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
