package com.easysoft.imageserver.misc;

import com.easysoft.imageserver.ImageMetadata;

/**
 */
public class FlatDirPathResolver implements ImagePathResolver{
    public String getImagePath(ImageMetadata imageMetadata, String rootImagePath) {
        return rootImagePath;
    }

    public String getImageSubdirectoryPath(ImageMetadata imageMetadata, String rootImagePath) {
        return imageMetadata.getSubDirectory() == null ? "" : imageMetadata.getSubDirectory();
    }

}
