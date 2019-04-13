package com.easysoft.imageserver.service.metadata;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import com.easysoft.imageserver.ImageFolder;

/**
 * Extracts {@link ImageFolder} objects from JDBC result-sets. Intended to be
 * used with {@link JdbcTemplate} methods.
 * 
 *
 * @version $Revision: 1.2 $
 */

class ImageFolderMapper implements ResultSetExtractor<ImageFolder>, RowMapper<ImageFolder>
{
	private ImageFolder parent ;

	public ImageFolderMapper (ImageFolder parent) {
		this.parent = parent ;
	}
	
	/**
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public ImageFolder extractData(ResultSet rs) throws SQLException, DataAccessException {
		return rs.next() ? getData(rs) : null ;
	}

	/**
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(java.sql.ResultSet, int)
	 */
	public ImageFolder mapRow (ResultSet rs, int index) throws SQLException {
		return getData (rs);
	}
	
	private ImageFolder getData (ResultSet rs) throws SQLException {
		
		ImageFolder folder = new ImageFolder() ;
		folder.setParent (parent) ;
		folder.setFolderId (rs.getInt ("FOLDER_ID")) ;
		folder.setName (rs.getString ("NAME")) ;
		folder.setCreatedDate (getDate (rs.getTimestamp ("CREATED_DATE"))) ;
		folder.setUpdatedDate (getDate (rs.getTimestamp ("UPDATED_DATE"))) ;
		
		Object parentId = rs.getObject("PARENT_FOLDER_ID") ;
		if (parentId != null)
			folder.setParentId (new Long (((Number)parentId).longValue())) ;
		
		return folder;
	}
	
	private Date getDate (Timestamp timestamp) {
		return timestamp == null ? null : new Date (timestamp.getTime()) ;
	}
}
