package com.easysoft.imageserver.service.metadata;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import com.easysoft.imageserver.ImageMetadata;

/**
 * Extracts {@link ImageMetadata} objects from JDBC result-sets. Intended to be
 * used with {@link JdbcTemplate} methods.
 * 
 *
 * @version $Revision: 1.2 $
 */

class ImageMetadataMapper extends BaseImageMetadataExtractor implements ResultSetExtractor<ImageMetadata>, RowMapper<ImageMetadata>
{
	/**
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public ImageMetadata extractData(ResultSet rs) throws SQLException, DataAccessException {
		return rs.next() ? getData(rs) : null ;
	}

	/**
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(java.sql.ResultSet, int)
	 */
	public ImageMetadata mapRow (ResultSet rs, int index) throws SQLException {
		return getData (rs);
	}
}
