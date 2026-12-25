import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;

/** Offline artwork for the crisp lens and the softer projected silhouette. */
final class Stencils {
    // At 18.435 degrees half-angle, this gives a 10–90% transition of ~0.16 blocks at 11.25 blocks.
    private static final double SIGMA_TEXELS = 2.05;

    private static void softenProjection(BufferedImage slide) {
        int size = slide.getWidth();
        int radius = (int) Math.ceil(4 * SIGMA_TEXELS);
        double[] weights = new double[2 * radius + 1];
        double sum = 0;
        for (int i = -radius; i <= radius; i++) {
            double offset = i / SIGMA_TEXELS;
            weights[i + radius] = Math.exp(-0.5 * offset * offset);
            sum += weights[i + radius];
        }
        for (int i = 0; i < weights.length; i++) {
            weights[i] /= sum;
        }

        // Filter blocked light. Beyond the slide nothing is blocked, matching outside(1).
        double[] blocked = new double[size * size];
        for (int i = 0; i < blocked.length; i++) {
            blocked[i] = 255 - (slide.getRGB(i % size, i / size) >>> 24);
        }
        blocked = blurAndTranspose(blocked, size, weights);
        blocked = blurAndTranspose(blocked, size, weights);
        for (int i = 0; i < blocked.length; i++) {
            int pass = 255 - (int) Math.round(blocked[i]);
            slide.setRGB(i % size, i / size, (pass << 24) | 0xFFFFFF);
        }
    }

    private static double[] blurAndTranspose(double[] blocked, int size, double[] weights) {
        double[] result = new double[blocked.length];
        int radius = weights.length / 2;
        for (int index = 0; index < result.length; index++) {
            int x = index % size;
            int y = index / size;
            double value = 0;
            for (int i = Math.max(0, x - radius); i <= Math.min(size - 1, x + radius); i++) {
                value += weights[i - x + radius] * blocked[y * size + i];
            }
            result[x * size + y] = value;
        }
        return result;
    }

    private static Shape wing() {
        // A single outline from the brow to the tail.
        Path2D.Double half = new Path2D.Double();
        half.moveTo(128, 97);
        half.lineTo(120, 97);
        half.lineTo(108, 76);
        half.lineTo(108, 112);
        half.lineTo(70, 66);
        half.lineTo(4, 90);
        half.quadTo(30, 102, 29, 143);
        half.quadTo(63, 122, 78, 160);
        half.quadTo(110, 146, 128, 193);
        half.closePath();

        return half;
    }

    private static Shape heart() {
        var path = new Path2D.Double();
        path.moveTo(128, 226);
        path.curveTo(102, 198, 24, 148, 24, 91);
        path.curveTo(24, 28, 95, 10, 128, 65);
        path.closePath();
        return path;
    }

    private static Shape star() {
        var path = new Path2D.Double();
        path.moveTo(128, 14);
        path.lineTo(95, 87);
        path.lineTo(14, 96);
        path.lineTo(75, 151);
        path.lineTo(57, 230);
        path.lineTo(128, 190);
        path.closePath();
        return path;
    }

    private static int transmission(Shape shape, int x, int y) {
        int pass = 0;
        for (int i = 0; i < 16; i++) {
            if (!shape.contains(x + (i % 4 + .5) / 4, y + (i / 4 + .5) / 4)) {
                pass++;
            }
        }
        return (pass * 255 + 8) / 16;
    }

    private static void write(Path dir, String id, Shape half) throws java.io.IOException {
        Path faces = Files.createDirectories(dir.resolveSibling("lens_stencils"));
        var lens = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        var slide = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 256; y++) {
            for (int x = 0; x < 128; x++) {
                int pass = transmission(half, x, y);
                slide.setRGB(x, y, (pass << 24) | 0xFFFFFF);
                lens.setRGB(x, y, ((255 - pass) << 24) | 0xFFFFFF);
                slide.setRGB(255 - x, y, slide.getRGB(x, y));
                lens.setRGB(255 - x, y, lens.getRGB(x, y));
            }
        }
        softenProjection(slide);
        ImageIO.write(lens, "PNG", faces.resolve(id + ".png").toFile());
        ImageIO.write(slide, "PNG", dir.resolve(id + ".png").toFile());
    }

    public static void main(String[] args) throws java.io.IOException {
        Path dir = Files.createDirectories(Path.of(args[0]));
        write(dir, "flight", wing());
        write(dir, "star", star());
        write(dir, "heart", heart());
    }
}
