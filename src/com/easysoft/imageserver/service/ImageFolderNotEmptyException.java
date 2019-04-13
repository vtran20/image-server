package com.easysoft.imageserver.service;

/**
 * An exception that gets thrown when a folder is not empty and you are trying
 * to delete it.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ImageFolderNotEmptyException extends Exception
{
	private static final long serialVersionUID = 7805978867258429314L;

	private String path ;
	
	public ImageFolderNotEmptyException (String path)
	{
		this.path = path ;
	}
	
	public String getPath() {
		return path;
	}
	
	@Override
	public String getMessage() {
		return "The folder '" + getPath() + "' is not empty" ;
	}
}
