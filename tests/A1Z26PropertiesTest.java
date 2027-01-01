import java.util.Random;

public final class A1Z26PropertiesTest {

    private static final String MIXED_SAMPLE =
            "AaBbZzЁёЯяПриветмирHelloWorld0123456789 !?.,;:/-_()[]{}"
                    + "\u00e9\u00df\u0131\u017f\u0391\uD83D\uDE00";

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("A1Z26 properties");

        runner.test("maps every position to one letter and back", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                for (int position = 1; position <= alphabet.size(); position++) {
                    char upper = alphabet.letterAt(position - 1);
                    String number = Integer.toString(position);
                    TestRunner.assertEquals("encode " + upper, number, A1Z26.encode(String.valueOf(upper), alphabet));
                    TestRunner.assertEquals("encode lower " + upper,
                            number, A1Z26.encode(String.valueOf(Character.toLowerCase(upper)), alphabet));
                    TestRunner.assertEquals("decode " + number, String.valueOf(upper),
                            A1Z26.decode(number, alphabet));
                }
            }
        });

        runner.test("round-trips every letter of both alphabets through mixed case", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                StringBuilder mixed = new StringBuilder();
                StringBuilder expected = new StringBuilder();
                for (int index = 0; index < alphabet.size(); index++) {
                    char upper = alphabet.letterAt(index);
                    mixed.append(upper).append(Character.toLowerCase(upper)).append(' ');
                    expected.append(upper).append(upper);
                }
                String encoded = A1Z26.encode(mixed.toString(), alphabet);
                TestRunner.assertEquals("decoded " + alphabet, expected.toString(),
                        A1Z26.decode(encoded, alphabet));
            }
        });

        runner.test("keeps separator conventions inside the round trip", () -> {
            for (Alphabet alphabet : Alphabet.values()) {
                String encoded = A1Z26.encode(alphabet.letterAt(0) + "!" + alphabet.letterAt(alphabet.size() - 1), alphabet);
                TestRunner.assertEquals("two numbers", "1 " + alphabet.size(), encoded);
                TestRunner.assertEquals("leading zeros", String.valueOf(alphabet.letterAt(0))
                                + alphabet.letterAt(alphabet.size() - 1),
                        A1Z26.decode("01, 00" + alphabet.size(), alphabet));
            }
        });

        runner.test("round-trips seeded random mixed-script text", () -> {
            Random random = new Random(20260101L);
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 200; iteration++) {
                    String sample = randomText(random);
                    String encoded = A1Z26.encode(sample, alphabet);
                    TestRunner.assertEquals("round trip of <" + sample + ">", expectedLetters(sample, alphabet),
                            A1Z26.decode(encoded, alphabet));
                }
            }
        });

        runner.test("decodes generated token streams with random separators", () -> {
            Random random = new Random(42L);
            String[] separators = {" ", "  ", "\t", ", ", "; ", " / ", "\n"};
            for (Alphabet alphabet : Alphabet.values()) {
                for (int iteration = 0; iteration < 100; iteration++) {
                    int count = random.nextInt(12);
                    StringBuilder input = new StringBuilder();
                    StringBuilder expected = new StringBuilder();
                    for (int index = 0; index < count; index++) {
                        int position = 1 + random.nextInt(alphabet.size());
                        if (index > 0) {
                            input.append(separators[random.nextInt(separators.length)]);
                        }
                        input.append(position);
                        expected.append(alphabet.letterAt(position - 1));
                    }
                    TestRunner.assertEquals("token stream", expected.toString(), A1Z26.decode(input.toString(), alphabet));
                }
            }
        });

        runner.test("encodes long input without losing letters", () -> {
            Alphabet alphabet = Alphabet.CYRILLIC;
            StringBuilder input = new StringBuilder();
            for (int index = 0; index < 2000; index++) {
                input.append(alphabet.letterAt(index % alphabet.size()));
            }
            String encoded = A1Z26.encode(input.toString(), alphabet);
            TestRunner.assertEquals("2000 letters round trip", input.toString(), A1Z26.decode(encoded, alphabet));
        });

        System.exit(runner.summary());
    }

    private static String randomText(Random random) {
        int length = random.nextInt(33);
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < length; index++) {
            builder.append(MIXED_SAMPLE.charAt(random.nextInt(MIXED_SAMPLE.length())));
        }
        return builder.toString();
    }

    private static String expectedLetters(String text, Alphabet alphabet) {
        StringBuilder expected = new StringBuilder();
        for (int index = 0; index < text.length(); index++) {
            int position = alphabet.indexOf(text.charAt(index));
            if (position >= 0) {
                expected.append(alphabet.letterAt(position));
            }
        }
        return expected.toString();
    }
}
