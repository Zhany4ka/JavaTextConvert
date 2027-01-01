import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

public final class CliTest {

    private static final String TEXT_PROMPT = "Enter text to encrypt or decrypt: ";
    private static final String ACTION_PROMPT = "Enter 'encrypt' or 'decrypt': ";

    public static void main(String[] args) {
        TestRunner runner = new TestRunner("CLI");

        runner.test("encodes text from arguments", () -> {
            Result result = run("", "encode", "AZ BY!");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "1 26 2 25\n", result.out());
            TestRunner.assertEquals("stderr", "", result.err());
        });

        runner.test("joins several text arguments with single spaces", () -> {
            Result result = run("", "encode", "Hello", "World");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "8 5 12 12 15 23 15 18 12 4\n", result.out());
        });

        runner.test("keeps the encrypt and decrypt aliases", () -> {
            TestRunner.assertEquals("encrypt alias", "1 26\n", run("", "encrypt", "az").out());
            TestRunner.assertEquals("decrypt alias", "AZ\n", run("", "decrypt", "1 26").out());
        });

        runner.test("decodes text with common separators", () -> {
            Result result = run("", "decode", "1, 26; 2/25");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "AZBY\n", result.out());
        });

        runner.test("reads and transforms standard input line by line", () -> {
            Result encoded = run("Ab\nCd!\n\n", "encode");
            TestRunner.assertEquals("encode exit code", 0, encoded.exitCode());
            TestRunner.assertEquals("encode stdout", "1 2\n3 4\n\n", encoded.out());
            TestRunner.assertEquals("encode stderr", "", encoded.err());

            Result decoded = run("1 2\n3 4\n\n", "decode");
            TestRunner.assertEquals("decode exit code", 0, decoded.exitCode());
            TestRunner.assertEquals("decode stdout", "AB\nCD\n\n", decoded.out());
        });

        runner.test("treats empty standard input as no work", () -> {
            Result result = run("", "encode");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "", result.out());
            TestRunner.assertEquals("stderr", "", result.err());
        });

        runner.test("reports invalid data with exit code 1", () -> {
            Result result = run("", "decode", "27");
            TestRunner.assertEquals("exit code", 1, result.exitCode());
            TestRunner.assertEquals("stdout", "", result.out());
            TestRunner.assertEquals("stderr", "Invalid token '27': expected a number from 1 to 26.\n", result.err());
        });

        runner.test("stops processing standard input at the first invalid line", () -> {
            Result result = run("1\nbad\n2\n", "decode");
            TestRunner.assertEquals("exit code", 1, result.exitCode());
            TestRunner.assertEquals("stdout", "A\n", result.out());
            TestRunner.assertEquals("stderr", "Invalid token 'bad': expected a number from 1 to 26.\n", result.err());
        });

        runner.test("rejects an unknown command with exit code 2", () -> {
            Result result = run("", "frobnicate");
            TestRunner.assertEquals("exit code", 2, result.exitCode());
            TestRunner.assertEquals("stdout", "", result.out());
            TestRunner.assertEquals("stderr",
                    "Unknown command 'frobnicate'. Available commands: encode, encrypt, decode, decrypt, shift, unshift.\n",
                    result.err());
        });

        runner.test("shifts and unshifts text from arguments", () -> {
            Result shifted = run("", "shift", "3", "Hello,", "World!");
            TestRunner.assertEquals("shift exit code", 0, shifted.exitCode());
            TestRunner.assertEquals("shift stdout", "Khoor, Zruog!\n", shifted.out());
            TestRunner.assertEquals("shift stderr", "", shifted.err());

            Result unshifted = run("", "unshift", "3", "Khoor, Zruog!");
            TestRunner.assertEquals("unshift exit code", 0, unshifted.exitCode());
            TestRunner.assertEquals("unshift stdout", "Hello, World!\n", unshifted.out());
            TestRunner.assertEquals("unshift stderr", "", unshifted.err());
        });

        runner.test("accepts negative and wrapping shift keys", () -> {
            TestRunner.assertEquals("negative key", "ZY\n", run("", "shift", "-1", "AZ").out());
            TestRunner.assertEquals("full alphabet", "AZ\n", run("", "shift", "26", "AZ").out());
            TestRunner.assertEquals("two turns", "AZ\n", run("", "shift", "52", "AZ").out());
            TestRunner.assertEquals("unshift by a negative key", "BC\n", run("", "unshift", "-1", "AB").out());
        });

        runner.test("shifts standard input line by line", () -> {
            Result result = run("Ab\nCd!\n\n", "shift", "1");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "Bc\nDe!\n\n", result.out());
            TestRunner.assertEquals("stderr", "", result.err());
        });

        runner.test("reports missing or non-integer shift keys with exit code 2", () -> {
            Result missing = run("", "shift");
            TestRunner.assertEquals("missing exit code", 2, missing.exitCode());
            TestRunner.assertEquals("missing stdout", "", missing.out());
            TestRunner.assertEquals("missing stderr",
                    "Missing key for 'shift'. Usage: shift <key> [text...]\n", missing.err());

            Result notANumber = run("", "unshift", "abc", "Hello");
            TestRunner.assertEquals("non-integer exit code", 2, notANumber.exitCode());
            TestRunner.assertEquals("non-integer stdout", "", notANumber.out());
            TestRunner.assertEquals("non-integer stderr",
                    "Invalid key 'abc' for 'unshift': expected an integer.\n", notANumber.err());

            Result overflow = run("", "shift", "999999999999", "Hello");
            TestRunner.assertEquals("overflow exit code", 2, overflow.exitCode());
            TestRunner.assertEquals("overflow stdout", "", overflow.out());
            TestRunner.assertEquals("overflow stderr",
                    "Invalid key '999999999999' for 'shift': expected an integer.\n", overflow.err());
        });

        runner.test("selects the Cyrillic alphabet for every command", () -> {
            TestRunner.assertEquals("encode", "17 18 10 3 6 20\n",
                    run("", "--alphabet", "cyrillic", "encode", "Привет").out());
            TestRunner.assertEquals("decode", "ПРИВЕТ\n",
                    run("", "--alphabet", "cyrillic", "decode", "17, 18; 10 / 3, 6, 20").out());
            TestRunner.assertEquals("shift", "Рсйгёу\n",
                    run("", "--alphabet", "cyrillic", "shift", "1", "Привет").out());
            TestRunner.assertEquals("unshift", "Привет\n",
                    run("", "--alphabet", "cyrillic", "unshift", "1", "Рсйгёу").out());
        });

        runner.test("accepts alphabet options before or after the command", () -> {
            TestRunner.assertEquals("after command", "17 18 10 3 6 20\n",
                    run("", "encode", "--alphabet", "cyrillic", "Привет").out());
            TestRunner.assertEquals("short option", "17 18 10 3 6 20\n",
                    run("", "-a", "cyrillic", "encode", "Привет").out());
            TestRunner.assertEquals("equals form", "17 18 10 3 6 20\n",
                    run("", "encode", "--alphabet=cyrillic", "Привет").out());
            TestRunner.assertEquals("case-insensitive name", "17 18 10 3 6 20\n",
                    run("", "--alphabet", "CYRILLIC", "encode", "Привет").out());
            TestRunner.assertEquals("last option wins", "\n",
                    run("", "--alphabet", "cyrillic", "-a", "latin", "encode", "Привет").out());
        });

        runner.test("uses the Latin alphabet by default", () -> {
            TestRunner.assertEquals("Cyrillic is skipped", "\n", run("", "encode", "Привет").out());
            TestRunner.assertEquals("Latin positions", "QRJCFT\n",
                    run("", "decode", "17 18 10 3 6 20").out());
        });

        runner.test("applies the alphabet option to standard input", () -> {
            Result result = run("Привет\nмир\n", "--alphabet", "cyrillic", "encode");
            TestRunner.assertEquals("exit code", 0, result.exitCode());
            TestRunner.assertEquals("stdout", "17 18 10 3 6 20\n14 10 18\n", result.out());
            TestRunner.assertEquals("stderr", "", result.err());
        });

        runner.test("reports alphabet option errors with exit code 2", () -> {
            Result missing = run("", "encode", "--alphabet");
            TestRunner.assertEquals("missing exit code", 2, missing.exitCode());
            TestRunner.assertEquals("missing stdout", "", missing.out());
            TestRunner.assertEquals("missing stderr",
                    "Missing value for '--alphabet'. Expected 'latin' or 'cyrillic'.\n", missing.err());

            Result missingShort = run("", "-a");
            TestRunner.assertEquals("missing short exit code", 2, missingShort.exitCode());
            TestRunner.assertEquals("missing short stderr",
                    "Missing value for '-a'. Expected 'latin' or 'cyrillic'.\n", missingShort.err());

            Result unknown = run("", "--alphabet", "greek", "encode", "A");
            TestRunner.assertEquals("unknown exit code", 2, unknown.exitCode());
            TestRunner.assertEquals("unknown stdout", "", unknown.out());
            TestRunner.assertEquals("unknown stderr",
                    "Unknown alphabet 'greek'. Expected 'latin' or 'cyrillic'.\n", unknown.err());

            Result empty = run("", "--alphabet=", "encode", "A");
            TestRunner.assertEquals("empty exit code", 2, empty.exitCode());
            TestRunner.assertEquals("empty stderr",
                    "Missing value for '--alphabet'. Expected 'latin' or 'cyrillic'.\n", empty.err());
        });

        runner.test("rejects unknown options and missing commands", () -> {
            Result unknownOption = run("", "encode", "--bogus", "A");
            TestRunner.assertEquals("option exit code", 2, unknownOption.exitCode());
            TestRunner.assertEquals("option stdout", "", unknownOption.out());
            TestRunner.assertEquals("option stderr", "Unknown option '--bogus'.\n", unknownOption.err());

            Result missingCommand = run("", "--alphabet", "cyrillic");
            TestRunner.assertEquals("command exit code", 2, missingCommand.exitCode());
            TestRunner.assertEquals("command stdout", "", missingCommand.out());
            TestRunner.assertEquals("command stderr", "Missing command.\n", missingCommand.err());
        });

        runner.test("treats arguments after -- as literal text", () -> {
            TestRunner.assertEquals("dash-prefixed text", "1 2 3\n",
                    run("", "encode", "--", "-ABC-").out());
            Result optionText = run("", "decode", "--", "--alphabet");
            TestRunner.assertEquals("option-looking text exit code", 1, optionText.exitCode());
            TestRunner.assertEquals("option-looking text stdout", "", optionText.out());
            TestRunner.assertEquals("option-looking text stderr",
                    "Invalid token '--alphabet': expected a number from 1 to 26.\n", optionText.err());
            TestRunner.assertEquals("command after --", "1 26\n",
                    run("", "--", "encode", "AZ").out());
            TestRunner.assertEquals("negative key after --", "ZY\n",
                    run("", "shift", "--", "-1", "AZ").out());
        });

        runner.test("runs the interactive prompt when no arguments are given", () -> {
            Result encrypt = run("AZ BY!\nencrypt\n");
            TestRunner.assertEquals("encrypt exit code", 0, encrypt.exitCode());
            TestRunner.assertEquals("encrypt stdout",
                    TEXT_PROMPT + ACTION_PROMPT + "1 26 2 25\n", encrypt.out());
            TestRunner.assertEquals("encrypt stderr", "", encrypt.err());

            Result decrypt = run(" 1 26 \n  DeCrYpT  \n");
            TestRunner.assertEquals("decrypt exit code", 0, decrypt.exitCode());
            TestRunner.assertEquals("decrypt stdout",
                    TEXT_PROMPT + ACTION_PROMPT + "AZ\n", decrypt.out());
        });

        runner.test("reports an invalid interactive action with exit code 2", () -> {
            Result result = run("hello\nshout\n");
            TestRunner.assertEquals("exit code", 2, result.exitCode());
            TestRunner.assertEquals("stdout", TEXT_PROMPT + ACTION_PROMPT, result.out());
            TestRunner.assertEquals("stderr", "Invalid action. Enter 'encrypt' or 'decrypt'.\n", result.err());
        });

        runner.test("reports invalid interactive data with exit code 1", () -> {
            Result result = run("27\ndecrypt\n");
            TestRunner.assertEquals("exit code", 1, result.exitCode());
            TestRunner.assertEquals("stdout", TEXT_PROMPT + ACTION_PROMPT, result.out());
            TestRunner.assertEquals("stderr", "Invalid token '27': expected a number from 1 to 26.\n", result.err());
        });

        runner.test("returns quietly when interactive input ends early", () -> {
            Result beforeText = run("");
            TestRunner.assertEquals("before text exit code", 0, beforeText.exitCode());
            TestRunner.assertEquals("before text stdout", TEXT_PROMPT, beforeText.out());
            TestRunner.assertEquals("before text stderr", "", beforeText.err());

            Result beforeAction = run("hello\n");
            TestRunner.assertEquals("before action exit code", 0, beforeAction.exitCode());
            TestRunner.assertEquals("before action stdout", TEXT_PROMPT + ACTION_PROMPT, beforeAction.out());
            TestRunner.assertEquals("before action stderr", "", beforeAction.err());
        });

        System.exit(runner.summary());
    }

    private static Result run(String stdin, String... args) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            BufferedReader in = new BufferedReader(new StringReader(stdin));
            exitCode = Cli.run(args, in, out, err);
            out.flush();
            err.flush();
        }
        return new Result(exitCode, normalize(outBytes.toString(StandardCharsets.UTF_8)),
                normalize(errBytes.toString(StandardCharsets.UTF_8)));
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n");
    }

    private record Result(int exitCode, String out, String err) {
    }
}
