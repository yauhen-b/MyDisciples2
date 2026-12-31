package com.mydisciples2.util;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.logging.Logger;

public final class ResourceLoader {

    private static final Logger LOG = Logger.getLogger(ResourceLoader.class.getName());
    private static final String BASE = "/images/";

    private ResourceLoader() {}

    /**
     * Загружает изображение из ресурсов. Если файла нет — возвращает in-memory заглушку.
     */
    public static Image load(String filename) {
        URL url = ResourceLoader.class.getResource(BASE + filename);
        if (url == null) {
            LOG.warning("Ресурс не найден: " + filename + " — используется заглушка");
            BufferedImage stub = ImageStubGenerator.stubFor(filename);
            return SwingFXUtils.toFXImage(stub, new WritableImage(stub.getWidth(), stub.getHeight()));
        }
        return new Image(url.toExternalForm());
    }
}