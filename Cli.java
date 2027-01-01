import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Command-line front end for the text conversion tools.
 */
public final class Cli {

    static final String USAGE = String.join(System.lineSeparator(),
            "JavaTextConvert - convert text with alphabet positions",
            "",
            "Usage:",
            "  java EncryptDecrypt                                  interactive A1Z26 mode",
            "  java EncryptDecrypt <command> [options] [text...]    run one command",
            "  java EncryptDecrypt <command> [options]              read lines from standard input",
            "",
            "Commands:",
            "  encode, encrypt        Encode letters as 1-based alphabet positions (A1Z26)",
            "  decode, decrypt        Decode position numbers back to uppercase letters",
            "  shift <key>            Caesar-shift letters by <key>, preserving case",
            "  unshift <key>          Undo a Caesar shift by <key>",
            "  affine <a> <b>         Encrypt with (a * x + b) mod alphabet size",
            "  unaffine <a> <b>       Decrypt an affine cipher with a and b",
            "  vigenere <key>         Encrypt with a repeating key of alphabet letters",
            "  unvigenere <key>       Decrypt a Vigenere cipher with the same key",
            "  help                   Show this help",
            "",
            "Options:",
            "  -a, --alphabet <name>  latin (26 letters, default) or cyrillic (33 letters)",
            "  -h, --help             Show this help",
            "  --                     Treat all following arguments as text",
            "",
            "If no text arguments follow the command and its key(s), lines are read",
            "from standard input. Text arguments are joined with single spaces.",
            "Non-alphabet characters are preserved by shift/unshift/affine and skipped",
            "by encode. Decode accepts numbers separated by whitespace, commas,",
            "semicolons or slashes. Affine key 'a' must be coprime with the alphabet",
            "size; 'b' may be any integer. Vigenere keys must be non-empty and contain",
            "only letters of the selected alphabet.",
            "",
            "Exit status: 0 success, 1 invalid input data or I/O error, 2 usage error.");

    private Cli() {
    }

    /**
     * Runs one CLI invocation and returns the process exit code: 0 on success,
     * 1 for invalid input data or an I/O failure, 2 for a usage error.
     *
     * @param args command, options, keys and optional text (empty for interactive mode)
     * @param in source of standard-input lines
     * @param out destination for results and prompts
     * @param err destination for error messages
     * @return the exit code for this invocation
     */
    public static int run(String[] args, BufferedReader in, PrintStream out, PrintStream err) {
        if (args.length == 0) {
            return runInteractive(in, out, err);
        }
        Alphabet alphabet = Alphabet.LATIN;
        List<String> positional = new ArrayList<>();
        boolean optionsEnded = false;
        for (int index = 0; index < args.length; index++) {
            String argument = args[index];
            if (!optionsEnded && argument.equals("--")) {
                optionsEnded = true;
                continue;
            }
            if (!optionsEnded && (argument.equals("--help") || argument.equals("-h"))) {
                out.print(USAGE);
                return 0;
            }
            if (!optionsEnded && (argument.equals("--alphabet") || argument.equals("-a"))) {
                if (index + 1 >= args.length) {
                    return usageError(err, "Missing value for '" + argument
                            + "'. Expected 'latin' or 'cyrillic'.");
                }
                String value = args[++index];
                Alphabet parsed = parseAlphabet(value);
                if (parsed == null) {
                    return usageError(err, "Unknown alphabet '" + value
                            + "'. Expected 'latin' or 'cyrillic'.");
                }
                alphabet = parsed;
                continue;
            }
            if (!optionsEnded && argument.startsWith("--alphabet=")) {
                String value = argument.substring("--alphabet=".length());
                Alphabet parsed = value.isEmpty() ? null : parseAlphabet(value);
                if (parsed == null) {
                    return usageError(err, value.isEmpty()
                            ? "Missing value for '--alphabet'. Expected 'latin' or 'cyrillic'."
                            : "Unknown alphabet '" + value + "'. Expected 'latin' or 'cyrillic'.");
                }
                alphabet = parsed;
                continue;
            }
            if (!optionsEnded && argument.startsWith("-") && argument.length() > 1
                    && !isNegativeInteger(argument)) {
                return usageError(err, "Unknown option '" + argument + "'.");
            }
            positional.add(argument);
        }
        if (positional.isEmpty()) {
            return usageError(err, "Missing command.");
        }
        String command = positional.get(0);
        String[] textArgs = positional.subList(1, positional.size()).toArray(new String[0]);
        Alphabet selectedAlphabet = alphabet;
        switch (command) {
            case "encode":
            case "encrypt":
                return runTransform(textArgs, in, out, err, line -> A1Z26.encode(line, selectedAlphabet));
            case "decode":
            case "decrypt":
                return runTransform(textArgs, in, out, err, line -> A1Z26.decode(line, selectedAlphabet));
            case "shift":
                return runKeyed(textArgs, in, out, err, false, command, selectedAlphabet);
            case "unshift":
                return runKeyed(textArgs, in, out, err, true, command, selectedAlphabet);
            case "affine":
                return runPairKeyed(textArgs, in, out, err, command, selectedAlphabet, false);
            case "unaffine":
                return runPairKeyed(textArgs, in, out, err, command, selectedAlphabet, true);
            case "vigenere":
                return runVigenere(textArgs, in, out, err, command, selectedAlphabet, false);
            case "unvigenere":
                return runVigenere(textArgs, in, out, err, command, selectedAlphabet, true);
            case "help":
                out.print(USAGE);
                return 0;
            default:
                return usageError(err, "Unknown command '" + command + "'.");
        }
    }

