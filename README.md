# Monaliza0

Monaliza0 is a Java experiment that uses the Mona Lisa to map pixel coordinates and generate SHA-256 fingerprints. It reads a pixel from the first image to choose a pixel in the second, then uses Java’s SHA-256 to hash the input code, the coordinates visited, and the exact RGB values sampled.

With the bundled images, codes `1` and `4` both land on a green pixel and produce different fingerprints in v2 because the code and route are included. Edits outside the sampled pixels can go undetected.

[Read the beginner walkthrough](docs/monaliza0-v2.1-guide.md) for a step-by-step `1234` example, a preview of v2.1’s seeded mode, and a Java integration snippet.

## Quick start from source

Install JDK 17 or later and open a terminal in the `Monaliza0` folder. Run the Mona Lisa demo with:

```text
java src/Monaliza0.java 1234 examples/mona-lisa.png examples/picture.png
```

It prints the coordinates visited, the colors selected, and the v2 SHA-256 fingerprint. For prompts instead of command-line arguments, run:

```text
java src/Monaliza0.java --interactive
```

Press Enter at all three prompts to replay the demo, or enter your own code and image paths.

## Run in IntelliJ

Open the `Monaliza0` folder as a project. The included IntelliJ configuration uses Java 21. Run `Monaliza0.java` with no arguments to replay the four-pixel list example.

To try real image files, open **Run → Edit Configurations** in IntelliJ after your first run. Set the working directory to the `Monaliza0` project folder and enter these program arguments.

```text
1234 examples/map.png examples/picture.png
```

The first image is the map. Each digit from `1` to `4` picks a spot on its middle row. The red value at that spot tells the program how far to go through the second picture, starting at the top left. The console prints both coordinates and the RGB color it found. Coordinates start at `(0, 0)`.

The sample PNGs reproduce Blue, Red, Yellow, Green. The image and list demos use separate fingerprint formats. You can replace either image path with your own PNG. Put quotes around paths with spaces.

Try this example to see how the program distinguishes four shades of green, including two that differ by one RGB value.

```text
1234 examples/map.png examples/greens.png
```

To use the Mona Lisa as the map, enter these program arguments. The second image is still the same four-color picture.

```text
1234 examples/mona-lisa.png examples/picture.png
```

## Build the runnable JAR

From the project folder, run:

```text
mkdir build
javac --release 17 -d build src/Monaliza0.java
jar --create --file Monaliza0.jar --main-class Monaliza0 -C build .
```

On Windows, double-click `Start-Monaliza0.bat` after building the JAR. On any platform, run `java -jar Monaliza0.jar --interactive` from the project folder. If you package the JAR for someone else, include the `examples` folder at the same level as the JAR and include the batch launcher for Windows users.

## Image credit

[`examples/mona-lisa.png`](examples/mona-lisa.png) is a PNG conversion of the C2RMF reproduction of Leonardo da Vinci’s *Mona Lisa*. [Wikimedia Commons marks this reproduction as public domain](https://commons.wikimedia.org/wiki/File:Mona_Lisa,_by_Leonardo_da_Vinci,_from_C2RMF_retouched.jpg).
