#!/bin/bash

# reverse the order of parameters the image server wants to send (rather than subclass)

I2RUN=`which i2run`
I2RUNLOG=/opt/tomcat-ISQA/logs/i2runwrapper.log
export LD_LIBRARY_PATH="/opt/i2/lib"
export CLASSPATH=/opt/i2/java::/opt/i2/java
if [ -z $I2RUN ]
then
  echo " WARNING: Cannot find i2run on path." >> $I2RUNLOG
  I2RUN="i2run"
fi
CMD2RUN="$I2RUN $2 $1 $3"
echo "executing: $CMD2RUN" >> $I2RUNLOG
$I2RUN $2 $1 $3 >> $I2RUNLOG