    private static int usageError(PrintStream err, String message) {
        err.println(message);
        err.println("Run with --help for usage.");
        return 2;
    }

    private static Alphabet parseAlphabet(String value) {
        switch (value.toLowerCase(Locale.ROOT)) {
            case "latin":
                return Alphabet.LATIN;
            case "cyrillic":
                return Alphabet.CYRILLIC;
            default:
                return null;
        }
    }

    private static boolean isNegativeInteger(String value) {
        if (value.length() < 2 || value.charAt(0) != '-') {
            return false;
        }
        for (int index = 1; index < value.length(); index++) {
            char digit = value.charAt(index);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    private static int runKeyed(String[] textArgs, BufferedReader in, PrintStream out, PrintStream err,
                                boolean reverse, String command, Alphabet alphabet) {
        if (textArgs.length == 0) {
            return usageError(err, "Missing key for '" + command + "'.");
        }
        int key;
        try {
            key = Integer.parseInt(textArgs[0]);
        } catch (NumberFormatException exception) {
            return usageError(err,
                    "Invalid key '" + textArgs[0] + "' for '" + command + "': expected an integer.");
        }
        String[] remaining = Arrays.copyOfRange(textArgs, 1, textArgs.length);
        return runTransform(remaining, in, out, err,
                line -> reverse
                        ? ShiftCipher.unshift(line, key, alphabet)
                        : ShiftCipher.shift(line, key, alphabet));
    }

    private static int runPairKeyed(String[] textArgs, BufferedReader in, PrintStream out, PrintStream err,
                                    String command, Alphabet alphabet, boolean reverse) {
        if (textArgs.length < 2) {
            return usageError(err,
                    "Missing keys for '" + command + "'. Usage: " + command + " <a> <b> [text...]");
        }
        int[] keys = new int[2];
        for (int index = 0; index < keys.length; index++) {
            try {
                keys[index] = Integer.parseInt(textArgs[index]);
            } catch (NumberFormatException exception) {
                return usageError(err,
                        "Invalid key '" + textArgs[index] + "' for '" + command + "': expected an integer.");
            }
        }
        try {
            AffineCipher.validateKey(keys[0], alphabet);
        } catch (IllegalArgumentException exception) {
            return usageError(err, exception.getMessage());
        }
        int a = keys[0];
        int b = keys[1];
        String[] remaining = Arrays.copyOfRange(textArgs, 2, textArgs.length);
        return runTransform(remaining, in, out, err,
                line -> reverse
                        ? AffineCipher.decrypt(line, a, b, alphabet)
                        : AffineCipher.encrypt(line, a, b, alphabet));
    }

    private static int runVigenere(String[] textArgs, BufferedReader in, PrintStream out, PrintStream err,
                                   String command, Alphabet alphabet, boolean reverse) {
        if (textArgs.length == 0) {
            return usageError(err, "Missing key for '" + command + "'.");
        }
        String key = textArgs[0];
        try {
            VigenereCipher.validateKey(key, alphabet);
        } catch (IllegalArgumentException exception) {
            return usageError(err, exception.getMessage());
        }
        String[] remaining = Arrays.copyOfRange(textArgs, 1, textArgs.length);
        return runTransform(remaining, in, out, err,
                line -> reverse
                        ? VigenereCipher.decrypt(line, key, alphabet)
                        : VigenereCipher.encrypt(line, key, alphabet));
    }

    private static int runTransform(String[] textArgs, BufferedReader in, PrintStream out, PrintStream err,
                                    LineTransform transform) {
        try {
            if (textArgs.length > 0) {
                out.println(transform.apply(String.join(" ", textArgs)));
                return 0;
            }
            String line;
            while ((line = in.readLine()) != null) {
                out.println(transform.apply(line));
            }
            return 0;
        } catch (IllegalArgumentException exception) {
            err.println(exception.getMessage());
            return 1;
        } catch (IOException exception) {
            err.println("Error reading standard input: " + exception.getMessage());
            return 1;
        }
    }

    private static int runInteractive(BufferedReader in, PrintStream out, PrintStream err) {
        try {
            out.print("Enter text to encrypt or decrypt: ");
            String text = in.readLine();
            if (text == null) {
                return 0;
            }
            out.print("Enter 'encrypt' or 'decrypt': ");
            String action = in.readLine();
            if (action == null) {
                return 0;
            }
            String normalized = action.trim();
            if (normalized.equalsIgnoreCase("encrypt")) {
                out.println(A1Z26.encode(text));
                return 0;
            }
            if (normalized.equalsIgnoreCase("decrypt")) {
                out.println(A1Z26.decode(text));
                return 0;
            }
            err.println("Invalid action. Enter 'encrypt' or 'decrypt'.");
            return 2;
        } catch (IllegalArgumentException exception) {
            err.println(exception.getMessage());
            return 1;
        } catch (IOException exception) {
            err.println("Error reading standard input: " + exception.getMessage());
            return 1;
        }
    }

    @FunctionalInterface
    private interface LineTransform {
        String apply(String line);
    }
}
