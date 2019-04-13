package com.easysoft.imageserver;

import java.io.Serializable;
import java.util.Date;

public class ImageFolder implements Serializable
{
	private static final long serialVersionUID = 5602175824550216347L;

	private long folderId ;
	private Long parentId ;
	private ImageFolder parent ;
	private String name ;
	private Date createdDate ;
	private Date updatedDate ;

	public void setFolderId(long folderId) {
		this.folderId = folderId;
	}
	public void setParent(ImageFolder parent) {
		this.parent = parent;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}
	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}
	
	public long getFolderId() {
		return folderId;
	}
	public ImageFolder getParent() {
		return parent;
	}
	public String getName() {
		return name;
	}
	public Date getCreatedDate() {
		return createdDate;
	}
	public Date getUpdatedDate() {
		return updatedDate;
	}
	public Long getParentId() {
		return parentId;
	}

	/**
	 * Gets the full name including the path information for this folder. The
	 * name and path is unix style.
	 */
	public String getFullName() {
		String fullname = getParent().getFullName() + "/" + getName() ;
		return fullname.startsWith("//") ? fullname.substring(1) : fullname ;
	}

	/**
	 * Used to differentiate between root and other folders.
	 */
	public boolean isRoot () {
		return false ;
	}
}
