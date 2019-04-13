package com.easysoft.imageserver.service.metadata;

import java.io.File;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang.time.DateUtils;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.ImageMetadata;

/**
 * Base class for extracting {@link ImageMetadata} object out of
 * {@link ResultSet}.
 * 
 *
 * @version $Revision: 1.3 $
 */

public class BaseImageMetadataExtractor {

    protected ImageMetadata getData (ResultSet rs, ResultSetMetaData rsmd) throws SQLException {

        ImageMetadata metadata = new ImageMetadata();

        // chopping off the milliseconds here because
        // we need to then compare it to a date gotten
        // from HTTP request header which does not have
        // the millisecond value.
        metadata.setUpdatedDate(DateUtils.truncate(rs.getTimestamp("UPDATED_DATE"), Calendar.SECOND));
        metadata.setCreatedDate(DateUtils.truncate(rs.getTimestamp("CREATED_DATE"), Calendar.SECOND));

        metadata.setName(rs.getString("NAME"));
        metadata.setImageExtension(rs.getString("EXTENSION"));
        metadata.setDimensions(new Dimensions(rs.getInt("WIDTH"), rs.getInt("HEIGHT")));

        // getting the zoom level/dimensions information
        int numLevels = rs.getInt("ZOOM_LEVELS");
        Dimensions[] zoomLevels = new Dimensions[numLevels];
        metadata.setZoomLevels(zoomLevels);

        // filling in the dimensions
        String[] widths = StringUtils.split(rs.getString("ZOOM_WIDTHS"), ',');
        String[] heights = StringUtils.split(rs.getString("ZOOM_HEIGHTS"), ',');
        for (int i = 0; i < numLevels; i++)
            zoomLevels[i] = new Dimensions(NumberUtils.toInt(widths[i]), NumberUtils.toInt(heights[i]));

        // getting original filename and processed info
        metadata.setOriginalFilename(rs.getString("ORIGINAL_FILENAME")) ;
        metadata.setProcessed("Y".equalsIgnoreCase (rs.getString("PROCESSED_FLAG"))) ;
        metadata.setProcessedFlag(rs.getString("PROCESSED_FLAG"));

        metadata.setSize (rs.getInt("SIZE")) ;
		metadata.setOriginalSize(rs.getInt("ORIGINAL_SIZE"));

        //TODO: can we make this a one time check somehow? - MJM 2/24/2010
        if (rsContainsColumn(rsmd, "SUB_DIRECTORY")) {
            metadata.setSubDirectory(rs.getString("SUB_DIRECTORY") == null ? File.separator : rs.getString("SUB_DIRECTORY"));
            metadata.setImagesPathOverride(rs.getString("IMAGES_PATH_OVERRIDE"));
        }
        return metadata;
    }

    private boolean rsContainsColumn(ResultSetMetaData rsmd, String columnName) throws SQLException {
        List <String>rsColumnNames = new ArrayList<String>();
        int columnCount = rsmd.getColumnCount() + 1;
        for (int i=1; i < columnCount; i++) {
            rsColumnNames.add(rsmd.getColumnName(i));
        }
        return rsColumnNames.contains(columnName);
    }

    /**
	 * Gets the {@link ImageMetadata} object for the current row in the
	 * {@link ResultSet}. This method does not check if the resultset has anther
	 * row - it just extracts the data.
	 */
	protected ImageMetadata getData (ResultSet rs) throws SQLException {
        return getData(rs, rs.getMetaData());
	}



}