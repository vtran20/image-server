package com.easysoft.imageserver.web;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.security.Key;
import java.util.*;

import com.easysoft.imageserver.service.*;
import com.easysoft.imageserver.web.json.*;
import net.sf.json.JsonConfig;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageMetadataResults;
import com.easysoft.imageserver.RootFolder;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;

/**
 * Controller class to receive and validate file uploads to the server and
 * perform file/folder administration.
 *
 *
 * @version $Revision: 1.4 $
 */

@Controller
public class AdminController {

	private static Logger logger = Logger.getLogger(AdminController.class);

	@Autowired
	private PreprocessingService imageProcessorService;

	@Autowired
	private MetadataService metadataService;

	@Autowired
	private PersistenceService persistenceService;

    private String virtualPathDefault;
	public void setVirtualPathDefault(String virtualPathDefault) {
		this.virtualPathDefault = virtualPathDefault;
	}

    private String imagesServerDomain;

    public void setImagesServerDomain(String imagesServerDomain) {
        this.imagesServerDomain = imagesServerDomain;
    }

    private JsonView jsonView;
	private JsonListView jsonListView;

	/**
	 * This method should be called before this object is usable. We will
	 * configure Spring to do that.
	 */
	public void init() {

		JsonConfig config = new JsonConfig();

		// configuring the JSON output so it knows how to serialize 
		ImageFolderBeanProcessor imageFolderBeanProcessor = new ImageFolderBeanProcessor (metadataService) ;
		config.registerJsonBeanProcessor(ImageFolder.class, imageFolderBeanProcessor);
		config.registerJsonBeanProcessor(RootFolder.class, imageFolderBeanProcessor);

		config.registerJsonBeanProcessor(ImageMetadata.class, new ImageMetadataBeanProcessor());
		config.registerJsonBeanProcessor(Dimensions.class, new DimensionsBeanProcessor());
		config.registerJsonBeanProcessor(Date.class, new DateBeanProcessor());
		config.setJsonPropertyFilter(new BindingResultsPropertyFilter());

		jsonView = new JsonView(config);
		jsonListView = new JsonListView(config);
	}

    //////////////////////////START: JSON Format below is used for http://blueimp.github.com/jQuery-File-Upload///////////////////////

    @RequestMapping(value = "/images/uploads.json", method = RequestMethod.POST)
    public ModelAndView uploadImages(@RequestParam("files[]") MultipartFile files[],
                                    @RequestParam(value = "synchronous", required = false, defaultValue = "false") boolean synchronous,
                                    @RequestParam(value = "generateName", required = false, defaultValue = "false") boolean generateFilename,
                                    @RequestParam(value = "path", required = false) String path,
                                    @RequestParam(value = "overwrite", required = false, defaultValue = "false") boolean overwrite,
                                    @RequestParam(value = "skipOptimization", required = false, defaultValue = "false") boolean skipOptimization,
                                    @RequestParam( value = "imagesPathOverride", required = false) final String imagesPathOverride,
                                    @RequestParam( value = "resizeWidth", required = false, defaultValue = "2100") final String resizeWidth
                                    )
            throws Exception {


        Map<String, List> result = new HashMap<String, List>();
        List<Map> list = new ArrayList<Map>();

        path = path.replace("\\", "/");
        for (MultipartFile file : files) {

            Map<String, Object> model = new HashMap<String, Object>();

            // Default to same name as the original file
            String imageName = file.getOriginalFilename();
            if (generateFilename) {
                imageName = metadataService.generateUniqueName(imageName);
            }

            // Extract the base filename and its extension
            ImageFilename imageFilename = new ImageFilename(imageName);

            // Validate that the name is not in use
            ImageMetadata imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
            boolean duplicate = imageMetadata != null;

            if (StringUtils.isEmpty(path))
                path = virtualPathDefault;

            ImageFolder imageFolder = metadataService.findImageFolder(path);
            if (imageFolder == null) {
                // Create the image folder
                imageFolder = metadataService.createImageFolders(path);
            }

            // Upload store the file to our 'to be processed' directory
            if ((!duplicate || overwrite) && !file.isEmpty()) {
                try {

                    byte[] bytes = file.getBytes();
                    if (synchronous || skipOptimization)
                        imageMetadata = imageProcessorService.processImmediately(imageFilename, imageFolder, bytes, file.getOriginalFilename(), overwrite, skipOptimization, imagesPathOverride, resizeWidth);
                    else
                        imageMetadata = imageProcessorService.processLater(imageFilename, imageFolder, bytes, file.getOriginalFilename(), overwrite, imagesPathOverride);

//                    model.put("success", true);
//                    model.put("image", imageMetadata);
                    model.put("name", imageMetadata.getOriginalFilename());
                    model.put("size", imageMetadata.getOriginalSize());
                    model.put("url", imagesServerDomain+"/get/"+imageMetadata.getName()+".jpg");
                    model.put("uri", imageMetadata.getName());
                    model.put("thumbnail_url", imagesServerDomain+"/get/w/100/"+imageMetadata.getName()+".jpg");
                    model.put("delete_url", imagesServerDomain+"/images/remove.json?name="+imageMetadata.getName()+"&key="+ URLEncoder.encode(encrypt(imageMetadata.getName()), "UTF-8") + "&path="+path);
                    model.put("delete_type", "DELETE");

                    logger.info("Image Uploaded - Name:'" + imageFilename.getBaseName() + "', Path:" + imageFolder.getFullName() + ", Synchronous:" + (synchronous || skipOptimization) + ", Overwrite:" + overwrite);

                } catch (Exception e) {
                    model.put("success", false);
                    logger.error("Failed to process uploaded image", e);
                }
            } else {
                model.put("success", false);
                model.put("duplicate", duplicate);

                if (duplicate) {
                    model.put("filename", imageFilename.getName());
                    logger.debug("Failed to upload image because the filename already exists on the server and/or database.");
                } else {
                    logger.debug("Failed to upload image because the image file was empty.");
                }
            }
            list.add(model);
        }

        return new ModelAndView(jsonListView, "model", list);
    }

