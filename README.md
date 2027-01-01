# JavaTextConvert

A small Java command-line tool and library for converting text through letter
positions in an alphabet. It provides A1Z26 encoding, a Caesar shift, the
affine cipher and the Vigenère cipher over two alphabets:

| Alphabet | Size | Letters |
| --- | --- | --- |
| Latin (default) | 26 | `ABCDEFGHIJKLMNOPQRSTUVWXYZ` |
| Cyrillic | 33 | `АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ` |

The project is a demonstration and teaching tool. A1Z26 and the classical
ciphers below do not provide real protection for sensitive text.

## Requirements

The project was developed and tested with JDK 26. It uses only the standard
library, and the tests use records, so a JDK 16 or newer is required. The
PowerShell scripts were tested on Windows with Windows PowerShell 5.1 and
need `java` and `javac` on `PATH`; `scripts/build.ps1` also locates the `jar`
tool in `java.home` when it is not on `PATH`.

## Quick start

Compile the sources and start the interactive A1Z26 prompt:

```sh
javac -d out *.java
java -cp out EncryptDecrypt
```

The prompt asks for a text and then for `encrypt` or `decrypt`. Interactive
mode uses A1Z26 with the Latin alphabet. For example, entering `AZ BY!` and
then `encrypt` prints `1 26 2 25`; entering `1 26 2 25` and `decrypt` prints
`AZBY`.

## Command-line usage

```text
java -cp out EncryptDecrypt <command> [options] [text...]
```

| Command | Action |
| --- | --- |
| `encode`, `encrypt` | A1Z26: encode letters as 1-based alphabet positions |
| `decode`, `decrypt` | A1Z26: decode position numbers to uppercase letters |
| `shift <key>` | Caesar shift by `<key>`, preserving case |
| `unshift <key>` | Undo a Caesar shift by `<key>` |
| `affine <a> <b>` | Encrypt with `(a * x + b) mod n` |
| `unaffine <a> <b>` | Decrypt the affine cipher with `a` and `b` |
| `vigenere <key>` | Encrypt with a repeating key of alphabet letters |
| `unvigenere <key>` | Decrypt a Vigenère cipher with the same key |
| `help` | Show the full usage text |

Options:

- `-a`, `--alphabet <name>` selects `latin` (default) or `cyrillic`.
  `--alphabet=<name>` is also accepted. The option may appear before or after
  the command, and the last occurrence wins.
- `-h`, `--help` prints the usage text and exits with status 0.
- `--` ends option parsing; every following argument is treated as text,
  command or key.

A negative integer is treated as text or as a key, not as an option, so
`shift -1 "AZ"` works. Text that looks like an option must follow `--`.
Text arguments are joined with single spaces. When no text arguments are
given, the command reads standard input line by line and prints one result
line per input line. Processing stops at the first invalid line.

### Examples

```sh
java -cp out EncryptDecrypt encode "AZ BY!"                 # 1 26 2 25
java -cp out EncryptDecrypt decode "1, 26; 2/25"            # AZBY
java -cp out EncryptDecrypt --alphabet cyrillic encode "Привет"        # 17 18 10 3 6 20
java -cp out EncryptDecrypt --alphabet cyrillic decode "17 18 10 3 6 20"  # ПРИВЕТ

java -cp out EncryptDecrypt shift 3 "Hello, World!"         # Khoor, Zruog!
java -cp out EncryptDecrypt unshift 3 "Khoor, Zruog!"       # Hello, World!

java -cp out EncryptDecrypt affine 5 8 "AFFINECIPHER"       # IHHWVCSWFRCP
java -cp out EncryptDecrypt unaffine 5 8 "IHHWVCSWFRCP"     # AFFINECIPHER
java -cp out EncryptDecrypt --alphabet cyrillic affine 2 1 "Привет"  # Автекё

java -cp out EncryptDecrypt vigenere LEMON "Attack at dawn!"     # Lxfopv ef rnhr!
java -cp out EncryptDecrypt unvigenere LEMON "Lxfopv ef rnhr!"   # Attack at dawn!
```

Standard input is transformed line by line, which makes the tool easy to use
in a pipeline:

```sh
printf 'Ab\nCd!\n' | java -cp out EncryptDecrypt encode    # 1 2 / 3 4
printf '17 18 10 3 6 20\n' | java -cp out EncryptDecrypt --alphabet cyrillic decode  # ПРИВЕТ
```

### Exit status

| Code | Meaning |
| --- | --- |
| `0` | Success |
| `1` | Invalid input data or an I/O error |
| `2` | Usage error: unknown command or option, missing or invalid key, invalid interactive action |

Error messages go to standard error. Command-line usage errors are followed
by `Run with --help for usage.` Invalid A1Z26 tokens are reported with the
offending token and the valid range for the selected alphabet, for example
`Invalid token '27': expected a number from 1 to 26.`

## Alphabets

Letter lookup is case-insensitive and applies only to the selected alphabet:
Latin letters are skipped or left untouched when the Cyrillic alphabet is
selected, and the other way round. `encode` skips every other character;
`shift`, `unshift`, `affine` and `vigenere` preserve the case of letters and
leave digits, punctuation, whitespace and characters outside the alphabet
unchanged. Supplementary Unicode characters such as emoji pass through the
ciphers unchanged.

The Cyrillic order includes `Ё` as the seventh letter and `Й` as the
eleventh, so position numbers run from 1 (`А`) to 33 (`Я`).

## A1Z26 format

