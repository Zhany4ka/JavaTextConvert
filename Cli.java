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

    private Cli() {
    }

    /**
     * Runs one CLI invocation and returns the process exit code: 0 on success,
     * 1 for invalid input data or an I/O failure, 2 for a usage error.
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
            if (!optionsEnded && (argument.equals("--alphabet") || argument.equals("-a"))) {
                if (index + 1 >= args.length) {
                    err.println("Missing value for '" + argument + "'. Expected 'latin' or 'cyrillic'.");
                    return 2;
                }
                String value = args[++index];
                Alphabet parsed = parseAlphabet(value);
                if (parsed == null) {
                    err.println("Unknown alphabet '" + value + "'. Expected 'latin' or 'cyrillic'.");
                    return 2;
                }
                alphabet = parsed;
                continue;
            }
            if (!optionsEnded && argument.startsWith("--alphabet=")) {
                String value = argument.substring("--alphabet=".length());
                Alphabet parsed = value.isEmpty() ? null : parseAlphabet(value);
                if (parsed == null) {
                    err.println(value.isEmpty()
                            ? "Missing value for '--alphabet'. Expected 'latin' or 'cyrillic'."
                            : "Unknown alphabet '" + value + "'. Expected 'latin' or 'cyrillic'.");
                    return 2;
                }
                alphabet = parsed;
                continue;
            }
            if (!optionsEnded && argument.startsWith("-") && argument.length() > 1
                    && !isNegativeInteger(argument)) {
                err.println("Unknown option '" + argument + "'.");
                return 2;
            }
            positional.add(argument);
        }
        if (positional.isEmpty()) {
            err.println("Missing command.");
            return 2;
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
            default:
                err.println("Unknown command '" + command
                        + "'. Available commands: encode, encrypt, decode, decrypt, shift, unshift.");
                return 2;
        }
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
            err.println("Missing key for '" + command + "'. Usage: " + command + " <key> [text...]");
            return 2;
        }
        int key;
        try {
            key = Integer.parseInt(textArgs[0]);
        } catch (NumberFormatException exception) {
            err.println("Invalid key '" + textArgs[0] + "' for '" + command + "': expected an integer.");
            return 2;
        }
        String[] remaining = Arrays.copyOfRange(textArgs, 1, textArgs.length);
        return runTransform(remaining, in, out, err,
                line -> reverse
                        ? ShiftCipher.unshift(line, key, alphabet)
                        : ShiftCipher.shift(line, key, alphabet));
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
