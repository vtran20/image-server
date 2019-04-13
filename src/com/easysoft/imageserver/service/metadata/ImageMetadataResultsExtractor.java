package com.easysoft.imageserver.service.metadata;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageMetadataResults;

/**
 * Extracts {@link ImageMetadata} objects from the {@link ResultSet} for a
 * particular page and returns a {@link ImageMetadataResults} object back.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ImageMetadataResultsExtractor extends BaseImageMetadataExtractor implements ResultSetExtractor<ImageMetadataResults>
{
	private ImageMetadataResults results ;
	
	public ImageMetadataResultsExtractor (ImageMetadataResults results) {
		this.results = results ;
	}

	/**
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public ImageMetadataResults extractData(ResultSet rs) throws SQLException, DataAccessException {
		
		ArrayList<ImageMetadata> images = new ArrayList<ImageMetadata>() ;

		int start = results.getPage() * results.getResultsPerPage() ;
		int count = 0 ;
		
		for (int i = 0; hasNext(rs) && count < results.getResultsPerPage(); i++) {
			if (i >= start) {
				images.add (getData(rs)) ;
				count++ ;
			}
		}

		results.setImages(images) ;
		return results ;
	}
	
	private boolean hasNext (ResultSet rs) throws SQLException {
		return rs.next() ;
	}
}
