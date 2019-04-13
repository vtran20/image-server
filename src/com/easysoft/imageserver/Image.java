package com.easysoft.imageserver;

import java.io.File;
import java.io.Serializable;

/**
 * Represents an image and its metadata in memory. The metadata always points to
 * the original un-modified image, while the data and other attributes can
 * represent a modified image.
 *
 *
 * @version $Revision: 1.2 $
 */

public class Image implements Serializable {
	
	private static final long serialVersionUID = -4118573698751132734L;

	private byte[] data;
	private ImageMetadata metadata;
	private File fileOnDisk;
	private boolean fileBased = true;

	public Image(ImageMetadata metadata, File file) {
		this.metadata = metadata;
		this.fileOnDisk = file;
		this.fileBased = true;
	}

	public Image(ImageMetadata metadata, byte[] imageBytes) {
		this.metadata = metadata;
		this.data = imageBytes;
		this.fileBased = false;
	}

	public boolean isFileBased() {
		return fileBased;
	}

	public byte[] getData() {
		return data;
	}

	public File getFileOnDisk() {
		return fileOnDisk;
	}

	public ImageMetadata getMetadata() {
		return metadata;
	}
}
