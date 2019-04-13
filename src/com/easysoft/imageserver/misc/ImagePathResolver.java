package com.easysoft.imageserver.misc;

import com.easysoft.imageserver.ImageMetadata;

/**
 */
public interface ImagePathResolver {
    /**
     * Given the ImageMetadata and the default path to an image, this method resolves the concrete path on the
     * persistence filesystem that the image can be read from/written to.  This method relies
     * on @{link getImageSubdirectoryPath} to resolve the entire path from the root to the image itself.
     * The path that is returned is not required to be related to or incorporate the provided rootImagePath.
     *
     * @param imageMetadata The metadata of the image that can be used to generate the concrete path to the image
     * @param rootImagePath The root location that the image is expected to be.  This is typically one of the
     * paths defined for the Image Server as 'original', 'processed', or 'upload'.
     * @return The full path to the image, excluding the image name itself. (e.g. /processed/legacy/a/b/c)
     */
    String getImagePath(ImageMetadata imageMetadata, String rootImagePath);


    /**
     * Returns the subdirectory that the image is contained within.  This is independent of the root that the
     * image is being requested from (e.g., /images/processed, /images/originals, /tmp/upload, etc.) and
     * represents the location within the image root directory.
     *
     * The ImageMetadata provided can be used to generate a subdirectory to specific to the image provided, allowing
     * for a directory structure that isn't flat (the default).  For example, using the metadata, you can generate
     * a path based on the file name that uniquely stores the image alphabetically to a certain depth:
     *
     * <pre>
     *     filename: alpha.jpg
     *     subdirectory path: /a/l/p
     *
     *     filename: beta.jpg
     *     subcirectory path: /b/e/t
     *
     *
     * @param imageMetadata
     * @param rootImagePath
     * @return
     */
    String getImageSubdirectoryPath(ImageMetadata imageMetadata, String rootImagePath);



}
