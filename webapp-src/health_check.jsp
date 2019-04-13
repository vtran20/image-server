<%@page import="java.io.File"%>
<%@page import="java.sql.ResultSet"%>
<%@page import="java.sql.Statement"%>
<%@page import="javax.sql.DataSource"%>
<%@page import="java.sql.Connection"%>
<%@page import="javax.naming.Context"%>
<%@page import="javax.naming.spi.InitialContextFactory"%>
<%@page import="javax.naming.InitialContext"%>
<%
Connection conn = null;
String server;
String instance;
boolean dbQueryGood = false;
boolean connGood = false;
boolean readNAS = false;
boolean writeNAS = false;
String processedDir = null;
String uploadDir = null;
String originalDir = null;
String imagemagickpath = null;
String i2path = null;
String serverId = null;
String instanceId = null;
boolean overallstatus = true;
String pw = "vu44film";

if ( request.getParameter("check")==null || !pw.equals(request.getParameter("check"))) {
	response.sendError(404);
} // end if 
try {
	Context ctx = new InitialContext();
	try {
		DataSource ds = (DataSource)ctx.lookup("java:comp/env/jdbc/imagesDB");
		serverId = (String)ctx.lookup("java:comp/env/server.id");
		instanceId = (String)ctx.lookup("java:comp/env/instance.id");
		if ( ds != null ) {
			conn = ds.getConnection();
			connGood = true;
		} //end if
	} catch ( Exception ignore ) { out.print( "<p class='badmessage'>Database connection issue: "+ignore.getMessage()+"</p>" ); overallstatus = false;};
	
	try {
		processedDir = request.getSession().getServletContext().getInitParameter("images-path");
		uploadDir = request.getSession().getServletContext().getInitParameter("images-upload-path");
		originalDir = request.getSession().getServletContext().getInitParameter("images-original-path");
		imagemagickpath = request.getSession().getServletContext().getInitParameter("image-magick-path");
		i2path = request.getSession().getServletContext().getInitParameter("i2run-executable");
		if ( processedDir == null ) throw new Exception("images-path is not set!");
		if ( uploadDir == null ) throw new Exception("images-upload-path is not set!");
		if ( originalDir == null ) throw new Exception("images-original-path is not set!");
		if ( imagemagickpath == null ) throw new Exception("imagemagickpath is not set!");
		if ( i2path == null ) throw new Exception("i2-path is not set!");
		
	} catch ( Exception ignore ) { out.print( "<p class='badmessage'>could not load NAS information: "+ignore.getMessage()+"</p>" ); overallstatus = false;};
} catch ( Exception ignore ) {};	
	
%>
<html>
<head>
<style type="text/css">
.good { background-color: green; }
.bad { background-color: red; font-weight: bold }
.badmessage { color: red; text-decoration: blink; }
h4 { color: black; font-family: Verdana; }
p { width: 50% ; }
h1 { width: 50%; }
</style>
</head>

<body>
<% 
if ( conn != null ) {
	Statement st = null;
	ResultSet res = null;
	try {
		st = conn.createStatement();
		res = st.executeQuery("SELECT top 1 name FROM IMAGE");
		if ( res.next() ) dbQueryGood = true;
	} catch ( Exception e ) {
		out.print( "<p class='badmessage'>Database query issue: "+e.getMessage()+"</p>" );
		overallstatus = false;
	} finally {
		if ( res!=null) res.close();
		if ( st!=null) st.close();
		if (conn!=null) conn.close();
	} // end try catch
} // end if
%>

<h2>HEALTH CHECK:  Image Server <%=serverId %>, instance <%=instanceId %></h2>

<%
if ( connGood ) { 
%>
<p class="good"><b>Database connection is GOOD!</b></p>
<%} else { %>
<p class="bad"><b>Database connection is BAD!</b></p>
<%} %>

<%
if ( dbQueryGood ) { 
%>
<p class="good"><b>Database QUERY Capability is GOOD!</b></p>
<%} else { %>
<p class="bad"><b>Database QUERY Capability is BAD!</b></p>
<%} %>

