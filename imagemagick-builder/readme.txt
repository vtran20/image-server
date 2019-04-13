Use this ANT build file to build ImageMagick binaries on RHEL from a source tarball
- http://www.imagemagick.org/script/install-source.php#unix - no sudo/root access is required
when building/installing using this ANT script because the build/install path is customized.

On windows, its not necessary to build from source because binary distributions are available
from the ImageMagick website - http://www.imagemagick.org/script/binary-releases.php#windows. 

For example (/home/smalik/im/ImageMagick-6.6.2-0 is the directory where I untarred the ImageMagick TAR file):

ant clean configure install -Dsrc.dir=/home/smalik/im/ImageMagick-6.6.2-0 -Ddist.dir=/usr/local/sites/imagemagick

ant clean configure install -Dsrc.dir=/home/smalik/im/ImageMagick-6.6.2-0 -Ddist.dir=/usr/local/sites/imagemagick

ant clean configure install -Dsrc.dir=/usr/local/ImageMagick-6.8.0-6 -Ddist.dir=/usr/local/sites/imagemagick

Install on ubuntu
sudo apt-get update
sudo apt-get install imagemagick --fix-missing

https://docs.google.com/document/d/1skb6wunEPVCTi4xznaW8rTGOSCwf17AyMVPb8jWeNi8/edit
