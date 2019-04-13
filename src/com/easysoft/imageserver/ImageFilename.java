package com.easysoft.imageserver;

/**
 * Class representing an image's filename.  This class includes logic to parse out a filename from URLs and make
 * assumptions about the a file's naming pattern.
 * <p/>
 * Package: com.easysoft.imageserver
 * Created Date: Apr 8, 2010 2:48:17 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see
 */
public class ImageFilename {
	private String baseName;

	public String getBaseName() {
		return baseName;
	}

	public void setBaseName(String baseName) {
		this.baseName = baseName;
	}

	public String getExtension() {
		return extension;
	}

	public void setExtension(String extension) {
		this.extension = extension;
	}

	private String extension = "";
	private String name;

	ImageFilename() {}

	public ImageFilename(String inputFilename) {
		String filename;
		// Do some extra work if it's a URL
		if (inputFilename.indexOf("://") > -1) {
			/// find the last / and take everything after it
			filename = inputFilename.substring(inputFilename.lastIndexOf("/") + 1);
			if (filename.indexOf("?") > -1) {
				filename = filename.substring(0, filename.indexOf("?"));
			}
		} else {
			filename = inputFilename;
		}

		this.name = filename;
		if (filename.lastIndexOf(".") > -1) {
			this.baseName = filename.substring(0, filename.lastIndexOf("."));
			this.extension = filename.substring(filename.lastIndexOf(".") + 1);
		} else {
			this.baseName = filename;
		}
	}

	public String getName() {
		return this.name;
	}
}
