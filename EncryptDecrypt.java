import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Original entry point and a Latin A1Z26 facade. New code can call
 * {@link A1Z26}, {@link ShiftCipher}, {@link AffineCipher} and
 * {@link VigenereCipher} directly; all command-line handling lives in
 * {@link Cli}.
 */
public class EncryptDecrypt {

    /**
     * Creates an instance of the facade; all methods are static.
     */
    public EncryptDecrypt() {
    }

    /**
     * Encodes Latin letters as alphabet positions.
     *
     * @param text text whose Latin letters are encoded
     * @return space-separated positions
     * @see A1Z26#encode(String)
     */
    public static String encrypt(String text) {
        return A1Z26.encode(text);
    }

    /**
     * Decodes Latin alphabet positions to uppercase letters.
     *
     * @param text numbers from 1 through 26
     * @return decoded uppercase Latin letters
     * @see A1Z26#decode(String)
     */
    public static String decrypt(String text) {
        return A1Z26.decode(text);
    }

    /**
     * Runs the CLI with UTF-8 console streams and exits with its status when
     * the status is non-zero.
     *
     * @param args command and options; an empty array starts interactive mode
     */
    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8);
        int exitCode = Cli.run(args, in, out, err);
        out.flush();
        err.flush();
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
