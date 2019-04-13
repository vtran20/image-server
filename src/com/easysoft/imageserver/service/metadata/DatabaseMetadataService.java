package com.easysoft.imageserver.service.metadata;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageMetadataResults;
import com.easysoft.imageserver.RootFolder;
import com.easysoft.imageserver.service.ImageFolderNotEmptyException;
import com.easysoft.imageserver.service.MetadataService;
import com.easysoft.imageserver.service.NameDuplicationException;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Deals with image and folder metadata.
 *
 *
 * @version $Revision: 1.6 $
 */

public class DatabaseMetadataService implements MetadataService {

	private static Logger logger = Logger.getLogger(DatabaseMetadataService.class);
	protected static final RootFolder ROOT = new RootFolder() ; 

	private JdbcTemplate jdbcTemplate = null;

	public JdbcTemplate getJdbcTemplate() {
		return jdbcTemplate;
	}

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	@Autowired
	private CacheManager cacheManager;

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#findImageMetadata(java.lang.String)
	 */
	public ImageMetadata findImageMetadata(final String name) throws Exception {
		long startTime = System.currentTimeMillis();
		ImageMetadata metadata = null;

		// checking for the matadata in our cache
		Cache cache = cacheManager.getCache("metadata");
		Element cacheElement = cache.get(name);

		if (cacheElement != null) {
			metadata = (ImageMetadata) cacheElement.getObjectValue();
		} else {
			metadata = getJdbcTemplate().query("select * from IMAGE where NAME=?", new Object[]{name}, (ResultSetExtractor<ImageMetadata>) new ImageMetadataMapper());

			// add it to cache if we found it
			if (metadata != null)
				cache.put(new Element(name, metadata));
		}

		logger.trace("Cached: " + (cacheElement != null) + ", Metadata retrieval time: " + (System.currentTimeMillis() - startTime));
		return metadata;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#findAllUnprocessedImageMetadata()
	 */
	public List<ImageMetadata> findAllUnprocessedImageMetadata() throws Exception {
		return getJdbcTemplate().query("select * from IMAGE where PROCESSED_FLAG=?", new Object[]{"N"}, (RowMapper<ImageMetadata>) new ImageMetadataMapper());
	}

    /**
     * @see com.easysoft.imageserver.service.MetadataService#findAllUnprocessedImageMetadata()
     */
    public List<ImageMetadata> findReprocessedImageMetadata() throws Exception {
        return getJdbcTemplate().query("select * from IMAGE where PROCESSED_FLAG=? LIMIT 100 ", new Object[]{"R"}, (RowMapper<ImageMetadata>) new ImageMetadataMapper());
    }


	/**
	 * @see com.easysoft.imageserver.service.MetadataService#obtainImageMetadataProcessingLock(com.easysoft.imageserver.ImageMetadata)
	 */
	public boolean obtainImageMetadataProcessingLock(ImageMetadata metadata) throws Exception {
		String updateSQL = "UPDATE IMAGE SET PROCESSED_FLAG=? WHERE PROCESSED_FLAG=? AND NAME=?";
		return getJdbcTemplate().update(updateSQL, new Object[]{"I", metadata.getProcessedFlag(), metadata.getName()}) > 0;
	}


	/**
	 * @see MetadataService#releaseImageMetadataProcessingLock(com.easysoft.imageserver.ImageMetadata)
	 */
	public boolean releaseImageMetadataProcessingLock(ImageMetadata metadata) throws Exception {
		String updateSQL = "UPDATE IMAGE SET PROCESSED_FLAG=? WHERE PROCESSED_FLAG=? AND NAME = ?";
		return getJdbcTemplate().update(updateSQL, new Object[]{"N", "I", metadata.getName()}) > 0;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#rollbackImageMetadataProcessingLock(com.easysoft.imageserver.ImageMetadata)
	 */
	public void rollbackImageMetadataProcessingLock(ImageMetadata metadata) throws Exception {
		String updateSQL = "UPDATE IMAGE SET PROCESSED_FLAG=? WHERE NAME=?";
		if (getJdbcTemplate().update(updateSQL, new Object[]{"F", metadata.getName()}) == 0)
			throw new Exception("Could not roll-back the lock for image, Name: " + metadata.getName());
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#saveImageMetadata(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.ImageFolder)
	 */
	public void saveImageMetadata(ImageMetadata imageMetadata, ImageFolder imageFolder) throws Exception {
        String sql;
        if (StringUtils.isEmpty(imageMetadata.getSubDirectory()) && StringUtils.isEmpty(imageMetadata.getImagesPathOverride())) {
            // Use the Legacy v1.0 schema
            sql = "insert into IMAGE (UPDATED_DATE,WIDTH,HEIGHT,ZOOM_LEVELS,ZOOM_WIDTHS,ZOOM_HEIGHTS,ORIGINAL_FILENAME,PROCESSED_FLAG,EXTENSION,SIZE,ORIGINAL_SIZE,NAME,CREATED_DATE,FOLDER_ID) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        } else {
            // Assume the schema supports SUB_DIRECTORY and IMAGES_PATH_OVERRIDE
            sql = "insert into IMAGE (UPDATED_DATE,WIDTH,HEIGHT,ZOOM_LEVELS,ZOOM_WIDTHS,ZOOM_HEIGHTS,ORIGINAL_FILENAME,PROCESSED_FLAG,EXTENSION,SIZE,ORIGINAL_SIZE,IMAGES_PATH_OVERRIDE,SUB_DIRECTORY,NAME,CREATED_DATE,FOLDER_ID) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        }
		getJdbcTemplate().update(sql, new ImageMetadataPreparedStatementSetter(imageMetadata, true, imageFolder));

		// Remove it from the cache ... we will rely on cache's distributed
		// nature to propagate the changes to other nodes.
		Cache cache = cacheManager.getCache("metadata");
		cache.remove(imageMetadata.getName());
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#updateImageMetadata(com.easysoft.imageserver.ImageMetadata)
	 */
	public void updateImageMetadata(ImageMetadata imageMetadata) throws Exception {
		// update because the image exists
		String sql;
		if (StringUtils.isEmpty(imageMetadata.getSubDirectory()) && StringUtils.isEmpty(imageMetadata.getImagesPathOverride())) {
            // Use the Legacy v1.0 schema
            sql = "update IMAGE set UPDATED_DATE=?, WIDTH=?, HEIGHT=?, ZOOM_LEVELS=?, ZOOM_WIDTHS=?, ZOOM_HEIGHTS=?, ORIGINAL_FILENAME=?, PROCESSED_FLAG=?, EXTENSION=?, SIZE=?, ORIGINAL_SIZE=? where NAME=?";
        } else {
            // Assume the schema supports SUB_DIRECTORY and IMAGES_PATH_OVERRIDE
            sql = "update IMAGE set UPDATED_DATE=?, WIDTH=?, HEIGHT=?, ZOOM_LEVELS=?, ZOOM_WIDTHS=?, ZOOM_HEIGHTS=?, ORIGINAL_FILENAME=?, PROCESSED_FLAG=?, EXTENSION=?, SIZE=?, ORIGINAL_SIZE=?, IMAGES_PATH_OVERRIDE=?, SUB_DIRECTORY=? where NAME=?";
        }
        getJdbcTemplate().update(sql, new ImageMetadataPreparedStatementSetter(imageMetadata, false));
		// Remove it from the cache ... we will rely on cache's distributed
		// nature to propagate the changes to other nodes.
		Cache cache = cacheManager.getCache("metadata");
		cache.remove(imageMetadata.getName());
	}

	protected class ImageMetadataPreparedStatementSetter implements PreparedStatementSetter {
		private boolean insert;
		private ImageMetadata metadata;
		private ImageFolder imageFolder;

		public ImageMetadataPreparedStatementSetter(ImageMetadata metadata, boolean insert) {
			this.insert = insert;
			this.metadata = metadata;
		}

		public ImageMetadataPreparedStatementSetter(ImageMetadata metadata, boolean insert, ImageFolder folder) {
			this(metadata, insert);
			this.imageFolder = folder;
		}

		public void setValues(PreparedStatement pstmt) throws SQLException {
			int idx = 0;
			Timestamp currentTime = new Timestamp(System.currentTimeMillis());

			pstmt.clearParameters();
			pstmt.setTimestamp(++idx, currentTime);						 	// UPDATED_DATE
			if (metadata.getDimensions() != null) {
				pstmt.setInt(++idx, metadata.getDimensions().getWidth());	// WIDTH
				pstmt.setInt(++idx, metadata.getDimensions().getHeight());	// HEIGHT
			} else {
				pstmt.setNull(++idx, java.sql.Types.INTEGER);				// WIDTH
				pstmt.setNull(++idx, java.sql.Types.INTEGER);				// HEIGHT
			}
			if (metadata.getZoomLevels() != null) {
				pstmt.setInt(++idx, metadata.getZoomLevels().length);		// ZOOM_LEVELS
				StringBuffer widths = new StringBuffer();
				StringBuffer heights = new StringBuffer();
				for (Dimensions d : metadata.getZoomLevels()) {
					widths.append(widths.length() > 0 ? "," : "").append(d.getWidth());
					heights.append(heights.length() > 0 ? "," : "").append(d.getHeight());
				}
				pstmt.setString(++idx, widths.toString());					// ZOOM_WIDTHS
				pstmt.setString(++idx, heights.toString());					// ZOOM_HEIGHTS
			} else {
				pstmt.setNull(++idx, java.sql.Types.INTEGER);				// ZOOM_LEVELS
				pstmt.setNull(++idx, java.sql.Types.VARCHAR);				// ZOOM_WIDTHS
				pstmt.setNull(++idx, java.sql.Types.VARCHAR);				// ZOOM_HEIGHTS
			}
			pstmt.setString(++idx, metadata.getOriginalFilename());		 	// ORIGINAL_FILENAME
			if (metadata.getProcessedFlag() != null && !metadata.isProcessed()) {
				pstmt.setString(++idx, metadata.getProcessedFlag());		// PROCESSED_FLAG
			} else {			
				pstmt.setString(++idx, metadata.isProcessed() ? "Y" : "N");		// PROCESSED_FLAG
			}
			
			pstmt.setString(++idx, metadata.getImageExtension());			// EXTENSION
			pstmt.setInt(++idx, metadata.getSize());						// SIZE
            pstmt.setInt(++idx, metadata.getOriginalSize());                // ORIGINAL_SIZE
            if (!StringUtils.isEmpty(metadata.getImagesPathOverride()) || !StringUtils.isEmpty(metadata.getSubDirectory())) {
                pstmt.setString(++idx, metadata.getImagesPathOverride());   // IMAGES_PATH_OVERRIDE
                pstmt.setString(++idx, metadata.getSubDirectory());         // SUB_DIRECTORY
            }
            pstmt.setString(++idx, metadata.getName());						// NAME

			if (insert) {
				pstmt.setTimestamp(++idx, currentTime);						// CREATED_DATE
				if (imageFolder.isRoot()) {
					pstmt.setNull(++idx, java.sql.Types.INTEGER);           // FOLDER ID
				} else {
					pstmt.setLong(++idx, imageFolder.getFolderId());        // FOLDER ID
				}
			}
		}
	}


	/**
	 * @see com.easysoft.imageserver.service.MetadataService#findImageFolder(java.lang.String)
	 */
	public ImageFolder findImageFolder(String path) throws Exception {

		// handle the root folder first
		if (StringUtils.isEmpty(path) || "/".equals(path))
			return ROOT ;
			
		String[] allParts = StringUtils.split(path, '/');

		// finding the parent folder first
		String[] parentParts = (String[]) ArrayUtils.subarray(allParts, 0, allParts.length - 1);
		ImageFolder parent = findImageFolder(StringUtils.join(parentParts, '/'));

		// if we couldn't find the parent then we cannot find this guy either 
		if (parent == null)
			return null ;

		// now that we have the parent, looking up the folder that we wanted
		return findImageFolder (parent, allParts[allParts.length - 1]);
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#createImageFolder(com.easysoft.imageserver.ImageFolder, java.lang.String)
	 */
	public ImageFolder createImageFolder(final ImageFolder parent, final String name) throws NameDuplicationException, Exception {

		// first check if a folder exists with the same name
		ImageFolder folder = findImageFolder(parent, name);
		if (folder != null)
			throw new NameDuplicationException (folder.getName(), true, parent.getFullName());

		// we need to get back the folder ID that we will just create
		KeyHolder keyHolder = new GeneratedKeyHolder();

		// now that we know that the folder doesn't exist, lets create it
		final Timestamp timestamp = new Timestamp(System.currentTimeMillis());
		getJdbcTemplate().update(new PreparedStatementCreator() {

			public PreparedStatement createPreparedStatement(Connection conn) throws SQLException {

				String sql = "insert into FOLDER (NAME,PARENT_FOLDER_ID,CREATED_DATE,UPDATED_DATE) values (?,?,?,?)";
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

				stmt.clearParameters();
				stmt.setString(1, name);

				if (parent.isRoot())
					stmt.setNull(2, java.sql.Types.INTEGER);
				else
					stmt.setLong(2, parent.getFolderId());

				stmt.setTimestamp(3, timestamp);
				stmt.setTimestamp(4, timestamp);

				return stmt;
			}
		}, keyHolder);

		// now lets return the object
		folder = new ImageFolder();
		folder.setName(name);
		folder.setParent(parent);
		folder.setUpdatedDate(new Date(timestamp.getTime()));
		folder.setCreatedDate(new Date(timestamp.getTime()));
		folder.setFolderId(keyHolder.getKey().longValue());

		return folder;
	}

	/**
	 * @see MetadataService#createImageFolders(String)
	 */
	public ImageFolder createImageFolders (String path) throws NameDuplicationException, Exception {
		// Parse out the individual folders
		String[] folders = StringUtils.split(path, '/');
		ImageFolder parentFolder = ROOT ;
		for (String folder : folders) {
			ImageFolder imageFolder = findImageFolder(parentFolder, folder);
			if (imageFolder == null) {
				// create it
				imageFolder = createImageFolder(parentFolder, folder);
			}
			parentFolder = imageFolder;
		}
		logger.debug("Created folders to complete the path: '" + path + "'");
		return parentFolder;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#findImageFolder(com.easysoft.imageserver.ImageFolder, java.lang.String)
	 */
	public ImageFolder findImageFolder(final ImageFolder parent, final String name) throws Exception {
		return getJdbcTemplate().query(new PreparedStatementCreator() {

			public PreparedStatement createPreparedStatement(Connection conn) throws SQLException {
				PreparedStatement stmt = null;
				if (parent.isRoot()) {
					stmt = conn.prepareStatement("select * from FOLDER where PARENT_FOLDER_ID is null and NAME=?");
					stmt.clearParameters();
					stmt.setString(1, name);
				} else {
					stmt = conn.prepareStatement("select * from FOLDER where PARENT_FOLDER_ID=? and NAME=?");
					stmt.clearParameters();
					stmt.setLong(1, parent.getFolderId());
					stmt.setString(2, name);
				}
				return stmt;
			}
		}, (ResultSetExtractor<ImageFolder>) new ImageFolderMapper(parent));
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#getImageFolders(com.easysoft.imageserver.ImageFolder)
	 */
	public List<ImageFolder> getImageFolders(final ImageFolder parent) throws Exception {
		return getJdbcTemplate().query(new PreparedStatementCreator() {

			public PreparedStatement createPreparedStatement(Connection conn) throws SQLException {
				PreparedStatement stmt = null;
				if (parent.isRoot()) {
					stmt = conn.prepareStatement("select * from FOLDER where PARENT_FOLDER_ID is null");
				} else {
					stmt = conn.prepareStatement("select * from FOLDER where PARENT_FOLDER_ID=?");
					stmt.clearParameters();
					stmt.setLong(1, parent.getFolderId());
				}
				return stmt;
			}
		}, (RowMapper<ImageFolder>) new ImageFolderMapper(parent));
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#getImageMetadatas(com.easysoft.imageserver.ImageFolder, int, int, java.lang.String, boolean)
	 */
	public ImageMetadataResults getImageMetadatas (final ImageFolder parent, final int page, final int resultsPerPage, final String sort, final boolean descending) throws Exception {

		ImageMetadataResults results = new ImageMetadataResults (page, resultsPerPage, sort, descending) ;
		results.setTotal (getImageMetadatasCount (parent)) ;
		
		if (results.getTotal() > 0) {
			
			results = getJdbcTemplate().query(new PreparedStatementCreator() {
				public PreparedStatement createPreparedStatement(Connection conn) throws SQLException {

					StringBuilder b = new StringBuilder() ;
					b.append ("select * from IMAGE where ")
					 .append (parent.isRoot() ? "FOLDER_ID is null" : "FOLDER_ID=?")
					 .append (" ORDER by ")
					 .append (sort)
					 .append (descending ? " DESC" : " ASC") ;
					
					PreparedStatement stmt = conn.prepareStatement (b.toString());
					if (!parent.isRoot()) {
						stmt.clearParameters();
						stmt.setLong(1, parent.getFolderId());
					}
					return stmt;
				}
			}, new ImageMetadataResultsExtractor(results));
		} else {
			
			results.setImages (new ArrayList<ImageMetadata>()) ;
		}
		
		return results ;
	}
	
	/**
	 * @see com.easysoft.imageserver.service.MetadataService#hasImageMetadatas(com.easysoft.imageserver.ImageFolder, boolean)
	 */
	public boolean hasImageMetadatas(ImageFolder parent, boolean checkChildren) throws Exception {
		
		boolean hasImages = getImageMetadatasCount (parent) > 0 ;

		// if this folder doesn't have any images and we want to check the
		// children - lets do that
		if (!hasImages && checkChildren) {

			// first get all the child folders for this parent
			List<ImageFolder> children = getImageFolders(parent);

			// look through each one and see if they have any images in them
			for (int i = 0; !hasImages && i < children.size(); i++) {
				hasImages = hasImageMetadatas(children.get(i), true);
			}
		}

		return hasImages;
	}

	private int getImageMetadatasCount (ImageFolder parent) throws Exception {
		if (parent.isRoot())
			return getJdbcTemplate().queryForInt("select count(*) from IMAGE where FOLDER_ID is null") ;
		else
			return getJdbcTemplate().queryForInt("select count(*) from IMAGE where FOLDER_ID=?", parent.getFolderId()) ;
	}
	
	/**
	 * @see com.easysoft.imageserver.service.MetadataService#hasImageFolders(com.easysoft.imageserver.ImageFolder)
	 */
	public boolean hasImageFolders (ImageFolder parent) {
		if (parent.isRoot())
			return getJdbcTemplate().queryForInt("select count(*) from FOLDER where PARENT_FOLDER_ID is null") > 0;
		else
			return getJdbcTemplate().queryForInt("select count(*) from FOLDER where PARENT_FOLDER_ID=?", parent.getFolderId()) > 0;
	}
	
	/**
	 * @see com.easysoft.imageserver.service.MetadataService#deleteImageFolder(com.easysoft.imageserver.ImageFolder)
	 */
	public void deleteImageFolder(ImageFolder folder) throws ImageFolderNotEmptyException, Exception {
		// only delete the folder if we don't have any children 
		if (!hasImageMetadatas(folder, true)) {
			deleteImageFolderAndChildren(folder);
		} else {
			throw new ImageFolderNotEmptyException(folder.getFullName());
		}
	}

	/**
	 * Deletes this folder and all its children folders. This method is
	 * recursive and doesn't do the deletes in a transaction, if we want to do
	 * this atomically, we need to think about transactions. This method assumes
	 * that there will be no images in these folders - it doesn't do anything
	 * about deleting those images. Also root folder cannot be deleted.
	 */
	protected void deleteImageFolderAndChildren(ImageFolder folder) throws Exception {
		// first get all the child folders for this parent
		List<ImageFolder> children = getImageFolders(folder);

		// delete each of the child first
		for (ImageFolder child : children)
			deleteImageFolderAndChildren(child);

		// now delete myself
		if (!folder.isRoot())
			getJdbcTemplate().update("delete from FOLDER where FOLDER_ID=?", folder.getFolderId());
	}


	/**
	 * @see com.easysoft.imageserver.service.MetadataService#moveImageFolder(com.easysoft.imageserver.ImageFolder, com.easysoft.imageserver.ImageFolder)
	 */
	public void moveImageFolder(ImageFolder folder, ImageFolder newParent) throws NameDuplicationException, Exception {

		// check if we are trying to move root
		if (folder.isRoot())
			throw new Exception("Cannot move root folder");
		
		// check if the folder already exists in the new parent,  
		ImageFolder folderCheck = findImageFolder (newParent, folder.getName());
		if (folderCheck != null)
			throw new NameDuplicationException(folder.getName(), true, newParent.getFullName());

		// lets move the folder to the new parent
		Timestamp timestamp = new Timestamp (System.currentTimeMillis()) ;
		getJdbcTemplate().update("update FOLDER set PARENT_FOLDER_ID=?, UPDATED_DATE=? where FOLDER_ID=?", newParent.isRoot() ? null : newParent.getFolderId(), timestamp, folder.getFolderId());
	}

	public boolean updateStatusFlag( String name, String statusCode ) throws Exception {
		return getJdbcTemplate().update("update IMAGE set PROCESSED_FLAG=? where NAME=?", statusCode, name) >= 1 ;
			
	}
	
	
	/**
	 * @see com.easysoft.imageserver.service.MetadataService#renameImageFolder(com.easysoft.imageserver.ImageFolder, java.lang.String)
	 */
	public void renameImageFolder(ImageFolder folder, String name) throws NameDuplicationException, Exception {
		
		if (folder.isRoot())
			throw new Exception("Cannot rename root folder");

		ImageFolder parent = folder.getParent();
		ImageFolder folderCheck = findImageFolder(parent, name);

		// if the new name already exists in this folder's parent   
		if (folderCheck != null)
			throw new NameDuplicationException(name, true, parent.getFullName());

		// lets rename the folder to the new name
		Timestamp timestamp = new Timestamp (System.currentTimeMillis()) ;
		getJdbcTemplate().update("update FOLDER set NAME=?, UPDATED_DATE=? where FOLDER_ID=?", name, timestamp, folder.getFolderId()) ;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#moveImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.ImageFolder)
	 */
	public void moveImage(ImageMetadata metadata, ImageFolder folder) throws Exception {
		Timestamp timestamp = new Timestamp (System.currentTimeMillis()) ;
		getJdbcTemplate().update("update IMAGE set FOLDER_ID=?, UPDATED_DATE=? where NAME=?", folder.isRoot() ? null : folder.getFolderId(), timestamp, metadata.getName());
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#deleteImage(com.easysoft.imageserver.ImageMetadata)
	 */
	public boolean deleteImage(ImageMetadata metadata) throws Exception {
		boolean deleted = (getJdbcTemplate().update("delete from IMAGE where NAME=?", metadata.getName()) > 0);
		if (deleted) {
			Cache cache = cacheManager.getCache("metadata");
			cache.remove (metadata.getName());
		}
		return deleted ;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#renameImage(com.easysoft.imageserver.ImageMetadata, java.lang.String)
	 */
	public void renameImage(ImageMetadata metadata, String name)
			  throws NameDuplicationException, Exception {

		if (!imageExists(name)) {
			Timestamp timestamp = new Timestamp (System.currentTimeMillis()) ;
			int count = getJdbcTemplate().update("update IMAGE set NAME=?, UPDATED_DATE=? where NAME=?", name, timestamp, metadata.getName());
			if (count == 0)
				throw new Exception("The image you are trying to rename does not exist.");
			Cache cache = cacheManager.getCache("metadata");
			cache.remove (metadata.getName());
		} else {
			throw new NameDuplicationException(name);
		}
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#getImageFolder(com.easysoft.imageserver.ImageMetadata)
	 */
	public ImageFolder getImageFolder(ImageMetadata metadata) throws Exception {
		Long folderId = getJdbcTemplate().queryForObject ("select FOLDER_ID from IMAGE where NAME=?", new Object[] { metadata.getName() }, Long.class) ;
		if (folderId != null)
			return getImageFolder (folderId) ;
		else
			return ROOT ;
	}

	/**
	 * Recursively gets the folder and all its parents. 
	 */
	private ImageFolder getImageFolder (long folderId) throws Exception {
		ImageFolder f = getJdbcTemplate().queryForObject ("select * from FOLDER where FOLDER_ID=?", new Object[] { folderId }, new ImageFolderMapper (null)) ;
		if (f.getParentId() != null)
			f.setParent (getImageFolder (f.getParentId())) ;
		else
			f.setParent (ROOT) ;
		return f ;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#imageExists(java.lang.String)
	 */
	public boolean imageExists(String name) {
		return getJdbcTemplate().queryForInt("select count(*) from IMAGE where NAME=?", name) > 0;
	}

	/**
	 * @see com.easysoft.imageserver.service.MetadataService#generateUniqueName(java.lang.String)
	 */
	public String generateUniqueName(String filename) {
		// Get the file extension
		String ext = filename.substring(filename.lastIndexOf("."));
		return UUID.randomUUID().toString() + ext;
	}
}