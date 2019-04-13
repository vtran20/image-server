package com.easysoft.imageserver.web;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.statistics.LiveCacheStatistics;
import net.sf.json.JsonConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.operations.Operation;
import com.easysoft.imageserver.web.json.BindingResultsPropertyFilter;
import com.easysoft.imageserver.web.json.DateBeanProcessor;
import com.easysoft.imageserver.web.json.DimensionsBeanProcessor;
import com.easysoft.imageserver.web.json.JsonView;
import com.easysoft.imageserver.web.json.OperationBeanProcessor;

/**
 * Represents controller for getting cache information.
 *
 *
 * @version $Revision: 1.2 $
 */

@Controller
public class CacheController
{
	@Autowired
	private CacheManager cacheManager ;

	private JsonView jsonView ;

	public CacheController () {

		JsonConfig config = new JsonConfig();
		config.registerJsonBeanProcessor (Dimensions.class, new DimensionsBeanProcessor());
		config.registerJsonBeanProcessor (Date.class, new DateBeanProcessor()) ;
		config.registerJsonBeanProcessor (Operation.class, new OperationBeanProcessor()) ;
		config.setJsonPropertyFilter(new BindingResultsPropertyFilter());

		jsonView = new JsonView(config);
	}

	/**
	 * Returns stats for a particular cache.
	 *
	 * @param cacheName the name of the cache
	 */
	@RequestMapping (value="/cache/{cacheName}/info.json")
	public ModelAndView getCacheInfo (@PathVariable (value="cacheName") String cacheName) {

		Map<String, Object> model = new HashMap<String, Object>() ;
		Cache cache = cacheManager.getCache (cacheName) ;

		if (cache != null) {
			LiveCacheStatistics liveCacheStatistics = cache.getLiveCacheStatistics() ;
			model.put ("info", liveCacheStatistics) ;
		}

		return new ModelAndView (jsonView, model) ;
	}

	/**
	 * Returns all keys that are in a particular cache
	 *
	 * @param cacheName the name of the cache
	 */
	@RequestMapping (value="/cache/{cacheName}/keys.json")
	public ModelAndView getCacheKeys (@PathVariable (value="cacheName") String cacheName) {

		Map<String, Object> model = new HashMap<String, Object>() ;
		Cache cache = cacheManager.getCache (cacheName) ;

		if (cache != null)
			model.put ("keys", cache.getKeys()) ;

		return new ModelAndView (jsonView, model) ;
	}

	/**
	 * Clears all of the records from all of the caches held within the cache manager.
	 */
	@RequestMapping (value="/cache/clear.json")
	public ModelAndView clearCache () {

		cacheManager.clearAll() ;
		Map<String, Object> model = new HashMap<String, Object>() ;
		model.put ("success", true) ;

		return new ModelAndView (jsonView, model) ;
	}

	/**
	 * Clears all of the caches records held by the named cache.
	 */
	@RequestMapping(value = "/cache/{cacheName}/clear.json")
	public ModelAndView clearCache(@PathVariable(value = "cacheName") String cacheName) {
		Map<String, Object> model = new HashMap<String, Object>();
		Cache cache = cacheManager.getCache(cacheName);

		if (cache != null) {
			cache.removeAll();
			model.put(cache.getName(), "cleared");
		}
		return new ModelAndView(jsonView, model);

	}


	/**
	 * Removes the metadata for a certain image from the cache.
	 *
	 * @param name the name of the image
	 */
	@RequestMapping (value="/cache/metadata/remove.json")
	public ModelAndView removeImageFromCache (@RequestParam (value="name") String name) {

		// remove the metadata from the metadata cache 
		cacheManager.getCache ("metadata").remove (name) ;

		Map<String, Object> model = new HashMap<String, Object>() ;
		model.put ("success", true) ;

		return new ModelAndView (jsonView, model) ;
	}

	/**
	 * Disables the specified cache
	 *
	 * @param cacheName the name of the cache
	 */
	@RequestMapping(value = "/cache/{cacheName}/disable.json")
	public ModelAndView disableCache(@PathVariable(value = "cacheName") String cacheName) {

		Map<String, Object> model = new HashMap<String, Object>();
		Cache cache = cacheManager.getCache(cacheName);

		if (cache != null) {
			cache.setDisabled(true);
			model.put(cache.getName(), "disabled");
		}

		return new ModelAndView(jsonView, model);
	}

	/**
	 * Enables the specified cache
	 *
	 * @param cacheName the name of the cache
	 */
	@RequestMapping(value = "/cache/{cacheName}/enable.json")
	public ModelAndView enableCache(@PathVariable(value = "cacheName") String cacheName) {

		Map<String, Object> model = new HashMap<String, Object>();
		Cache cache = cacheManager.getCache(cacheName);

		if (cache != null) {
			cache.setDisabled(false);
			model.put(cache.getName(), "enbled");
		}

		return new ModelAndView(jsonView, model);
	}


}
