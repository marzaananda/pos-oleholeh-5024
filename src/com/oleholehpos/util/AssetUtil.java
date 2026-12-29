package com.oleholehpos.util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

public class AssetUtil {
    private static final String ASSET_DIR = "assets/";

    private AssetUtil() {
    }

    public static ImageIcon loadIcon(String filename, int width, int height) {
        try {
            File file = new File(ASSET_DIR + filename);
            if (!file.exists()) {
                return null;
            }
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                return null;
            }
            Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }
}