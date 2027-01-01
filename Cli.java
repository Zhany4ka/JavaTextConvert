import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;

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
        String command = args[0];
        String[] textArgs = new String[args.length - 1];
        System.arraycopy(args, 1, textArgs, 0, textArgs.length);
        switch (command) {
            case "encode":
            case "encrypt":
                return runTransform(textArgs, in, out, err, A1Z26::encode);
            case "decode":
            case "decrypt":
                return runTransform(textArgs, in, out, err, A1Z26::decode);
            case "shift":
                return runKeyed(textArgs, in, out, err, false, command);
            case "unshift":
                return runKeyed(textArgs, in, out, err, true, command);
            default:
                err.println("Unknown command '" + command
                        + "'. Available commands: encode, encrypt, decode, decrypt, shift, unshift.");
                return 2;
        }
    }

    private static int runKeyed(String[] textArgs, BufferedReader in, PrintStream out, PrintStream err,
                                boolean reverse, String command) {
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
                line -> reverse ? ShiftCipher.unshift(line, key) : ShiftCipher.shift(line, key));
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
