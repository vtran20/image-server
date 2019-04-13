<%@page import="com.easysoft.util.WebUtil"%>
<%=WebUtil.findEnvEntryValue("server.id")+":"+WebUtil.findEnvEntryValue("instance.id")%>