<h4>Checking NAS dirs:</h4>
<h4><%=processedDir %><br/><%=uploadDir %><br/><%=originalDir %><br/></h4>
<%
StringBuffer badMessages = new StringBuffer();
File testFile = null;
if ( processedDir != null ) {
	try {
		testFile = File.createTempFile("VuHEALTHCHECK","XXX", new File(processedDir) );
		if ( !testFile.exists() || !testFile.canRead() || !testFile.canWrite() ) {
			if ( !testFile.exists() || !testFile.canWrite() ) {
				badMessages.append("<br/>"+processedDir+":Cannot WRITE to NAS, can't write: "+testFile);
				overallstatus = false;
			}
			if ( !testFile.canRead() ) {
				badMessages.append("<br/>"+processedDir+":Cannot READ to NAS, can't read: "+testFile);
				overallstatus = false;
			}
		} // end if
		try {
			testFile.delete();
		} catch ( Exception ignore ) {
			badMessages.append("<br/>Cannot DELETE file from NAS: "+ignore.getMessage()+", FILE: "+testFile );
			overallstatus = false;
		}

	} catch  ( Exception e ) {
		badMessages.append(" Cannot WRITE: "+e.getMessage() + " dir: " + processedDir);
		overallstatus = false;
	}
	
} // end if
if ( originalDir != null ) {
	try {
		testFile = File.createTempFile("VuHEALTHCHECK","XXX", new File(originalDir) );
		if ( !testFile.exists() || !testFile.canRead() || !testFile.canWrite() ) {
			if ( !testFile.exists() || !testFile.canWrite() ) {
				badMessages.append("<br/>"+processedDir+":Cannot WRITE to NAS, can't write: "+testFile);
				overallstatus = false;
			}
			if ( !testFile.canRead() ) {
				badMessages.append("<br/>"+processedDir+":Cannot READ to NAS, can't read: "+testFile);
				overallstatus = false;
			}
		} // end if
		try {
			testFile.delete();
		} catch ( Exception ignore ) {
			badMessages.append("<br/>Cannot DELETE file from NAS: "+ignore.getMessage()+", FILE: "+testFile );
			overallstatus = false;
		}

	} catch  ( Exception e ) {
		badMessages.append(" Cannot WRITE: "+e.getMessage() + " dir: " + originalDir);
		overallstatus = false;
	}
	
} // end if
if ( uploadDir != null ) {
	try {
		testFile = File.createTempFile("VuHEALTHCHECK","XXX", new File(uploadDir) );
		if ( !testFile.exists() || !testFile.canRead() || !testFile.canWrite() ) {
			if ( !testFile.exists() || !testFile.canWrite() ) {
				badMessages.append("<br/>"+processedDir+":Cannot WRITE to NAS, can't write: "+testFile);
				overallstatus = false;
			}
			if ( !testFile.canRead() ) {
				badMessages.append("<br/>"+processedDir+":Cannot READ to NAS, can't read: "+testFile);
				overallstatus = false;
			}
		} // end if
		try {
			testFile.delete();
		} catch ( Exception ignore ) {
			badMessages.append("<br/>Cannot DELETE file from NAS: "+ignore.getMessage()+", FILE: "+testFile );
			overallstatus = false;
		}

	} catch  ( Exception e ) {
		badMessages.append(" Cannot WRITE: "+e.getMessage() + " dir: "+uploadDir);
		overallstatus = false;
	}
	
} // end if
%>

<% if ( badMessages.length() > 0 ) { %>
	<p class="bad">BAD: <%= badMessages.toString() %></p>
<% } else { %>
	<p class="good">GOOD</p><h4> Can READ, WRITE, and DELETE.</h4>
<%} %>

<h4>Checking Imagemagic Binary </h4>
<%
File file = new File(imagemagickpath+"/convert");
if ( !file.exists() || !file.canExecute() ) {
	overallstatus = false;
%>
<p class="bad">BAD: Cannot access or execute <%=imagemagickpath%>/convert! </p>
<%} else {%>
<p class="good">GOOD: Can access and execute <%=imagemagickpath%>/convert! </p>
<% } %>

<h4>Checking I2 and Redeye </h4>
<%
file = new File(i2path);
if ( !file.exists() || !file.canExecute() ) {
	overallstatus = false;
%>
<p class="bad">BAD: Cannot access or execute <%=i2path%>! </p>
<%} else {%>
<p class="good">GOOD: Can access and execute <%=i2path%>! </p>
<% } %>

<% if ( overallstatus ) { %>
	<h1 class='good'>Server Status: GOOD</h1>
<%} else { %>
	<h1 class='bad'>Server Status: BAD</h1>
<% }  %>
</body>
</html>