    //////////////////////////END: JSON Format above is used for http://blueimp.github.com/jQuery-File-Upload///////////////////////

	@RequestMapping(value = "/images/upload.json", method = RequestMethod.POST)
	public ModelAndView uploadImage(@RequestParam("file") MultipartFile file,
	                                @RequestParam(value = "synchronous", required = false, defaultValue = "false") boolean synchronous,
	                                @RequestParam(value = "generateName", required = false, defaultValue = "false") boolean generateFilename,
	                                @RequestParam(value = "path", required = false) String path,
	                                @RequestParam(value = "overwrite", required = false, defaultValue = "false") boolean overwrite,
	                                @RequestParam(value = "skipOptimization", required = false, defaultValue = "false") boolean skipOptimization,
                                    @RequestParam( value = "imagesPathOverride", required = false) final String imagesPathOverride,
                                    @RequestParam( value = "resizeWidth", required = false, defaultValue = "2100") final String resizeWidth)
            throws Exception {

		Map<String, Object> model = new HashMap<String, Object>();

		path = path.replace("\\", "/");

		// Default to same name as the original file
		String imageName = file.getOriginalFilename();
		if (generateFilename) {
			imageName = metadataService.generateUniqueName(imageName);
		}

		// Extract the base filename and its extension
		ImageFilename imageFilename = new ImageFilename(imageName);

		// Validate that the name is not in use
		ImageMetadata imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
		boolean duplicate = imageMetadata != null;

		if (StringUtils.isEmpty(path))
			path = virtualPathDefault ;

		ImageFolder imageFolder = metadataService.findImageFolder(path);
		if (imageFolder == null) {
			// Create the image folder
			imageFolder = metadataService.createImageFolders(path);
		}

		// Upload store the file to our 'to be processed' directory
		if ((!duplicate || overwrite) && !file.isEmpty()) {
			try {

				byte[] bytes = file.getBytes();

				if (synchronous || skipOptimization)
					imageMetadata = imageProcessorService.processImmediately(imageFilename, imageFolder, bytes, file.getOriginalFilename(), overwrite, skipOptimization, imagesPathOverride, resizeWidth);
				else
					imageMetadata = imageProcessorService.processLater(imageFilename, imageFolder, bytes, file.getOriginalFilename(), overwrite, imagesPathOverride);

				model.put("success", true);
				model.put("image", imageMetadata);

				logger.info ("Image Uploaded - Name:'" + imageFilename.getBaseName() + "', Path:" + imageFolder.getFullName() + ", Synchronous:" + (synchronous || skipOptimization) + ", Overwrite:" + overwrite) ;

			} catch (Exception e) {
				model.put("success", false);
				logger.error ("Failed to process uploaded image", e) ;
			}
		} else {
			model.put("success", false);
			model.put("duplicate", duplicate);

			if (duplicate) {
				model.put("filename", imageFilename.getName());
				logger.debug("Failed to upload image because the filename already exists on the server and/or database.");
			} else {
				logger.debug("Failed to upload image because the image file was empty.");
			}
		}

		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/images/createFromUrl.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView createImageFromURL(@RequestParam(value = "url", required = true) String url,
	                                       @RequestParam(value = "synchronous", required = false, defaultValue = "false") boolean synchronous,
	                                       @RequestParam(value = "generateName", required = false, defaultValue = "false") boolean generateFilename,
	                                       @RequestParam(value = "path", required = false) String path,
	                                       @RequestParam(value = "overwrite", required = false) boolean overwrite,
	                                       @RequestParam(value = "skipOptimization", required = false, defaultValue = "false") boolean skipOptimization,
                                           @RequestParam( value = "imagesPathOverride", required = false) final String fsPathOverride,
                                           @RequestParam( value = "resizeWidth", required = false, defaultValue = "2100") final String resizeWidth) throws Exception {

		if (!StringUtils.isEmpty(path)) {
			path = path.replace("\\", "/");
		}

		Map<String, Object> model = new HashMap<String, Object>();

		ImageFilename imageFilename = new ImageFilename(url);
		if (generateFilename) {
			// Reset the image name to a dynamically generated one seeded from the supplied name
			imageFilename = new ImageFilename(metadataService.generateUniqueName(imageFilename.getName()));
		}

		// Validate that the name is not in use
		ImageMetadata imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
		boolean duplicate = imageMetadata != null;

		if (StringUtils.isEmpty(path))
			path = virtualPathDefault ;

		ImageFolder imageFolder = metadataService.findImageFolder(path);
		if (imageFolder == null) {
			// Create the image folder
			imageFolder = metadataService.createImageFolders(path);
		}

		// Upload store the file to our 'to be processed' directory
		if (!duplicate || overwrite) {
			try {
				HttpClient client = new HttpClient();
				HttpMethod method = new GetMethod(url);
				client.executeMethod(method);
				ByteArrayOutputStream os = new ByteArrayOutputStream();
				InputStream is = method.getResponseBodyAsStream();
				IOUtils.copy(is, os);
				byte[] bytes = os.toByteArray();

				method.releaseConnection();
				logger.debug("Retrieved " + bytes.length + " bytes from " + url);

				if (synchronous || skipOptimization)
					imageMetadata = imageProcessorService.processImmediately(imageFilename, imageFolder, bytes, url, overwrite, skipOptimization, fsPathOverride, resizeWidth);
				else
					imageMetadata = imageProcessorService.processLater(imageFilename, imageFolder, bytes, url, overwrite, fsPathOverride);

				model.put("success", true);
				model.put("image", imageMetadata);
				
				logger.info ("Image Uploaded - Name:'" + imageFilename.getBaseName() + "', Path:" + imageFolder.getFullName() + ", Synchronous:" + (synchronous || skipOptimization) + ", Overwrite:" + overwrite) ;
				
			} catch (Exception e) {
				model.put("success", false);
				logger.error ("Failed to process image from '" + url + "'", e);
			}
		} else {
			logger.debug("Duplicate filename '" + imageFilename.getName() + "' was not allowed to be uploaded.  Specify generate name to avoid name collisions.");
			model.put("success", false);
			model.put("duplicate", duplicate);
			model.put("filename", imageFilename.getName());
		}
		return new ModelAndView(jsonView, model);
	}

	/**
	 * Removes all references to the image within the image server.  The image is removed from the persistence
	 * mechanism and all metadata references are deleted.
	 *
	 * @param name The unique filename to remove
	 * @return JSON formatted response detailing success or failure of the method execution
	 * @throws Exception Throws an exception
	 */
	@RequestMapping(value = "/images/remove.json", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.DELETE})
	public ModelAndView removeImage(@RequestParam(value = "name", required = true) String name,
                                    @RequestParam(value = "key", required = true) String key,
                                    @RequestParam(value = "path", required = true) String path) throws Exception {
        boolean success = false;
        try {
            key = decrypt(key);
            if (key.equals(name)) success = true;
        } catch (Exception ignored) {
            success = false;
        }
        Map<String, Object> model = new HashMap<String, Object>();
        if (success) {
            ImageMetadata imageMetadata = metadataService.findImageMetadata(name);
            boolean removedImage = false;
            boolean removedMetadata = false;
            if (imageMetadata != null) {
                String originalPath = imageMetadata.getImagesPathOverride();
                if (path.equalsIgnoreCase(originalPath)) {
                    // First remove the metadata
                    removedMetadata = metadataService.deleteImage(imageMetadata);
                    model.put("removedMetadata", removedMetadata);

                    // Remove the image from the persistence mechanism
                    if (removedMetadata) {

                        removedImage = persistenceService.removeImage(imageMetadata);
                        model.put("removedImage", removedImage);

                        logger.info ("Removing Image - Name:'" + name + "'") ;
                    }
                } else {
                    model.put("success", false);
                    return new ModelAndView(jsonView, model);
                }
            }

            model.put("success", removedMetadata);
            return new ModelAndView(jsonView, model);
        } else {
            model.put("success", false);
            return new ModelAndView(jsonView, model);
        }
    }

