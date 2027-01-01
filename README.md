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

## Tests

The checks have no dependencies beyond a JDK. They compile the sources and
run every `*Test` class under `tests/`:

```sh
powershell -File scripts/check.ps1
```

Compiled files and the `out/` directory are ignored by git.
