# Monaliza0 v2.1: A tiny pixel treasure hunt 🎨

Imagine the Mona Lisa is holding a map, and a second picture is hiding four little color tiles. Give Monaliza0 a code like `1234`. For each character, it visits one pixel on the map, uses that pixel as a clue to find a tile in the second picture, and writes the whole trip down. Then Java runs SHA-256 on those notes to make a fingerprint.

> **Which version can I run?** [GitHub’s public main branch](https://github.com/aminearesm/monaliza0) has **v2**. Its demo works without a seed. The **v2.1** walkthrough below describes the seeded development build; the `--random` commands require that build. If your copy says to use only digits 1–4 when you pass `--random`, check your version first.

## 1. Try the public demo first

Open a terminal in the project folder with JDK 17 or newer:

```sh
java src/Monaliza0.java
```

The no-argument demo uses the code `1234` with a pretend map stored in a list. The path is `3, 1, 4, 2` and the colors are Blue, Red, Yellow, Green. Its fingerprint ends in `58a7ed`. To use the actual PNGs, run:

```sh
java src/Monaliza0.java 1234 examples/mona-lisa.png examples/picture.png
```

The v2 image demo picks four fixed points on the Mona Lisa’s middle row. It uses the **red value** at each point to choose a pixel in the second picture. The list and image demos hash different notes, so their fingerprints won’t match.

## 2. Give v2.1 a replay ticket

With the v2.1 development build, a fresh run is:

```sh
java src/Monaliza0.java --random 1234 examples/mona-lisa.png examples/picture.png
```

Java’s `SecureRandom` supplies **16 bytes**, displayed as 32 hex characters. That’s the **seed**. Think of it as a ticket you can save to retrace the trip. The seed is intentionally printed; it isn’t a secret key. The route after that is deterministic: same build, mode, seed, code, and images means the same walk. Fresh seeds can change the route; two steps can still land on the same pixel.

Here is the ticket we’ll use. Pass it as the last argument to replay:

```sh
java src/Monaliza0.java --random 1234 examples/mona-lisa.png examples/picture.png 4eb029ddacd7fb019f83add7a0d5429b
```

## 3. Walk one character slowly: `1`

**Make the route key.** The program treats `1234` as four characters, not the number one thousand two hundred thirty-four. The positions are 0, 1, 2, and 3. SHA-256 takes the version, seed, and whole code as three lines of UTF-8 text:

```text
Monaliza0 v2.1
4eb029ddacd7fb019f83add7a0d5429b
1234
```

Use one LF (line feed, `\n`) between lines and **no newline after the last line**, even on Windows. SHA-256 turns those 52 bytes into this route key, shown as lowercase hex:

```text
0af4b1cc0a0d600aacf3e26b37ad108109e25d36f89d6b489a80e4b15a7e63ae
```

**Find the first map pixel.** Hash the route key, step number `0`, and label `map`, again on separate lines. The first eight bytes of that digest are:

```text
6D C0 5D 1C E8 91 85 98
```

Read those as one unsigned number, most significant byte first. In ordinary decimal, going from `1` to `12` means “multiply by 10, then add 2.” Here we multiply by **256** each time, because a byte has 256 possible values: start with `6D` (109), then do `109 × 256 + 192 = 28,096` for `C0`, and keep going. The full number is **7,908,423,324,404,909,464**.

**Shrink it to fit.** The Mona Lisa is 1,374 × 2,048, or **2,813,952 pixels**. Number them left to right from the top-left corner, starting at zero. Take the remainder after dividing the big number by the pixel count. That’s called **modulo**. For a tiny example, `17 mod 5 = 2` because `17 = 3 × 5 + 2`.

```text
7,908,423,324,404,909,464 mod 2,813,952 = 2,667,928
2,667,928 = 1,941 × 1,374 + 994
```

So skip **1,941 full rows**, then move **994 columns right**. You’re at **(994, 1941)**. The color already stored there is red 1, green 0, blue 15. In hex those are `01`, `00`, and `0F`. Together they make `01000F`.

**Find the second picture’s pixel.** Now hash the following four lines. The last line is the clue you just picked up: map column, map row, and the map color without a `#`.

```text
0af4b1cc0a0d600aacf3e26b37ad108109e25d36f89d6b489a80e4b15a7e63ae
0
picture
994,1941,01000F
```

The first eight bytes are `12B100CC919646A5` in hex, or **1,346,858,642,176,362,149** in decimal. The second image has four pixels, so the remainder after dividing by 4 is **1**. Index 1 is **(1, 0)**, the second tile from the left. It’s green: **`#00FF00`**.

## 4. Give all four characters a turn

| Character / step | Map index → coordinates | Map RGB | Second-image index → coordinates | Collected color |
|---|---|---|---|---|
| `1` / 0 | 2,667,928 → (994, 1941) | `01000F` | 1 → (1, 0) | `#00FF00` green |
| `2` / 1 | 449,623 → (325, 327) | `AEAF71` | 0 → (0, 0) | `#FF0000` red |
| `3` / 2 | 503,454 → (570, 366) | `EEC266` | 0 → (0, 0) | `#FF0000` red |
| `4` / 3 | 1,760,598 → (504, 1281) | `2E2022` | 3 → (3, 0) | `#FFFF00` yellow |

Little surprise: `2` and `3` both came back with red, but their map coordinates are different. Monaliza0 records both paths, not just the colors it collected at the end.

## 5. Turn the trip notes into a fingerprint

Here is the exact text that goes into the final SHA-256 call, again in UTF-8 with LF separators and no trailing newline. Keep the uppercase RGB and the `#` on the second image’s color.

```text
Monaliza0 v2.1
image
1234
4eb029ddacd7fb019f83add7a0d5429b
994,1941,01000F,1,0,#00FF00
325,327,AEAF71,0,0,#FF0000
570,366,EEC266,0,0,#FF0000
504,1281,2E2022,3,0,#FFFF00
```

SHA-256 of those 168 bytes is:

```text
849e6e379035407bdb8d0468ec906ffa47cb6ca112ef351df924733da9cd6ea5
```

The 64 hex characters represent 32 bytes, or 256 bits. **Monaliza0 decides what to write down. Java’s standard SHA-256 decides the fingerprint of those notes.** See [NIST’s SHA-256 specification](https://csrc.nist.gov/pubs/fips/180-4/upd1/final) if you’re curious about what happens inside that last step.

## 6. Call it from a Java app or website

Start with a local app or a small server-side demo. The easiest bridge is [Java’s ProcessBuilder](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ProcessBuilder.html): your app runs the same command you just tried in the terminal. This example uses the public v2 command by default. Run it from the repo root with `java MonalizaDemo.java`. On a v2.1 checkout, pass `replay` to the wrapper to use the saved seed instead.

```java
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class MonalizaDemo {
    public static void main(String[] args) throws Exception {
        boolean replay = args.length == 1 && args[0].equals("replay");
        var command = new ArrayList<>(List.of("java", "src/Monaliza0.java"));
        if (replay) command.add("--random");
        command.addAll(List.of("1234", "examples/mona-lisa.png",
                               "examples/picture.png"));
        if (replay) command.add("4eb029ddacd7fb019f83add7a0d5429b");

        Process run = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
        String output;
        try (var stream = run.getInputStream()) {
            output = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        if (run.waitFor() != 0) {
            throw new IllegalStateException("Monaliza0 failed: " + output);
        }
        String fingerprint = output.lines()
                .filter(line -> line.matches("SHA-256: [0-9a-fA-F]{64}"))
                .map(line -> line.substring("SHA-256: ".length()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No fingerprint"));
        System.out.println(fingerprint);
    }
}
```

For a first website demo, the browser sends a short code to your backend. Keep the image paths fixed on the server and return the fingerprint, version, mode, and seed (when applicable). For replay, keep the exact image assets or their versioned IDs too. Before opening the endpoint to others, validate the code and seed, cap input size and execution time, and don’t accept raw filesystem paths. The example above uses fixed inputs and waits for the subprocess; it’s a demo, not a public endpoint. A published release could offer a stable JSON output or a Java method so apps don’t have to parse console text.

**Good for:** showing pixel routes, making interactive demos, and learning about reproducible randomness. **Don’t use it for:** passwords, authentication, signatures, or checking that an entire file stayed unchanged. A pixel outside the recorded route can change without changing the fingerprint. For whole-file checks, hash the file bytes with standard SHA-256 and compare with a trusted expected digest.

*Draft verification: the route calculations and final digest were independently checked from the recorded v2.1 example. Replay against the exact v2.1 source and bundled images before publishing the guide as release documentation.*
