package com.easysoft.imageserver.service;

/**
 * Exception throws when a name already exists.
 *
 *
 * @version $Revision: 1.2 $
 */

public class NameDuplicationException extends Exception
{
	private static final long serialVersionUID = -7218944022241120054L;

	private String name ;
	private boolean folder ;
	private String parent ;

	/**
	 * Constructor for the exception when a filename already exists in the
	 * system.
	 */
	public NameDuplicationException (String name) {
		this (name, false, null) ;
	}

	/**
	 * Constructor for the exception when a filename already exists in the
	 * system or when a folder already exists in its parent folder.
	 */
	public NameDuplicationException (String name, boolean folder, String parent) {
		this.name = name ;
		this.folder = folder ;
		this.parent = parent ;
	}
	
	public String getName() {
		return name;
	}

	public boolean isFolder() {
		return folder;
	}

	public String getParent() {
		return parent;
	}

	@Override
	public String getMessage() {
		if (isFolder())
			return "Folder with name '" + getName() + "' already exists in '" + getParent() + "'" ;
		else
			return "File with name '" + getName() + "' already exists in the system - all filenames must be unique." ;
	}
}
