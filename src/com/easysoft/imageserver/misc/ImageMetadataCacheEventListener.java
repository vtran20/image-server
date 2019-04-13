package com.easysoft.imageserver.misc;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheException;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Ehcache;
import net.sf.ehcache.Element;
import net.sf.ehcache.event.CacheEventListener;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import com.easysoft.imageserver.ImageRequest;

/**
 * A cache listener that removes entries from "images" cache when an image from
 * "metadata" cache is removed. Any cache operations this listener takes will
 * not be propagated to the other cache replicators. 
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ImageMetadataCacheEventListener implements CacheEventListener {

	private static Logger logger = Logger.getLogger (ImageMetadataCacheEventListener.class) ;

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#dispose()
	 */
	public void dispose() {
		/* intentionally left blank */
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyElementEvicted(net.sf.ehcache.Ehcache, net.sf.ehcache.Element)
	 */
	public void notifyElementEvicted(Ehcache cache, Element element) {
		/* intentionally left blank */
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyElementExpired(net.sf.ehcache.Ehcache, net.sf.ehcache.Element)
	 */
	public void notifyElementExpired(Ehcache cache, Element element) {
		/* intentionally left blank */
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyElementPut(net.sf.ehcache.Ehcache, net.sf.ehcache.Element)
	 */
	public void notifyElementPut(Ehcache cache, Element element) throws CacheException {
		/* intentionally left blank */
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyElementRemoved(net.sf.ehcache.Ehcache, net.sf.ehcache.Element)
	 */
	public void notifyElementRemoved (Ehcache cache, Element element) throws CacheException {

		if (element.getKey() instanceof String) {

			String imageName = (String) element.getKey() ;
			int count = 0 ;

			// removing all image variations
			CacheManager manager = cache.getCacheManager() ;
			Cache imagesCache = manager.getCache ("images") ;

			if (imagesCache != null) {
				for (Object key : imagesCache.getKeys()) {
					if (key instanceof ImageRequest) {
						ImageRequest request = (ImageRequest) key ;
						if (StringUtils.equals (request.getName(), imageName)) {
							imagesCache.remove (key, true) ;
							count++ ;
						}
					}
				}
				logger.debug ("Metadata and " + count + " image(s) removed from cache, Name: '" + imageName + "'") ;
			}
		}
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyElementUpdated(net.sf.ehcache.Ehcache, net.sf.ehcache.Element)
	 */
	public void notifyElementUpdated(Ehcache cache, Element element) throws CacheException {
		/* intentionally left blank */
	}

	/**
	 * @see net.sf.ehcache.event.CacheEventListener#notifyRemoveAll(net.sf.ehcache.Ehcache)
	 */
	public void notifyRemoveAll(Ehcache cache) {
		
		CacheManager manager = cache.getCacheManager() ;
		Cache imagesCache = manager.getCache ("images") ;
		
		if (imagesCache != null) {
			imagesCache.removeAll(true) ;
			logger.debug ("Removing all entries from the 'images' cache.") ;
		}
	}

	/**
	 * @see java.lang.Object#clone()
	 */
	public Object clone() throws CloneNotSupportedException {
		throw new CloneNotSupportedException() ;
	}
}
