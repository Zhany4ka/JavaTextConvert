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

        runner.test("encodes Cyrillic letters with their own positions", () -> {
            TestRunner.assertEquals("Russian word", "17 18 10 3 6 20", A1Z26.encode("Привет", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Ё is the seventh letter", "7 7", A1Z26.encode("Ёё", Alphabet.CYRILLIC));
            TestRunner.assertEquals("alphabet ends", "1 33", A1Z26.encode("Ая", Alphabet.CYRILLIC));
        });

        runner.test("keeps Latin and Cyrillic alphabets separate", () -> {
            TestRunner.assertEquals("Latin ignored by Cyrillic", "17 18 10 3 6 20",
                    A1Z26.encode("Привет Hello", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Cyrillic ignored by Latin", "8 5 12 12 15",
                    A1Z26.encode("Привет Hello", Alphabet.LATIN));
            TestRunner.assertEquals("Cyrillic alone with Latin", "", A1Z26.encode("Привет"));
        });

        runner.test("decodes Cyrillic positions to uppercase letters", () -> {
            TestRunner.assertEquals("Russian word", "ПРИВЕТ", A1Z26.decode("17 18 10 3 6 20", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Ё and Я", "ЁЯ", A1Z26.decode("7 33", Alphabet.CYRILLIC));
            TestRunner.assertEquals("position 27 exists only in Cyrillic", "Щ", A1Z26.decode("27", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Latin letters come from the Latin alphabet", "АШ", A1Z26.decode("1 26", Alphabet.CYRILLIC));
        });

        runner.test("validates positions against the selected alphabet", () -> {
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("34", Alphabet.CYRILLIC));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("27"));
            TestRunner.assertThrows(IllegalArgumentException.class, () -> A1Z26.decode("0", Alphabet.CYRILLIC));
        });

        runner.test("rejects missing arguments", () -> {
            TestRunner.assertThrows(NullPointerException.class, () -> A1Z26.encode(null));
            TestRunner.assertThrows(NullPointerException.class, () -> A1Z26.encode("A", null));
            TestRunner.assertThrows(NullPointerException.class, () -> A1Z26.decode(null));
            TestRunner.assertThrows(NullPointerException.class, () -> A1Z26.decode("1", null));
        });

        runner.test("names the invalid token and the valid range in errors", () -> {
            IllegalArgumentException tooLarge = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("1 27 3"));
            TestRunner.assertEquals("number above range",
                    "Invalid token '27': expected a number from 1 to 26.", tooLarge.getMessage());

            IllegalArgumentException notANumber = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("1 x 2"));
            TestRunner.assertEquals("non-numeric token",
                    "Invalid token 'x': expected a number from 1 to 26.", notANumber.getMessage());

            IllegalArgumentException cyrillicTooLarge = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("34", Alphabet.CYRILLIC));
            TestRunner.assertEquals("Cyrillic range",
                    "Invalid token '34': expected a number from 1 to 33.", cyrillicTooLarge.getMessage());

            IllegalArgumentException overflow = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("999999999999"));
            TestRunner.assertTrue("long token is still named", overflow.getMessage().contains("999999999999"));
        });

        runner.test("accepts commas, semicolons and slashes between numbers", () -> {
            TestRunner.assertEquals("mixed separators", "AZBY", A1Z26.decode("1, 26; 2/25"));
            TestRunner.assertEquals("commas only", "AZBY", A1Z26.decode("1,26,2,25"));
            TestRunner.assertEquals("surrounding whitespace", "AZBY", A1Z26.decode(" 1 , 26 ; 2 / 25 "));
            TestRunner.assertEquals("Cyrillic", "ПРИВ", A1Z26.decode("17, 18; 10 / 3", Alphabet.CYRILLIC));
        });

        runner.test("ignores repeated, leading and trailing separators", () -> {
            TestRunner.assertEquals("repeated commas", "AZBY", A1Z26.decode("1,,26,,2,,25"));
            TestRunner.assertEquals("leading and trailing separators", "AZBY", A1Z26.decode(", 1, 26; 2 / 25,"));
            TestRunner.assertEquals("only separators", "", A1Z26.decode(" , ; / "));
        });

        runner.test("does not treat other punctuation as a separator", () -> {
            IllegalArgumentException hyphen = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("1-2"));
            TestRunner.assertTrue("hyphenated token is reported", hyphen.getMessage().contains("'1-2'"));
            IllegalArgumentException period = TestRunner.assertThrows(
                    IllegalArgumentException.class, () -> A1Z26.decode("1.5"));
            TestRunner.assertTrue("decimal token is reported", period.getMessage().contains("'1.5'"));
        });

        System.exit(runner.summary());
    }
}
