import java.io.BufferedReader;
import java.io.InputStreamReader;

public class EncryptDecrypt {

    public static String encrypt(String text) {
        return A1Z26.encode(text);
    }

    public static String decrypt(String text) {
        return A1Z26.decode(text);
    }

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        int exitCode = Cli.run(args, in, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
