package com.easysoft.imageserver;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents metadata about an image.
 *
 *
 * @version $Revision: 1.3 $
 */

public class ImageMetadata implements Serializable {
    private static final long serialVersionUID = 85474341985183985L;
    
    public static final String PROCESSED_FLAG_DONOTPROCESS = "X";
    public static final String PROCESSED_FLAG_REPROCESS = "R";
    public static final String PROCESSED_FLAG_INPROCESS = "I";
    public static final String PROCESSED_FLAG_FAILED = "F";
    public static final String PROCESSED_FLAG_ERROR = "E";
    public static final String PROCESSED_FLAG_MISSING = "M";
    public static final String PROCESSED_FLAG_PROCESSED = "Y";
    public static final String PROCESSED_FLAG_NOTPROCESSED = "N";

    /**
     * Name of the image
     */
    private String name;

    /**
     * The file extension for this image
     */
    private String imageExtension;

    /**
     * Original image dimensions
     */
    private Dimensions dimensions;

    /**
     * Image dimensions available at different zoom levels. Index 0 (zoom level
     * 0) representing the image at the smallest resolution. Index 1 is zoom
     * level 1 representing an image larger than zoom level 0. Index 2 would be
     * zoom level 2 where the image size will be yet larger than level 2, etc.
     * The max index in this array represent the image at its native resolution,
     * the largest resolution available.
     */
    private Dimensions[] zoomLevels;

    /**
     * Last time this image was updated. This date is important in that it is
     * used as an HTTP header to the client browser, which sends it back with
     * request for the same image, server then compares that date with its
     * metadata, and doesn't have to serve an image unnecessarily.
     */
    private Date updatedDate;

    /**
     * When the image was uploaded/created.
     */
    private Date createdDate;

    /**
     * Size of the image
     */
    private int size;

    /**
     * Size of the original image
     */
    private int originalSize;

    /**
     * The filename that the image had when it was originally uploaded to the asset server
     */
    private String originalFilename;

    /**
     * Flag denoting whether or not this image has been run through the image processor to convert it from
     * it's native format to a standardized format on the asset server.  Newly updated images should always
     * be set to false unless processed synchronously
     */
    private boolean processed;

    public String getProcessedFlag() {
        return processedFlag;
    }

    public void setProcessedFlag(String processedFlag) {

        this.processedFlag = processedFlag;
    }

    /**
     * String representing the current value of the metadata as read from the database.
     */
    private String processedFlag;

    private String imagesPathOverride;

    public String getImagesPathOverride() {
        return imagesPathOverride;
    }

    public void setImagesPathOverride(String imagesPathOverride) {
        this.imagesPathOverride = imagesPathOverride;
    }

    public String getSubDirectory() {
        return subDirectory;
    }

    public void setSubDirectory(String subDirectory) {
        this.subDirectory = subDirectory;
    }

    private String subDirectory;

    public ImageMetadata() { }

    public ImageMetadata(String name, Integer width, Integer height) {
        this.name = name;
        this.dimensions = new Dimensions(width, height);
    }

    public int getOriginalSize() {
        return originalSize;
    }

    public void setOriginalSize(int originalSize) {
        this.originalSize = originalSize;
    }

    public Dimensions getDimensions() {
        return dimensions;
    }

    public void setDimensions(Dimensions dimensions) {
        this.dimensions = dimensions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageExtension() {
        return imageExtension;
    }

    public void setImageExtension(String imageExtension) {
        this.imageExtension = imageExtension;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Dimensions[] getZoomLevels() {
        return zoomLevels;
    }

    public void setZoomLevels(Dimensions[] zoomDimensions) {
        this.zoomLevels = zoomDimensions;
    }

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getFilename() {
        if (imageExtension.trim().length() > 0)
            return name + "." + imageExtension;
        return name;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * This method is implemented so we can use it as a key in our cache. It
     * uses {@link ImageMetadata#getName()} to see if two objects are equal.
     *
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ImageMetadata) {
            return getName().equals(((ImageMetadata) obj).getName());
        }
        return false;
    }

    /**
     * This method is implemented so we can use it as a key in our cache. It
     * uses {@link ImageMetadata#getName()} to generate the hash code.
     *
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return getName().hashCode();
    }


}