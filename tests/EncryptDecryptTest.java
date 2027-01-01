public final class EncryptDecryptTest {

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("EncryptDecrypt");

        runner.test("keeps the public encrypt API", () -> {
            TestRunner.assertEquals("simple word", "8 5 12 12 15", EncryptDecrypt.encrypt("Hello"));
            TestRunner.assertEquals("alphabet ends", "1 26 2 25", EncryptDecrypt.encrypt("AZ BY!"));
        });

        runner.test("keeps the public decrypt API", () -> {
            TestRunner.assertEquals("encoded phrase", "AZBY", EncryptDecrypt.decrypt("1 26 2 25"));
        });

        System.exit(runner.summary());
    }
}
