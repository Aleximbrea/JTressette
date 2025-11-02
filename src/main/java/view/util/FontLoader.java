package view.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.InputStream;

/**
 * Class used to import fonts from resource project folder
 */
public class FontLoader {

    private static final Logger logger = LoggerFactory.getLogger(FontLoader.class);

    public static Font loadFont(String path, float size) {
        try {
            InputStream is = FontLoader.class.getResourceAsStream(path);
            Font font = Font.createFont(Font.TRUETYPE_FONT, is);
            return font.deriveFont(size);
        } catch (Exception e) {
            logger.error("AN ERROR OCCURRED WHILE LOADING FONT AT %s".formatted(path));
            return new Font("SansSerif", Font.PLAIN, (int) size);
        }
    }
}

