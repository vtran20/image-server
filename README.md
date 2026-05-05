# Image Server

Image Server is a Java/Tomcat web application for storing, preprocessing, and serving images through HTTP. It accepts uploads or remote image URLs, stores image metadata in a relational database, keeps original and processed image files on disk, and uses ImageMagick to generate resized images, transformed derivatives, SVG renders, and Deep Zoom compatible tiles.

The project builds a `ROOT.war`, so it is intended to run as the root webapp in Tomcat.

## What It Does

- Upload one or more images and store metadata in the `IMAGE` and `FOLDER` tables.
- Store originals, pending uploads, processed images, and cache data in configurable filesystem paths.
- Process images immediately or queue them for background preprocessing.
- Convert processed images into pyramid TIFFs (`ptif`) for tiled zoom support.
- Serve images at original size, constrained width, constrained height, or bounded width and height.
- Apply ImageMagick-backed operations through `op` query parameters.
- Serve Deep Zoom Image (`dzi.xml`) metadata and zoom tiles.
- Convert inline SVG to image bytes or persist the rendered SVG output.
- Expose JSON endpoints for image, folder, and cache administration.

## Tech Stack

- Java web application built with Ant.
- Spring MVC 3.x controllers and XML bean configuration.
- Tomcat servlet container.
- ImageMagick `convert` and `identify` for all image processing.
- Ehcache for image and metadata caching.
- JDBC metadata persistence, configured through Tomcat JNDI as `jdbc/imagesDB`.
- Filesystem persistence for original, uploaded, and processed image binaries.
- Bundled legacy JSP pages for upload, cache, zoom, SVG, and operation testing.

## Project Layout

```text
src/                         Java source and runtime properties
webapp-src/                  JSPs, static assets, WEB-INF config, and vendored JARs
webapp-src/WEB-INF/web.xml   Servlet, filter, CORS, and default context-param config
webapp-src/WEB-INF/images-servlet.xml
                             Spring MVC, service, cache, operation, and scheduler config
webapp-src/WEB-INF/images-cache.xml
                             Ehcache configuration
db/                          MySQL and SQL Server schema/sample scripts
env/ROOT.xml                 Tomcat context sample used by local/Docker deployment
build.xml                    Ant build for build/ and dist/ROOT.war
Dockerfile                   Tomcat 8.5 + Java 8 + ImageMagick runtime image
readme.txt                   Older local deployment notes
```

## Prerequisites

- JDK compatible with this legacy codebase.
- Apache Ant.
- Tomcat 8.x for local deployment, or Docker.
- ImageMagick installed on the runtime host.
- A database with the image metadata schema loaded.
- The JDBC driver available to Tomcat. The repo includes `build-lib/mysql-connector-java-8.0.25.jar`.

## Build

Build the WAR with Ant:

```sh
ant dist
```

The output is:

```text
dist/ROOT.war
```

`build.sh` is a small convenience script that runs:

```sh
git pull
ant dist
```

## Local Tomcat Run

The legacy local flow copies the Tomcat context and generated WAR into a local Tomcat install:

```sh
cp env/ROOT.xml /path/to/apache-tomcat/conf/Catalina/localhost/
cp dist/ROOT.war /path/to/apache-tomcat/webapps/
```

Then start or restart Tomcat. The older `readme.txt` points at this local path:

```sh
/Users/vutran/Oracle/Content/Servers/apache-tomcat-8.5.79
```

## Docker Run

The `Dockerfile` expects `dist/ROOT.war`, `env/ROOT.xml`, `build-lib/mysql-connector-java-8.0.25.jar`, and `image-data/` to exist before the image is built.

```sh
ant dist
docker build -t image-server .
docker run --rm -p 8080:8080 image-server
```

The Docker image installs ImageMagick, downloads Tomcat 8.5, deploys the WAR as `ROOT.war`, copies `env/ROOT.xml` into Tomcat's localhost config, and exposes port `8080`.

## Runtime Configuration

Most runtime settings are Tomcat context parameters or Spring placeholders. Defaults live in `webapp-src/WEB-INF/web.xml`; deployment overrides live in `env/ROOT.xml`.

Important settings:

| Setting | Purpose |
| --- | --- |
| `image-magick-path` | Directory containing ImageMagick `convert` and `identify`. |
| `ehcache-diskstore-path` | Disk path for Ehcache overflow/persistence. |
| `images-path` | Root directory for processed images. |
| `images-upload-path` | Root directory for queued upload files. |
| `images-original-path` | Root directory for original images. |
| `images-server-domain` | Base URL used in upload JSON responses. |
| `images-tile-size` | Deep Zoom tile size, default `256`. |
| `images-tile-overlap` | Deep Zoom tile overlap, default `1`. |
| `images-tile-quality` | JPEG quality for zoom tiles, default `92`. |
| `default-image-quality` | Default rendered image quality, default `92`. |
| `optimizer-factor` | Fraction of available processors used for concurrent optimization. |

`env/ROOT.xml` contains deployment-specific database and filesystem values. Treat it as an environment template and keep production credentials outside the repository where possible.

## Metadata Schema

The core metadata model is stored in two tables:

- `FOLDER`: virtual folder tree with parent folder references.
- `IMAGE`: image identity, extension, folder link, dimensions, zoom levels, processing flag, sizes, path override, and original filename.

Schema files are available under:

- `db/mysql.sql`
- `db/sqlserver/`

## Processing Flow

1. Upload endpoints receive a multipart file, remote URL, or SVG payload.
2. The requested virtual folder is created if it does not exist.
3. Originals are stored under `images-original-path`.
4. If `synchronous=true` or `skipOptimization=true`, the image is processed during the request.
5. Otherwise, the upload is stored under `images-upload-path` and a background task processes queued rows every 10 seconds.
6. Normal processing converts the image to pyramid TIFF using ImageMagick:

```text
convert - -depth 8 ptif:-[<tile-size>x<tile-size>]
```

7. Metadata is updated with dimensions, zoom levels, sizes, timestamps, and processed status.
8. Processed files are stored under `images-path`.

The configured `SitePathResolver` stores images under a site/path override when `imagesPathOverride` is provided.

## Public Image API

Image responses are served by extension. Use `.jpg`, `.png`, or `.image`; `.image` resolves to the configured default format.

| Route | Description |
| --- | --- |
| `GET /get/{name}.jpg` | Serve an image at native dimensions. |
| `GET /get/w/{width}/{name}.jpg` | Serve image constrained to a width. |
| `GET /get/h/{height}/{name}.jpg` | Serve image constrained to a height. |
| `GET /get/w/{width}/h/{height}/{name}.jpg` | Serve image inside a width/height box. |
| `GET /get/h/{height}/w/{width}/{name}.jpg` | Same as above with path order reversed. |
| `GET /file/{uniqueId}/{filename}.{ext}` | Serve the original stored file for an image record. |
| `GET /zoom/{name}/dzi.xml` | Serve Deep Zoom metadata. |
| `GET /zoom/{name}/dzi_files/{layer}/{tileX}_{tileY}.jpg` | Serve a Deep Zoom tile. |
| `GET /get/svg.png?svg=...` | Render inline SVG to image bytes. |

Common query parameters:

| Parameter | Purpose |
| --- | --- |
| `op` | Image operation in `operation|params` format. Multiple `op` values are allowed. |
| `q` | Output quality. |
| `notfound` | Fallback image name used when requested metadata is missing. |
| `processNow` | If true, process an unprocessed original during the request. |

The `ImageOperationFilter` also rewrites underscores to pipes inside `op`, so `op=rotate_90` becomes `op=rotate|90`.

## Image Operations

Operations are Spring prototype beans registered in `images-servlet.xml`.

| Operation | Example | Notes |
| --- | --- | --- |
| `scale` | `op=scale|500x500,white` | Resize into dimensions; optional background or `distort`. |
| `crop` | `op=crop|10,20,300,200` | Crop using native-resolution coordinates. |
| `rotate` | `op=rotate|90,white` | Rotate clockwise; optional background. |
| `brightness` | `op=brightness|10` | Adjust brightness percentage. |
| `contrast` | `op=contrast|1.2,50` | Adjust contrast; optional threshold. |
| `saturation` | `op=saturation|20` | Adjust saturation percentage. |
| `sharpen` | `op=sharpen|1.0` | Sharpen with radius. |
| `sepia` | `op=sepia|80` | Sepia threshold percentage. |
| `bw` | `op=bw` | Black and white conversion. |
| `hflip` | `op=hflip` | Horizontal flip. |
| `vflip` | `op=vflip` | Vertical flip. |
| `mask` | `op=mask|...` | Apply a mask operation. |
| `polaroid` | `op=polaroid` | Apply a polaroid-style transform. |
| `colormatrix` | `op=colormatrix|...` | Apply a color matrix. |
| `stripProfiles` | `op=stripProfiles` | Strip image profiles. |

