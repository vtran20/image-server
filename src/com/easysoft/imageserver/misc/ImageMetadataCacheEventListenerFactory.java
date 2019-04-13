package com.easysoft.imageserver.misc;

import java.util.Properties;

import com.easysoft.imageserver.ImageRequest;

import net.sf.ehcache.event.CacheEventListener;
import net.sf.ehcache.event.CacheEventListenerFactory;

/**
 * A factory that creates a new {@link ImageMetadataCacheEventListener} for
 * ehcache configuration file. This listener factory should only be registered
 * with the "metadata" cache where the keys are image names which are
 * {@link String} objects. Also, it tries to remove entries from the "images"
 * cache, where the keys are {@link ImageRequest} objects.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ImageMetadataCacheEventListenerFactory extends CacheEventListenerFactory {

	/**
	 * @see net.sf.ehcache.event.CacheEventListenerFactory#createCacheEventListener(java.util.Properties)
	 */
	public CacheEventListener createCacheEventListener (Properties props) {
		return new ImageMetadataCacheEventListener() ;
	}
}
