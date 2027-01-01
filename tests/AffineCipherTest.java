public final class AffineCipherTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("AffineCipher");

        runner.test("encrypts the classic affine example", () -> {
            TestRunner.assertEquals("a=5, b=8", "IHHWVCSWFRCP",
                    AffineCipher.encrypt("AFFINECIPHER", 5, 8));
            TestRunner.assertEquals("decrypts back", "AFFINECIPHER",
                    AffineCipher.decrypt("IHHWVCSWFRCP", 5, 8));
        });

        runner.test("preserves case and non-alphabet characters", () -> {
            TestRunner.assertEquals("mixed case and punctuation", "Rclla, Oaplx!",
                    AffineCipher.encrypt("Hello, World!", 5, 8));
            TestRunner.assertEquals("decrypt keeps the layout", "Hello, World!",
                    AffineCipher.decrypt("Rclla, Oaplx!", 5, 8));
            TestRunner.assertEquals("digits and emoji", "R2c\uD83D\uDE00l",
                    AffineCipher.encrypt("H2e\uD83D\uDE00l", 5, 8));
        });

        runner.test("treats a=1 as a Caesar shift", () -> {
            TestRunner.assertEquals("a=1 behaves like shift", ShiftCipher.shift("Hello, World!", 3),
                    AffineCipher.encrypt("Hello, World!", 1, 3));
            TestRunner.assertEquals("decrypt behaves like unshift", ShiftCipher.unshift("Khoor, Zruog!", 3),
                    AffineCipher.decrypt("Khoor, Zruog!", 1, 3));
        });

        runner.test("reduces keys modulo the alphabet size", () -> {
            String text = "Attack at dawn!";
            TestRunner.assertEquals("a and b above one turn", AffineCipher.encrypt(text, 5, 8),
                    AffineCipher.encrypt(text, 5 + 26, 8 + 52));
            TestRunner.assertEquals("negative keys", AffineCipher.encrypt(text, 5, 8),
                    AffineCipher.encrypt(text, -21, -44));
            TestRunner.assertEquals("a=27 is the identity multiplier", ShiftCipher.shift(text, 5),
                    AffineCipher.encrypt(text, 27, 5));
            TestRunner.assertEquals("large b wraps", "A", AffineCipher.encrypt("A", 5, 26 * 1000));
        });

        runner.test("works with the Cyrillic alphabet", () -> {
            TestRunner.assertEquals("Russian word", "Автекё",
                    AffineCipher.encrypt("Привет", 2, 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("decrypts back", "Привет",
                    AffineCipher.decrypt("Автекё", 2, 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("Latin is untouched by Cyrillic", "AbcАвтекё!",
                    AffineCipher.encrypt("AbcПривет!", 2, 1, Alphabet.CYRILLIC));
            TestRunner.assertEquals("Cyrillic is untouched by Latin", "InsПривет",
                    AffineCipher.encrypt("AbcПривет", 5, 8));
        });

        runner.test("rejects multipliers that are not coprime with the alphabet", () -> {
            for (int a : new int[] {0, 2, 13, 26, -2}) {
                TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.validateKey(a, Alphabet.LATIN));
                TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.encrypt("A", a, 1));
            }
            for (int a : new int[] {0, 3, 11, 33}) {
                TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.validateKey(a, Alphabet.CYRILLIC));
                TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.decrypt("A", a, 1, Alphabet.CYRILLIC));
            }
        });

        runner.test("explains an invalid key", () -> {
            IllegalArgumentException latin = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> AffineCipher.validateKey(2, Alphabet.LATIN));
            TestRunner.assertEquals("Latin message",
                    "Invalid affine key 'a' = 2: it must be coprime with the alphabet size 26.", latin.getMessage());
            IllegalArgumentException cyrillic = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> AffineCipher.validateKey(3, Alphabet.CYRILLIC));
            TestRunner.assertEquals("Cyrillic message",
                    "Invalid affine key 'a' = 3: it must be coprime with the alphabet size 33.", cyrillic.getMessage());
        });

        runner.test("accepts keys that are valid for one alphabet only", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.validateKey(2, Alphabet.LATIN));
            AffineCipher.validateKey(2, Alphabet.CYRILLIC);
            AffineCipher.validateKey(13, Alphabet.CYRILLIC);
            TestRunner.assertThrows(IllegalArgumentException.class, () -> AffineCipher.validateKey(13, Alphabet.LATIN));
        });

        runner.test("rejects null arguments", () -> {
            TestRunner.assertThrows(NullPointerException.class, () -> AffineCipher.encrypt(null, 5, 8));
            TestRunner.assertThrows(NullPointerException.class, () -> AffineCipher.encrypt("A", 5, 8, null));
            TestRunner.assertThrows(NullPointerException.class, () -> AffineCipher.decrypt(null, 5, 8));
            TestRunner.assertThrows(NullPointerException.class, () -> AffineCipher.decrypt("A", 5, 8, null));
            TestRunner.assertThrows(NullPointerException.class, () -> AffineCipher.validateKey(5, null));
        });

        System.exit(runner.summary());
    }
}
