# JavaTextConvert

A command-line demo of the A1Z26 letter-to-number encoding.

Compile and run with a JDK:

```sh
javac -d out *.java
java -cp out EncryptDecrypt
```

Choose `encrypt` to encode English letters to their alphabet positions.
Case is ignored. Spaces, punctuation and characters outside A–Z are skipped.
Choose `decrypt` to turn numbers from 1 through 26 into uppercase English
letters. Numbers may be separated by whitespace, commas, semicolons or
slashes; repeated, leading and trailing separators are ignored.

For example, `AZ BY!` encodes to `1 26 2 25` and decodes to `AZBY`.
Previously generated strings without separators are ambiguous. Re-encode the
original letters to get the new format. A1Z26 is for demonstration and does
not protect sensitive text.

The interactive prompts remain the default when the program is started without
arguments. A command can also be given directly:

```sh
java -cp out EncryptDecrypt encode "AZ BY!"
java -cp out EncryptDecrypt decode "1, 26; 2/25"
```

`encrypt` and `decrypt` are accepted as aliases. When no text argument is
given, the command reads standard input line by line and writes one result
line per input line.

The Caesar shift keeps the case of letters and leaves punctuation, digits and
other non-alphabet characters unchanged. Keys may be negative or larger than
the alphabet; they are reduced modulo the alphabet size:

```sh
java -cp out EncryptDecrypt shift 3 "Hello, World!"
java -cp out EncryptDecrypt unshift 3 "Khoor, Zruog!"
```

Both the Latin alphabet (26 letters, the default) and the Russian Cyrillic
alphabet (33 letters, including Ё) are supported. Select one with
`-a`/`--alphabet`; the option may appear before or after the command and
accepts `latin` or `cyrillic`:

```sh
java -cp out EncryptDecrypt --alphabet cyrillic encode "Привет"
java -cp out EncryptDecrypt --alphabet cyrillic decode "17 18 10 3 6 20"
```

`--` ends option parsing, so text that starts with a dash can follow it.

The affine cipher encrypts a letter at zero-based position `x` as
`(a * x + b) mod n`, where `n` is the alphabet size. The multiplier `a` must
be coprime with `n` so that the mapping can be reversed; `b` may be any
integer:

```sh
java -cp out EncryptDecrypt affine 5 8 "AFFINECIPHER"
java -cp out EncryptDecrypt unaffine 5 8 "IHHWVCSWFRCP"
java -cp out EncryptDecrypt --alphabet cyrillic affine 2 1 "Привет"
```

The Vigenère cipher uses a repeating key made only of letters from the
selected alphabet. Each key letter adds its zero-based alphabet position as a
shift. The key advances only on alphabet letters, so spaces, punctuation and
digits are preserved and do not consume key characters:

```sh
java -cp out EncryptDecrypt vigenere LEMON "Attack at dawn!"
java -cp out EncryptDecrypt unvigenere LEMON "Lxfopv ef rnhr!"
```

Run `java -cp out EncryptDecrypt --help` for the full command list, options
and exit codes.

## Runnable JAR

`scripts/build.ps1` compiles the sources and packages
`out/javatextconvert.jar` with `EncryptDecrypt` as its main class:

```sh
powershell -File scripts/build.ps1
java -jar out/javatextconvert.jar encode "AZ BY!"
java -jar out/javatextconvert.jar --help
```

## Tests

The checks have no dependencies beyond a JDK. They compile the sources and
run every `*Test` class under `tests/`:

```sh
powershell -File scripts/check.ps1
```

Compiled files and the `out/` directory are ignored by git.
