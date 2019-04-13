package com.easysoft.imageserver;

import java.util.Date;

/**
 * Represents the root folder which is top most parent of the folder hierarchy.
 * There is no entry for it in the DB - it is represented by <code>NULL</code>
 * in <code>FOLDER_ID</code> or similar fields.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class RootFolder extends ImageFolder {

	private static final long serialVersionUID = -8870370619105941794L;
	private static final Date EPOC = new Date (0) ;

	@Override
	public boolean isRoot() {
		return true ;
	}
	
	@Override
	public String getFullName() {
		return "/" ;
	}
	
	@Override
	public Date getCreatedDate() {
		return EPOC ;
	}

	@Override
	public Date getUpdatedDate() {
		return EPOC ;
	}
}
