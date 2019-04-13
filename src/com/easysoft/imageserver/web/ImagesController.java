package com.easysoft.imageserver.web;

import net.sf.ehcache.CacheManager;

import com.easysoft.imageserver.service.MetadataService;

public interface ImagesController {

	public CacheManager getCacheManager() ;
	
	public MetadataService getMetadataService() ;
	
	public SupportedImageFormats getSupportedImageFormats() ;
}
