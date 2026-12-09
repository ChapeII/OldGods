package greekmythology;

import java.awt.Image;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JFrame;

public final class AppIcons {
    private AppIcons() {
    }

    public static void applyTo(JFrame frame) {
        URL iconResource = AppIcons.class.getResource("/greekmythology/GreekMythologyIcon.png");
        if (iconResource == null) {
            throw new IllegalStateException("GreekMythologyIcon.png is missing from the application resources.");
        }

        try {
            Image icon = ImageIO.read(iconResource);
            if (icon == null) {
                throw new IllegalStateException("GreekMythologyIcon.png is not a supported image.");
            }
            frame.setIconImage(icon);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load the application window icon.", e);
        }
    }
}
