package com.easysoft.imageserver.misc;

import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.service.FilesystemPersistenceService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;

/**
 * Folder image will be based on site code.
 */
public class SitePathResolver implements ImagePathResolver {

    /**
     * @see com.easysoft.imageserver.misc.ImagePathResolver#getImagePath(com.easysoft.imageserver.ImageMetadata, String)
     */
    public String getImagePath(ImageMetadata imageMetadata, String rootImagePath) {

        StringBuilder resolvedPath = new StringBuilder();
        resolvedPath.append(rootImagePath).append(getImageSubdirectoryPath(imageMetadata, rootImagePath));

        return resolvedPath.toString();

    }

    public String getImageSubdirectoryPath(ImageMetadata imageMetadata, String rootImagePath) {
        if (!StringUtils.isEmpty(imageMetadata.getSubDirectory())) {
            return imageMetadata.getSubDirectory();
        } else {
            if (!StringUtils.isEmpty(imageMetadata.getImagesPathOverride())) {
                return File.separator+imageMetadata.getImagesPathOverride();
            } else {
                return "";
            }
        }
    }

}
