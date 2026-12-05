import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Scanner;
import java.util.StringJoiner;
import javax.imageio.ImageIO;

public class Monaliza0 {
    private static final String DEFAULT_CODE = "1234";
    private static final String FINGERPRINT_VERSION = "Monaliza0 v2";
    private static final HexFormat RGB_HEX = HexFormat.of().withUpperCase();
    // Each position in the first picture points to a position in the second picture.
    private static final int[] MONA_LISA = {3, 1, 4, 2};
    private static final String[] SECOND_PICTURE = {"Red", "Green", "Blue", "Yellow"};

    public static void main(String[] args) throws NoSuchAlgorithmException {
        if (args.length == 1 && "--interactive".equals(args[0])) {
            args = promptForInput();
        }

        String code = args.length == 0 ? DEFAULT_CODE : args[0];
        if ((args.length != 0 && args.length != 1 && args.length != 3) || !code.matches("[1-4]+")) {
            System.err.println("Use a code made of digits 1-4. Optionally give two image paths after it.");
            System.exit(1);
        }

        if (args.length == 3) {
            try {
                runImageDemo(code, readImage(args[1]), readImage(args[2]));
            } catch (IOException e) {
                System.err.println(e.getMessage());
                System.exit(1);
            }
        } else {
            runListDemo(code);
        }
    }

    private static String[] promptForInput() {
        Scanner input = new Scanner(System.in);
        System.out.println("Monaliza0 - image fingerprint demo");
        System.out.println("Press Enter at each prompt to use the bundled example.");
        String code = prompt(input, "Code using digits 1-4", DEFAULT_CODE);
        String map = prompt(input, "Map image path", "examples/mona-lisa.png");
        String picture = prompt(input, "Second image path", "examples/picture.png");
        System.out.println();
        return new String[]{code, map, picture};
    }

    private static String prompt(Scanner input, String label, String defaultValue) {
        System.out.printf("%s [%s]: ", label, defaultValue);
        String value = input.hasNextLine() ? input.nextLine().strip() : "";
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.isBlank() ? defaultValue : value;
    }

    private static void runListDemo(String code) throws NoSuchAlgorithmException {
        StringJoiner route = new StringJoiner(", ");
        StringJoiner colors = new StringJoiner(", ");
        for (char digit : code.toCharArray()) {
            int monaLisaPosition = digit - '0';

            // Picture positions start at 1. Java array indexes start at 0.
            int secondPicturePosition = MONA_LISA[monaLisaPosition - 1];
            route.add(Integer.toString(secondPicturePosition));
            colors.add(SECOND_PICTURE[secondPicturePosition - 1]);
        }

        System.out.println("Code: " + code);
        System.out.println("Pixel route: " + route);
        System.out.println("Colors: " + colors);
        String fingerprintInput = FINGERPRINT_VERSION + "\nlist\n" + code + "\n" + route + "\n" + colors;
        printFingerprint(fingerprintInput);
    }

    private static void runImageDemo(String code, BufferedImage map, BufferedImage picture)
            throws NoSuchAlgorithmException {
        StringJoiner colors = new StringJoiner(", ");
        StringBuilder fingerprintInput = new StringBuilder(FINGERPRINT_VERSION)
                .append("\nimage\n").append(code);
        int mapY = map.getHeight() / 2;
        long lastPixelIndex = (long) picture.getWidth() * picture.getHeight() - 1;

        System.out.println("Code: " + code);
        for (char digit : code.toCharArray()) {
            // Digits 1 through 4 pick four evenly spaced points across the map's middle row.
            int mapX = (int) Math.round((digit - '1') / 3.0 * (map.getWidth() - 1));
            int mapRgb = map.getRGB(mapX, mapY);
            int red = (mapRgb >> 16) & 0xff;

            // Red 0 points to the first pixel, and red 255 points to the last pixel.
            long pixelIndex = Math.round(red / 255.0 * lastPixelIndex);
            int pictureX = (int) (pixelIndex % picture.getWidth());
            int pictureY = (int) (pixelIndex / picture.getWidth());
            String color = "#" + RGB_HEX.toHexDigits(picture.getRGB(pictureX, pictureY), 6);
            colors.add(color);

            // Save coordinates and exact RGB values in the order the code visits them.
            fingerprintInput.append('\n')
                    .append(mapX).append(',').append(mapY).append(',').append(RGB_HEX.toHexDigits(mapRgb, 6))
                    .append(',').append(pictureX).append(',').append(pictureY).append(',').append(color);

            System.out.printf("%c: map (%d, %d), red %d -> picture (%d, %d), %s%n",
                    digit, mapX, mapY, red, pictureX, pictureY, color);
        }

        System.out.println("Colors: " + colors);
        printFingerprint(fingerprintInput.toString());
    }

    private static BufferedImage readImage(String filename) throws IOException {
        BufferedImage image;
        try {
            image = ImageIO.read(Path.of(filename).toFile());
        } catch (IOException | InvalidPathException e) {
            throw new IOException("Could not read image: " + filename, e);
        }
        if (image == null) {
            throw new IOException("Unsupported image format: " + filename);
        }
        return image;
    }

    private static void printFingerprint(String text) throws NoSuchAlgorithmException {
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] fingerprint = sha256.digest(text.getBytes(StandardCharsets.UTF_8));
        System.out.println("Fingerprint version: " + FINGERPRINT_VERSION);
        System.out.println("SHA-256: " + HexFormat.of().formatHex(fingerprint));
    }
}