`encode` replaces each Latin letter by its 1-based position (`A` = 1,
`Z` = 26), separated by single spaces. Case is ignored and non-letters are
skipped, so `AZ BY!` becomes `1 26 2 25` and `decode` returns `AZBY`.

`decode` returns uppercase letters and accepts numbers separated by
whitespace, commas, semicolons or slashes. Repeated, leading and trailing
separators are ignored, and numbers may have leading zeros (`01` is `A`).
An empty or blank input decodes to an empty string. Any other token is
rejected, including numbers outside the alphabet range.

A1Z26 loses the case and the layout of the original text. Old concatenated
outputs without separators are ambiguous; re-encode the original letters to
get the space-separated format.

## Ciphers

- **Caesar shift**: `shift` adds the key to each letter position and
  `unshift` subtracts it. Keys are reduced modulo the alphabet size with
  `floorMod`, so zero, negative and very large keys work. `shift 0` is the
  identity, and `unshift` is the inverse of `shift` for both alphabets.
- **Affine cipher**: for a letter at zero-based position `x`,
  `E(x) = (a * x + b) mod n` and `D(y) = a⁻¹ * (y - b) mod n`, where `n` is
  the alphabet size. The multiplier `a` must be coprime with `n`; otherwise
  the command fails with a message naming `a` and `n`. `b` may be any
  integer. `a = 1` gives the same result as a Caesar shift by `b`.
- **Vigenère cipher**: the key must be non-empty and contain only letters of
  the selected alphabet. Each key letter adds its zero-based alphabet
  position as a shift; the key repeats and advances only on alphabet letters.
  Punctuation, digits and spaces are preserved and do not consume key
  characters. Key case does not matter. A single-letter key is equivalent to
  the matching Caesar shift.

Both alphabets are available for every cipher. A `shift` or `affine` key that
is too large for an `int` is a usage error.

## Library API

The classes live in the default package so the project can be compiled with
`javac -d out *.java`. All conversion methods are static and throw
`NullPointerException` for missing required arguments. Invalid keys and
invalid A1Z26 tokens throw `IllegalArgumentException`.

| Class | Public methods |
| --- | --- |
| `Alphabet` | `LATIN`, `CYRILLIC`; `size()`, `indexOf(char)`, `letterAt(int)` |
| `A1Z26` | `encode(String[, Alphabet])`, `decode(String[, Alphabet])` |
| `ShiftCipher` | `shift(String, int[, Alphabet])`, `unshift(String, int[, Alphabet])` |
| `AffineCipher` | `encrypt(String, int a, int b[, Alphabet])`, `decrypt(String, int a, int b[, Alphabet])`, `validateKey(int a, Alphabet)` |
| `VigenereCipher` | `encrypt(String, String key[, Alphabet])`, `decrypt(String, String key[, Alphabet])`, `validateKey(String key, Alphabet)` |
| `EncryptDecrypt` | legacy Latin A1Z26 facade: `encrypt(String)`, `decrypt(String)`, and `main` |
| `Cli` | `run(String[] args, BufferedReader in, PrintStream out, PrintStream err)` returns an exit code |

`Alphabet.indexOf(char)` returns a zero-based letter index or `-1`;
`Alphabet.letterAt(int)` returns the uppercase letter and rejects indexes
outside the alphabet. The overloads without an `Alphabet` use `LATIN`.

```java
String numbers = A1Z26.encode("AZ BY!");                              // "1 26 2 25"
String text = A1Z26.decode(numbers);                                   // "AZBY"
String shifted = ShiftCipher.shift("Hello, World!", 3);                // "Khoor, Zruog!"
String affine = AffineCipher.encrypt("AFFINECIPHER", 5, 8);            // "IHHWVCSWFRCP"
String vigenere = VigenereCipher.encrypt("Attack at dawn!", "LEMON");  // "Lxfopv ef rnhr!"
String russian = A1Z26.encode("Привет", Alphabet.CYRILLIC);            // "17 18 10 3 6 20"
```

`Cli.run` takes its input and output streams as arguments, so the whole
command-line interface can be tested without starting a process. The
`EncryptDecrypt` class keeps the original `encrypt` and `decrypt` entry
points and delegates them to `A1Z26`.

## Project layout

```text
*.java       library classes, the CLI and the EncryptDecrypt entry point
tests/       dependency-free test runner and test suites
scripts/     check.ps1 (compile + tests + CLI smoke checks), build.ps1 (JAR)
```

Compiled classes and the `out/` directory are ignored by git.

## Verification

The checks need no third-party test library. They compile the sources and
every test suite, run the suites, then run the compiled program in separate
processes for end-to-end CLI checks:

```sh
powershell -File scripts/check.ps1
```

The suites cover A1Z26, both alphabets, the shift, affine and Vigenère
ciphers (including seeded property tests), the CLI commands, options, error
messages and exit codes. The smoke checks verify argument and standard-input
modes, UTF-8 Cyrillic round trips and the interactive prompt.

## Runnable JAR

`scripts/build.ps1` compiles the sources and packages
`out/javatextconvert.jar` with `EncryptDecrypt` as its main class:

```sh
powershell -File scripts/build.ps1
java -jar out/javatextconvert.jar encode "AZ BY!"
java -jar out/javatextconvert.jar --help
```

## Security note

A1Z26, the Caesar shift, the affine cipher and the Vigenère cipher are
classical, easily broken transformations. They are included for demonstration
and education and must not be used to protect passwords, tokens or other
sensitive data. Text passed as a command-line argument may be visible in shell
history or process listings; standard input avoids that exposure but does not
make these ciphers secure.
