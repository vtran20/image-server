package com.easysoft.imageserver;

import java.util.List;

/**
 * Represents a set of sorted {@link ImageMetadata} objects that can be shown in
 * a page on a paginated view.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ImageMetadataResults {

	private List<ImageMetadata> images ;
	private int page ;
	private int resultsPerPage ;
	private String sort ;
	private boolean descending ;
	private int total ;

	public ImageMetadataResults(int page, int resultsPerPage, String sort, boolean descending) {
		this.page = page;
		this.resultsPerPage = resultsPerPage;
		this.sort = sort;
		this.descending = descending;
	}

	public void setImages(List<ImageMetadata> results) {
		this.images = results;
	}

	public void setTotal(int total) {
		this.total = total;
	}

	/**
	 * Gets the images in the results for this page. The results are already
	 * sorted.
	 */
	public List<ImageMetadata> getImages() {
		return images ;
	}

	/**
	 * Returns the page number of the results. Page numbers are 0 based, 0 being
	 * the first page.
	 */
	public int getPage() {
		return page;
	}
	
	/**
	 * Returns how many results can be in a page. The actual results in this
	 * page might be lower than this.
	 */
	public int getResultsPerPage() {
		return resultsPerPage;
	}

	/**
	 * Returns the total number of image results that would be been present if
	 * there was no pagination.
	 */
	public int getTotal() {
		return total;
	}

	/**
	 * Returns the field name for the sort applied to the results.
	 */
	public String getSort() {
		return sort;
	}

	/**
	 * Determines if the results should be sorted in descending order.
	 */
	public boolean isDescending() {
		return descending;
	}
}
