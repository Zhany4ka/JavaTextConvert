public final class A1Z26Test {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("A1Z26");

        runner.test("encodes letters as 1-based positions", () -> {
            TestRunner.assertEquals("simple word", "8 5 12 12 15", A1Z26.encode("Hello"));
            TestRunner.assertEquals("alphabet ends", "1 26 2 25", A1Z26.encode("AZ BY!"));
        });

        runner.test("treats upper and lower case letters alike", () -> {
            TestRunner.assertEquals("mixed case", "1 26 2 25", A1Z26.encode("aZ bY"));
        });

        runner.test("skips characters outside the English alphabet", () -> {
            TestRunner.assertEquals("digits and punctuation", "", A1Z26.encode("123 !?"));
            TestRunner.assertEquals("accented and Cyrillic letters", "", A1Z26.encode("\u00e9 \u041f\u0440\u0438\u0432\u0435\u0442"));
            TestRunner.assertEquals("emoji", "1 2", A1Z26.encode("a\uD83D\uDE00b"));
        });

        runner.test("encodes empty text to an empty string", () -> {
            TestRunner.assertEquals("empty input", "", A1Z26.encode(""));
        });

        runner.test("decodes positions to uppercase letters", () -> {
            TestRunner.assertEquals("encoded phrase", "AZBY", A1Z26.decode("1 26 2 25"));
            TestRunner.assertEquals("single letters", "AZ", A1Z26.decode("1 26"));
        });

        runner.test("accepts surrounding and repeated whitespace", () -> {
            TestRunner.assertEquals("mixed separators", "AZBY", A1Z26.decode("  1\t26\n2  25  "));
        });

        runner.test("decodes empty or blank text to an empty string", () -> {
            TestRunner.assertEquals("empty input", "", A1Z26.decode(""));
            TestRunner.assertEquals("blank input", "", A1Z26.decode("   \t "));
        });

        runner.test("rejects numbers outside the alphabet", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("0"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("27"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("1 27 3"));
        });

        runner.test("rejects tokens that are not positive whole numbers", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("abc"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("1 x 2"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("-1"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("1.5"));
        });

        System.exit(runner.summary());
    }
}
