public final class EncryptDecryptTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("EncryptDecrypt");

        runner.test("encodes letters as 1-based positions", () -> {
            TestRunner.assertEquals("simple word", "8 5 12 12 15", EncryptDecrypt.encrypt("Hello"));
            TestRunner.assertEquals("alphabet ends", "1 26 2 25", EncryptDecrypt.encrypt("AZ BY!"));
        });

        runner.test("treats upper and lower case letters alike", () -> {
            TestRunner.assertEquals("mixed case", "1 26 2 25", EncryptDecrypt.encrypt("aZ bY"));
        });

        runner.test("skips characters outside the English alphabet", () -> {
            TestRunner.assertEquals("digits and punctuation", "", EncryptDecrypt.encrypt("123 !?"));
            TestRunner.assertEquals("accented and Cyrillic letters", "", EncryptDecrypt.encrypt("\u00e9 \u041f\u0440\u0438\u0432\u0435\u0442"));
            TestRunner.assertEquals("emoji", "1 2", EncryptDecrypt.encrypt("a\uD83D\uDE00b"));
        });

        runner.test("encodes empty text to an empty string", () -> {
            TestRunner.assertEquals("empty input", "", EncryptDecrypt.encrypt(""));
        });

        runner.test("decodes positions to uppercase letters", () -> {
            TestRunner.assertEquals("encoded phrase", "AZBY", EncryptDecrypt.decrypt("1 26 2 25"));
            TestRunner.assertEquals("single letters", "AZ", EncryptDecrypt.decrypt("1 26"));
        });

        runner.test("accepts surrounding and repeated whitespace", () -> {
            TestRunner.assertEquals("mixed separators", "AZBY", EncryptDecrypt.decrypt("  1\t26\n2  25  "));
        });

        runner.test("decodes empty or blank text to an empty string", () -> {
            TestRunner.assertEquals("empty input", "", EncryptDecrypt.decrypt(""));
            TestRunner.assertEquals("blank input", "", EncryptDecrypt.decrypt("   \t "));
        });

        runner.test("rejects numbers outside the alphabet", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("0"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("27"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("1 27 3"));
        });

        runner.test("rejects tokens that are not positive whole numbers", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("abc"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("1 x 2"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("-1"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> EncryptDecrypt.decrypt("1.5"));
        });

        System.exit(runner.summary());
    }
}
