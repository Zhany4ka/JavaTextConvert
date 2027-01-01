public final class ShiftCipherTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("ShiftCipher");

        runner.test("shifts Latin letters by the key", () -> {
            TestRunner.assertEquals("classic greeting", "Khoor, Zruog!", ShiftCipher.shift("Hello, World!", 3));
            TestRunner.assertEquals("zero key is the identity", "Hello", ShiftCipher.shift("Hello", 0));
        });

        runner.test("preserves the case of shifted letters", () -> {
            TestRunner.assertEquals("mixed case", "BcDeAa", ShiftCipher.shift("AbCdZz", 1));
            TestRunner.assertEquals("lower case stays lower", "khoor", ShiftCipher.shift("hello", 3));
        });

        runner.test("wraps positive and negative keys around the alphabet", () -> {
            TestRunner.assertEquals("full alphabet length", "AZ", ShiftCipher.shift("AZ", 26));
            TestRunner.assertEquals("one past the alphabet", "BA", ShiftCipher.shift("AZ", 27));
            TestRunner.assertEquals("twice the alphabet", "AZ", ShiftCipher.shift("AZ", 52));
            TestRunner.assertEquals("negative key", "ZY", ShiftCipher.shift("AZ", -1));
            TestRunner.assertEquals("negative key beyond one turn", "ZY", ShiftCipher.shift("AZ", -27));
        });

        runner.test("unshift reverses shift including extreme keys", () -> {
            String text = "Hello, World! \u041f\u0440\u0438\u0432\u0435\u0442 123 \uD83D\uDE00";
            int[] keys = {0, 1, 3, 25, 26, 27, -1, -3, -26, -27, Integer.MIN_VALUE, Integer.MAX_VALUE};
            for (int key : keys) {
                TestRunner.assertEquals("unshift after shift for key " + key, text,
                        ShiftCipher.unshift(ShiftCipher.shift(text, key), key));
                TestRunner.assertEquals("shift after unshift for key " + key, text,
                        ShiftCipher.shift(ShiftCipher.unshift(text, key), key));
            }
        });

        runner.test("leaves non-alphabet characters untouched", () -> {
            TestRunner.assertEquals("digits, spaces and punctuation", "d1 e! 2f", ShiftCipher.shift("a1 b! 2c", 3));
            TestRunner.assertEquals("supplementary characters", "d\uD83D\uDE00e", ShiftCipher.shift("a\uD83D\uDE00b", 3));
            TestRunner.assertEquals("Cyrillic is untouched by the Latin alphabet", "\u041f\u0440\u0438\u0432\u0435\u0442",
                    ShiftCipher.shift("\u041f\u0440\u0438\u0432\u0435\u0442", 1));
        });

        runner.test("shifts Cyrillic letters with the Cyrillic alphabet", () -> {
            TestRunner.assertEquals("Russian word", "\u0420\u0441\u0439\u0433\u0451\u0443",
                    ShiftCipher.shift("\u041f\u0440\u0438\u0432\u0435\u0442", 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("wraps from Я and Ё", "\u0410\u0416",
                    ShiftCipher.shift("\u042f\u0401", 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("unshift wraps back", "\u042f\u0401",
                    ShiftCipher.unshift("\u0410\u0416", 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("lower case and negative key", "\u044e\u0435",
                    ShiftCipher.shift("\u044f\u0451", -1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("Latin is untouched by the Cyrillic alphabet", "Abc\u0420\u0441\u0439\u0433\u0451\u0443!",
                    ShiftCipher.shift("Abc\u041f\u0440\u0438\u0432\u0435\u0442!", 1, Alphabet.CYRILLIC));
        });

        runner.test("defaults to the Latin alphabet", () -> {
            TestRunner.assertEquals("explicit Latin matches the default", ShiftCipher.shift("Hello", 5, Alphabet.LATIN),
                    ShiftCipher.shift("Hello", 5));
            TestRunner.assertEquals("explicit Latin matches the default for unshift",
                    ShiftCipher.unshift("Mjqqt", 5, Alphabet.LATIN), ShiftCipher.unshift("Mjqqt", 5));
        });

        runner.test("rejects null arguments", () -> {
            TestRunner.assertThrows(NullPointerException.class, () -> ShiftCipher.shift(null, 1));
            TestRunner.assertThrows(NullPointerException.class, () -> ShiftCipher.shift("a", 1, null));
            TestRunner.assertThrows(NullPointerException.class, () -> ShiftCipher.unshift(null, 1));
            TestRunner.assertThrows(NullPointerException.class, () -> ShiftCipher.unshift("a", 1, null));
        });

        System.exit(runner.summary());
    }
}