Example:

```text
/get/w/600/example.jpg?op=rotate_90&op=sharpen_1.0&q=90
```

## Admin JSON API

| Route | Method | Description |
| --- | --- | --- |
| `/images/upload.json` | `POST` | Upload one file in the `file` field. |
| `/images/uploads.json` | `POST` | Upload multiple files in `files[]`; response matches jQuery File Upload style. |
| `/images/createFromUrl.json` | `GET`, `POST` | Fetch a remote image URL and save it. |
| `/images/createFromSvg.json` | `GET`, `POST` | Render SVG and save it as an image. |
| `/images/remove.json` | `GET`, `POST`, `DELETE` | Remove image metadata and files. |
| `/images/rename.json` | `GET`, `POST` | Rename an image. |
| `/images/move.json` | `GET`, `POST` | Move an image to another folder. |
| `/images/updateProcessedFlag.json` | `GET`, `POST` | Update an image processing status flag. |
| `/images/info.json` | `GET`, `POST` | Return image metadata and folder details. |
| `/folders/folders.json` | `GET` | List child folders for a path. |
| `/folders/images.json` | `GET` | List image metadata for a path with paging and sorting. |
| `/folders/create.json` | `GET` | Create a folder. |
| `/folders/remove.json` | `GET` | Remove an empty folder. |
| `/folders/move.json` | `GET` | Move a folder. |
| `/folders/rename.json` | `GET` | Rename a folder. |

Common upload parameters:

| Parameter | Purpose |
| --- | --- |
| `path` | Virtual folder path. Backslashes are normalized to slashes. |
| `generateName` | Generate a unique server-side name. |
| `overwrite` | Replace existing metadata/files with the same base name. |
| `synchronous` | Process during the request instead of background processing. |
| `skipOptimization` | Save without PTIFF optimization. |
| `imagesPathOverride` | Store under a site/path-specific subdirectory. |
| `resizeWidth` | When numeric, cap stored processed width; default upload value is `2200`. |

Some destructive folder and image routes require an encrypted `key` parameter generated by the application UI.

## Cache API

| Route | Description |
| --- | --- |
| `/cache/{cacheName}/info.json` | Return live cache statistics. |
| `/cache/{cacheName}/keys.json` | Return cache keys. |
| `/cache/clear.json` | Clear all caches. |
| `/cache/{cacheName}/clear.json` | Clear one cache. |
| `/cache/metadata/remove.json?name={name}` | Remove one image metadata cache entry. |
| `/cache/{cacheName}/disable.json` | Disable one cache. |
| `/cache/{cacheName}/enable.json` | Enable one cache. |

Configured caches are `images` and `metadata`.

## Utility JSPs

The webapp includes legacy JSP utility pages such as:

- `upload.jsp`, `upload_new.jsp`, `upload_edit.jsp`, `test_upload.jsp`
- `operations.jsp`, `colormatrix.jsp`, `zoom.jsp`, `svg.jsp`
- `cache.jsp`, `server.jsp`, `build.jsp`, `health_check.jsp`

These pages are useful for manual local testing, but review access controls before exposing them publicly.

## Deployment Notes

- `deploy.sh` is a legacy Tomcat 7 deployment helper for `/usr/local/tomcat7-01`.
- The app is deployed as `ROOT.war`, so all routes above assume the root context.
- Tomcat must provide the `jdbc/imagesDB` JNDI resource.
- Filesystem directories must be readable and writable by the Tomcat process.
- ImageMagick path must point to a directory containing `convert` and `identify`.
- The CORS filter currently allows `http://localhost` and `http://images.webphattai.com`.

## Security Notes

This is a legacy application and several operational surfaces deserve care before internet exposure:

- Keep database credentials and deployment secrets out of committed context files.
- Restrict access to admin JSON endpoints and utility JSP pages.
- Review CORS origins for the target environment.
- Validate remote URL ingestion policy for `/images/createFromUrl.json`.
- Avoid exposing cache and health-check endpoints without authentication.
