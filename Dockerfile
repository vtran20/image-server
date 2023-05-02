FROM openjdk:8-jre-alpine

# Install wget and ImageMagick
RUN apk update && \
    apk add --no-cache wget imagemagick

# Set up Tomcat
ENV CATALINA_HOME /usr/local/tomcat
ENV PATH $CATALINA_HOME/bin:$PATH
ENV TOMCAT_MAJOR 8
ENV TOMCAT_VERSION 8.5.88

RUN wget -q https://dlcdn.apache.org/tomcat/tomcat-$TOMCAT_MAJOR/v$TOMCAT_VERSION/bin/apache-tomcat-$TOMCAT_VERSION.tar.gz && \
    tar xfz apache-tomcat-$TOMCAT_VERSION.tar.gz -C /usr/local && \
    ln -s /usr/local/apache-tomcat-$TOMCAT_VERSION $CATALINA_HOME && \
    rm apache-tomcat-$TOMCAT_VERSION.tar.gz

# Remove all files and folders in webapps directory
RUN rm -rf $CATALINA_HOME/webapps/*

# Copy ROOT.war to Tomcat webapps directory
COPY dist/ROOT.war $CATALINA_HOME/webapps/

# Copy ROOT.xml to Tomcat configuration
COPY env/ROOT.xml $CATALINA_HOME/conf/Catalina/localhost/

# Copy MySQL connector JAR to Tomcat lib directory
COPY build-lib/mysql-connector-java-8.0.25.jar $CATALINA_HOME/lib/

# Add domain alias to server.xml
#RUN sed -i 's/<Host name="localhost" appBase="webapps"\\>/<Host name="localhost" appBase="webapps" aliases="images.webphattai.com">/g' $CATALINA_HOME/conf/server.xml

# Copy image-data folder to /usr/local directory
COPY image-data/ /usr/local/image-data/

# Add volume for image data folder
#VOLUME /usr/local/image-data

EXPOSE 8080

CMD ["catalina.sh", "run"]
