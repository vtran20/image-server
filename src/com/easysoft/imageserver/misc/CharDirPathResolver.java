package com.easysoft.imageserver.misc;

import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.service.FilesystemPersistenceService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;

/**
 * Single character based algorthim for resolving file paths to images.  This class implements a specific algorithm
 * to determine the location of a file on the filesystem that is based on the file's name.  Each character (converted to
 * uppercased) in the name represents a directory.  Non-alpha-numeric characters are converted to the "_" character
 * with the same underscore character being used to pad filenames that are less than the path-depth long.
 * The directories can be nested as deeply as is needed by setting the path-depth property for this bean.
 *
 * As examples, given a path depth of 3, the following files can be found in the following directories:
 * <pre>
 *     Alpha.jpg would be found in /A/L/P/Alpha.jpg
 *     Beta.jpg would be found in /B/E/T/Beta.jpg
 *     6amma.jpg would be found in /6/A/M/6amma.jpg
 *     7.jpg would be found in /7/_/_/7.jpg
 *     @!$.jpg would be found in /_/_/_/@#$.jpg
 * </pre>
 */
public class CharDirPathResolver implements ImagePathResolver {

    // The number of subdirectories to create using the imagename
    protected int pathDepth = 3;

    @Autowired
    private FilesystemPersistenceService filesystemPersistenceService;

    /**
     * @see ImagePathResolver#getImagePath(com.easysoft.imageserver.ImageMetadata, String)
     */
    public String getImagePath(ImageMetadata imageMetadata, String rootImagePath) {
        StringBuffer resolvedPath = new StringBuffer();
        if (!StringUtils.isEmpty(imageMetadata.getImagesPathOverride()) && !filesystemPersistenceService.getOriginalImagesPath().equals(rootImagePath)) {
            // Use the override path instead of the path provided if it's not for an original image
            resolvedPath.append(imageMetadata.getImagesPathOverride());
        } else {
            resolvedPath.append(rootImagePath);
        }

        resolvedPath.append(getImageSubdirectoryPath(imageMetadata, rootImagePath));

        return resolvedPath.toString();

    }

    public String getImageSubdirectoryPath(ImageMetadata imageMetadata, String rootImagePath) {
        if (!StringUtils.isEmpty(imageMetadata.getSubDirectory())) {
            return imageMetadata.getSubDirectory();
        } else {
            return generateImageSubdirectoryPath(imageMetadata, rootImagePath);
        }
    }

    /**
     * Utility method for implementing resolver specific file paths for a given image metadata.  This
     * is the mechanism that is used when generating an ImageMetadata's subdirectory and image paths.
     *
     * This method should be overridden to distribute files on the file system according to specific rules.  One
     * example would be to partition names based on the first 3 characters of the filename and create a path
     * from that (e.g. /a/l/p).  Another example would be to return the subdirectory of '/products' to any
     * ImageMetadata that has a completely numeric filename where all others are returned '/assets'.
     *
     * Any data available on the metadata object can be used to generate the subdirectory rules.  The default
     * implementation will strictly return an empty string, as no subdirectories are required in the default
     * implementation.
     *
     * @param imageMetadata The metadata used to describe the image
     * @param rootImagePath The root directory for this image type (typically the original or processed directory)
     * @return String representing the path to the subdirectory that this image should be stored in.
     */

    private String generateImageSubdirectoryPath(ImageMetadata imageMetadata, String rootImagePath) {
        StringBuffer subdirectory = new StringBuffer();
        // Get the first three characters of the image name, substituting "_" for any non-alphanumeric
        String imageName = imageMetadata.getName();
        char[] chars = imageName.toCharArray();
        int requiredPathLength = 2 * pathDepth;

        for (int i = 0; i < chars.length && subdirectory.length() < requiredPathLength; i++) {
            char aChar = chars[i];
            if (Character.isLetterOrDigit(aChar)) {
                subdirectory.append(File.separator).append(aChar);
            } else {
                subdirectory.append(File.separator).append('_');
            }
        }

        if (subdirectory.length() < requiredPathLength) {
            // Short image name... make up for it by padding out to the correct depth
            while (subdirectory.length() < requiredPathLength) {
                subdirectory.append(File.separator).append('_');
            }
        }

        return subdirectory.toString().toUpperCase();
    }


}
