public final class VigenereCipherTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("VigenereCipher");

        runner.test("matches the classic LEMON example", () -> {
            TestRunner.assertEquals("ATTACKATDAWN", "LXFOPVEFRNHR",
                    VigenereCipher.encrypt("ATTACKATDAWN", "LEMON"));
            TestRunner.assertEquals("decrypts back", "ATTACKATDAWN",
                    VigenereCipher.decrypt("LXFOPVEFRNHR", "LEMON"));
        });

        runner.test("preserves case, spaces and punctuation", () -> {
            TestRunner.assertEquals("sentence", "Lxfopv ef rnhr!",
                    VigenereCipher.encrypt("Attack at dawn!", "LEMON"));
            TestRunner.assertEquals("sentence decrypted", "Attack at dawn!",
                    VigenereCipher.decrypt("Lxfopv ef rnhr!", "LEMON"));
            TestRunner.assertEquals("other punctuation", "Rijvs, Uyvjn!",
                    VigenereCipher.encrypt("Hello, World!", "Key"));
        });

        runner.test("advances the key only on alphabet letters", () -> {
            TestRunner.assertEquals("punctuation does not consume the key", "B-C-B",
                    VigenereCipher.encrypt("A-A-A", "BC"));
            TestRunner.assertEquals("digits do not consume the key", "B1C2B",
                    VigenereCipher.encrypt("A1A2A", "BC"));
            TestRunner.assertEquals("supplementary characters do not consume the key", "B\uD83D\uDE00C",
                    VigenereCipher.encrypt("A\uD83D\uDE00A", "BC"));
        });

        runner.test("treats the key case-insensitively", () -> {
            String text = "Hello, World!";
            TestRunner.assertEquals("lower key", VigenereCipher.encrypt(text, "Key"),
                    VigenereCipher.encrypt(text, "kEY"));
            TestRunner.assertEquals("lower key decrypts too", VigenereCipher.decrypt("Rijvs, Uyvjn!", "KEY"),
                    VigenereCipher.decrypt("Rijvs, Uyvjn!", "key"));
        });

        runner.test("supports an identity key and a one-letter shift key", () -> {
            TestRunner.assertEquals("A is a zero shift", "Hello, World!",
                    VigenereCipher.encrypt("Hello, World!", "A"));
            TestRunner.assertEquals("a is a zero shift", "Hello, World!",
                    VigenereCipher.encrypt("Hello, World!", "a"));
            TestRunner.assertEquals("B matches the Caesar shift by one",
                    ShiftCipher.shift("Hello, World!", 1), VigenereCipher.encrypt("Hello, World!", "B"));
            TestRunner.assertEquals("B matches unshift when decrypting",
                    ShiftCipher.unshift("Ifmmp, Xpsme!", 1), VigenereCipher.decrypt("Ifmmp, Xpsme!", "B"));
        });

        runner.test("works with the Cyrillic alphabet", () -> {
            TestRunner.assertEquals("Russian word", "Псигеу",
                    VigenereCipher.encrypt("Привет", "АБ", Alphabet.CYRILLIC));
            TestRunner.assertEquals("decrypts back", "Привет",
                    VigenereCipher.decrypt("Псигеу", "АБ", Alphabet.CYRILLIC));
            TestRunner.assertEquals("B matches a Cyrillic shift by one",
                    ShiftCipher.shift("Привет", 1, Alphabet.CYRILLIC),
                    VigenereCipher.encrypt("Привет", "Б", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Latin is untouched by Cyrillic", "AbcПсигеу!",
                    VigenereCipher.encrypt("AbcПривет!", "АБ", Alphabet.CYRILLIC));
        });

        runner.test("rejects an empty key", () -> {
            IllegalArgumentException empty = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> VigenereCipher.encrypt("Hello", ""));
            TestRunner.assertEquals("empty message", "Vigenere key must not be empty.", empty.getMessage());
            TestRunner.assertThrows(IllegalArgumentException.class, () -> VigenereCipher.decrypt("Hello", ""));
        });

        runner.test("names invalid key characters with their position and alphabet", () -> {
            IllegalArgumentException digit = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> VigenereCipher.encrypt("Hello", "K3y"));
            TestRunner.assertEquals("digit message",
                    "Invalid Vigenere key character '3' at key position 1: the key must contain only letters of the latin alphabet.",
                    digit.getMessage());
            IllegalArgumentException space = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> VigenereCipher.decrypt("Hello", "A B"));
            TestRunner.assertEquals("space message",
                    "Invalid Vigenere key character ' ' at key position 1: the key must contain only letters of the latin alphabet.",
                    space.getMessage());
            IllegalArgumentException script = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> VigenereCipher.encrypt("Привет", "Key", Alphabet.CYRILLIC));
            TestRunner.assertEquals("script message",
                    "Invalid Vigenere key character 'K' at key position 0: the key must contain only letters of the cyrillic alphabet.",
                    script.getMessage());
            IllegalArgumentException emoji = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> VigenereCipher.encrypt("Hello", "A\uD83D\uDE00"));
            TestRunner.assertEquals("supplementary message",
                    "Invalid Vigenere key character '\uD83D\uDE00' at key position 1: the key must contain only letters of the latin alphabet.",
                    emoji.getMessage());
        });

        runner.test("rejects null arguments", () -> {
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.encrypt(null, "KEY"));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.encrypt("Hello", null));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.encrypt("Hello", "KEY", null));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.decrypt(null, "KEY"));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.decrypt("Hello", null));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.decrypt("Hello", "KEY", null));
        });

        runner.test("validates keys without transforming text", () -> {
            VigenereCipher.validateKey("Key", Alphabet.LATIN);
            VigenereCipher.validateKey("ключ", Alphabet.CYRILLIC);
            TestRunner.assertThrows(IllegalArgumentException.class, () -> VigenereCipher.validateKey("", Alphabet.LATIN));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> VigenereCipher.validateKey("K3y", Alphabet.LATIN));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> VigenereCipher.validateKey("Key", Alphabet.CYRILLIC));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.validateKey(null, Alphabet.LATIN));
            TestRunner.assertThrows(NullPointerException.class, () -> VigenereCipher.validateKey("Key", null));
        });

        System.exit(runner.summary());
    }
}