	@RequestMapping(value = "/images/rename.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView renameImage(@RequestParam(value = "from", required = true) String from,
	                                @RequestParam(value = "to", required = true) String to) throws Exception {
		Map<String, Object> model = new HashMap<String, Object>();
		ImageMetadata imageMetadata = metadataService.findImageMetadata(from);

		try {
			metadataService.renameImage(imageMetadata, to);
			String imageName;
			if (imageMetadata.getImageExtension().trim().length() > 0) {
				imageName = to + "." + imageMetadata.getImageExtension();
			} else {
				imageName = to;
			}
			if (persistenceService.renameImage(imageMetadata, imageName)) {
				model.put("success", true);
				logger.info ("Renaming Image - From:'" + from + "', To:'" + to + "'") ;
			} else {
				// Failed to rename the image, so roll back the metadata
				imageMetadata.setName(to);
				metadataService.renameImage(imageMetadata, from);
				model.put("success", false);
				model.put("persisterRenamed", false);
			}
		} catch (NameDuplicationException e) {
			// Failed to rename
			model.put("success", false);
			model.put("duplicate", true);
		}
		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/images/move.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView moveImage(@RequestParam(value = "name", required = true) String name,
	                              @RequestParam(value = "to", required = true) String to) throws Exception {
		Map<String, Object> model = new HashMap<String, Object>();
		ImageMetadata imageMetadata = metadataService.findImageMetadata(name);
		ImageFolder folder = metadataService.findImageFolder(to);

		if (imageMetadata != null && folder != null) {
			try {
				metadataService.moveImage(imageMetadata, folder);
				model.put("success", true);
				logger.info ("Moving Image - Name:'" + name + "', To:'" + to + "'") ;
			} catch (NameDuplicationException e) {
				model.put("success", false);
			}
		} else {
			model.put("success", false);
		}
		
		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/images/updateProcessedFlag.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView updateProcessedFlag(@RequestParam(value = "name", required = true) String name,
				@RequestParam( value = "statusCode", required = true ) String statusCode	) throws Exception {
		
		Map<String, Object> model = new HashMap<String, Object>();
		
			try {
				if ( metadataService.updateStatusFlag( name, statusCode) ) {
					model.put("success","true")	;
				} else {
					model.put("success","false");
				}
			} catch ( Exception e ) {
				model.put("success","false");
				model.put("error", e.getMessage());
			}
			return new ModelAndView( jsonView, model );
	}
	
	@RequestMapping(value = "/images/info.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView getImageInfo(@RequestParam(value = "name", required = true) String name) throws Exception {

		Map<String, Object> model = new HashMap<String, Object>();

		ImageMetadata imageMetadata = metadataService.findImageMetadata(name);
		if (imageMetadata != null) {
			model.put("found", true);
			model.put("image", imageMetadata);

			ImageFolder parent = metadataService.getImageFolder(imageMetadata) ;
			model.put("folder", parent) ;
			logger.info ("Getting Image info - Name:'" + name + "'") ;

		} else {
			model.put("found", false);
		}

		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/folders/folders.json")
	public ModelAndView getImageFolders
			  (
						 @RequestParam(value = "path", required = false) String path) throws Exception {

		Map<String, Object> model = new HashMap<String, Object>();

		ImageFolder folder = metadataService.findImageFolder(path);
		if (folder != null) {
			model.put("folders", metadataService.getImageFolders(folder));
			model.put("found", true);
			logger.info ("Getting Folders - Path:'" + path + "'") ;
		} else {
			model.put("found", false);
			logger.warn ("Getting Folders - Path:'" + path + "' not found") ;
		}

		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/folders/images.json")
	public ModelAndView getImageMetadatas (
						 @RequestParam(value = "path", required = false) String path,
						 @RequestParam(value = "page", required = false, defaultValue = "0") int page,
						 @RequestParam(value = "resultsPerPage", required = false, defaultValue = "50") int resultsPerPage,
						 @RequestParam(value = "sort", required = false, defaultValue = "NAME") String sort,
						 @RequestParam(value = "descending", required = false, defaultValue = "false") boolean descending) throws Exception {

		Map<String, Object> model = new HashMap<String, Object>();

		ImageFolder folder = metadataService.findImageFolder(path);
		if (folder != null) {
			ImageMetadataResults results = metadataService.getImageMetadatas(folder, page, resultsPerPage, sort, descending);
			model.put ("results", results);
			model.put ("found", true) ;
			logger.info ("Getting Images - Path:'" + path + "', Page:" + page + ", ResultsPerPage:" + resultsPerPage + ", Sort:" + sort + ", Descending:" + descending) ;
		} else {
			model.put ("found", false) ;
			logger.warn ("Getting Folders - Path:'" + path + "' not found") ;
		}

		return new ModelAndView(jsonView, model);
	}

	@RequestMapping(value = "/folders/create.json")
	public ModelAndView makeImageFolder (
						 @RequestParam(value = "path", required = true) final String path,
						 @RequestParam(value = "name", required = true) final String name,
                         @RequestParam(value = "key", required = true) String key) throws Exception {
        boolean success = false;
        try {
            key = decrypt(key);
            if (key.equals(path)) success = true;
        } catch (Exception ignored) {
            success = false;
        }
        if (success) {

            JSONExecutor executor = new JSONExecutor() {

                public boolean process(Map<String, Object> model) throws Exception {

                    ImageFolder parent = metadataService.findImageFolder(path);

                    if (parent == null) {
                        model.put("pathNotFound", true);
                    } else {
                        try {
                            model.put("folder", metadataService.createImageFolder(parent, name));
                            logger.info ("Creating Folder - Path:'" + path + "', Name:'" + name + "'") ;
                            return true;
                        } catch (NameDuplicationException e) {
                            model.put("duplicate", true);
                        }
                    }
                    return false;
                }

                public String getCatchAllErrorMessage(Exception e) {
                    return "Could not create new folder - Path:'" + path + "', Name:'" + name + "'";
                }
            };

            return executor.execute(jsonView);
        } else {
            Map <String, Object> model = new HashMap<String, Object>();
            model.put("success", false);
            return new ModelAndView(jsonView, model);
        }
    }

	@RequestMapping(value = "/folders/remove.json")
	public ModelAndView removeImageFolder (
						 @RequestParam(value = "path", required = true) final String path,
                         @RequestParam(value = "key", required = true) String key) throws Exception {
        boolean success = false;
        try {
            key = decrypt(key);
            if (key.equals(path)) success = true;
        } catch (Exception ignored) {
            success = false;
        }
        if (success) {
            JSONExecutor executor = new JSONExecutor() {

                public boolean process(Map<String, Object> model) throws Exception {
                    ImageFolder folder = metadataService.findImageFolder(path);
                    if (folder == null) {
                        model.put("success", false);
                        model.put("pathNotFound", true);
                    } else {
                        try {
                            metadataService.deleteImageFolder(folder);
                            model.put("success", true);
                            logger.info ("Removing Folder - Path='" + path + "'") ;
                            return true;
                        } catch (ImageFolderNotEmptyException e) {
                            model.put("success", false);
                            model.put("notEmpty", true);
                        }
                    }
                    return false;
                }

                public String getCatchAllErrorMessage(Exception e) {
                    return "Could not remove folder - Path:'" + path + "'";
                }
            };

            return executor.execute(jsonView);
        } else {
            Map <String, Object> model = new HashMap<String, Object>();
            model.put("success", false);
            return new ModelAndView(jsonView, model);
        }
	}

	@RequestMapping(value = "/folders/move.json")
	public ModelAndView moveImageFolder (
						 @RequestParam(value = "path", required = true) final String path,
						 @RequestParam(value = "to", required = true) final String to,
                         @RequestParam(value = "key", required = true) String key) throws Exception {
        boolean success = false;
        try {
            key = decrypt(key);
            if (key.equals(path)) success = true;
        } catch (Exception ignored) {
            success = false;
        }
        if (success) {
            JSONExecutor executor = new JSONExecutor() {

                public boolean process(Map<String, Object> model) throws Exception {
                    ImageFolder folder = metadataService.findImageFolder(path);
                    ImageFolder toFolder = metadataService.findImageFolder(to);

                    if (folder == null || toFolder == null) {
                        model.put("pathNotFound", true);
                    } else {
                        try {
                            metadataService.moveImageFolder(folder, toFolder);
                            logger.info ("Moving Folder - Path='" + path + "', To:" + to) ;
                            return true;
                        } catch (NameDuplicationException e) {
                            model.put("duplicate", true);
                        }
                    }
                    return false;
                }

                public String getCatchAllErrorMessage(Exception e) {
                    return "Could not move folder - Path:'" + path + "', To:'" + to + "'";
                }
            };

            return executor.execute(jsonView);
        } else {
            Map <String, Object> model = new HashMap<String, Object>();
            model.put("success", false);
            return new ModelAndView(jsonView, model);
        }
    }

	@RequestMapping(value = "/folders/rename.json")
	public ModelAndView renameImageFolder
			  (
						 @RequestParam(value = "path", required = true) final String path,
						 @RequestParam(value = "to", required = true) final String to,
                         @RequestParam(value = "key", required = true) String key) throws Exception {
        boolean success = false;
        try {
            key = decrypt(key);
            if (key.equals(path)) success = true;
        } catch (Exception ignored) {
            success = false;
        }
        if (success) {

            JSONExecutor executor = new JSONExecutor() {

                public boolean process(Map<String, Object> model) throws Exception {
                    ImageFolder folder = metadataService.findImageFolder(path);
                    if (folder == null) {
                        model.put("pathNotFound", true);
                    } else {
                        try {
                            metadataService.renameImageFolder(folder, to);
                            logger.info ("Renaming Folder - Path='" + path + "', To:" + to) ;
                            return true;
                        } catch (NameDuplicationException e) {
                            model.put("duplicate", true);
                        }
                    }
                    return false;
                }

                public String getCatchAllErrorMessage(Exception e) {
                    return "Could not rename folder - Path:'" + path + "', Name:'" + to + "'";
                }
            };

            return executor.execute(jsonView);
        } else {
            Map <String, Object> model = new HashMap<String, Object>();
            model.put("success", false);
            return new ModelAndView(jsonView, model);
        }
    }

    String key = "9283wu827HS*&977"; // 128 bit key
    private String encrypt (String input) {
        String output = null;
        try {
            // Create key and cipher
            Key aesKey = new SecretKeySpec(key.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");

            // encrypt the text
            cipher.init(Cipher.ENCRYPT_MODE, aesKey);
            byte[] encrypted = cipher.doFinal(input.getBytes());
            output = new BASE64Encoder().encode(encrypted);

        }catch(Exception e) {
            e.printStackTrace();
        }

        return output;
    }

    private String decrypt (String input) {
        String output = null;
        try {
            Key aesKey = new SecretKeySpec(key.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            // decrypt the text
            cipher.init(Cipher.DECRYPT_MODE, aesKey);
            byte[] decordedValue = new BASE64Decoder().decodeBuffer(input);
            output = new String(cipher.doFinal(decordedValue));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return output;
    }

}