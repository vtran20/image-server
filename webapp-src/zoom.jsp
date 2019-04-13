<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html>

<head>
	<title>Seadragon Ajax</title>
	<script src="http://seadragon.com/ajax/0.8/seadragon-min.js"type="text/javascript"></script>
	<script type="text/javascript">
		Seadragon.Config.imagePath = "zoom/img/";
		/* Start the viewer */
		function start() {
			var viewer = new Seadragon.Viewer("container");
			viewer.openDzi("zoom/<%= request.getParameter ("filename")%>/dzi.xml");
		}
	</script>
	<style type="text/css">
	body {
		margin: 0px;
	}
	
	#container {
		width: 600px;
		height: 480px;
		background-color: white;
	}
	
	a {
		font-family: Verdana;
		font-size: small;
		text-decoration: none;
		background-color: #F0F0F0;
		line-height: 24px;
		color: #253649;
	}
	
	.style1 {
		background-color: #FAF8B6;
	}
	
	.style2 {
		font-size: small;
		font-family: Verdana;
	}
	
	.style3 {
		border: 1px solid #F5F270;
	}
	
	.style4 {
		color: #444304;
		background-color: #F5F270;
	}
	</style>
</head>

<body onload="start();">

<table cellpadding="10" cellspacing="0" style="width: 100%">
	<tr>
		<td valign="top">
			<b>Images to try:</b>
			<ul>
				<li><a href="zoom.jsp?filename=atouchofred">      atouchofred</a></li>      
				<li><a href="zoom.jsp?filename=beautifulmorning"> beautifulmorning</a></li> 
				<li><a href="zoom.jsp?filename=fishingatdusk">    fishingatdusk</a></li>
				<li><a href="zoom.jsp?filename=goodmorning">      goodmorning</a></li>      
				<li><a href="zoom.jsp?filename=grandcanyon">      grandcanyon</a></li>      
				<li><a href="zoom.jsp?filename=green">            green</a></li>            
				<li><a href="zoom.jsp?filename=halfmoonbaysunset">halfmoonbaysunset</a></li>
				<li><a href="zoom.jsp?filename=spaghettijunction">spaghettijunction</a></li>
				<li><a href="zoom.jsp?filename=sunsetbeach">      sunsetbeach</a></li>      
				<li><a href="zoom.jsp?filename=sweater">          sweater</a></li>          
				<li><a href="zoom.jsp?filename=thelookout">       thelookout</a></li>       
				<li><a href="zoom.jsp?filename=theshelter">       theshelter</a></li>
			</ul>
		</td>
		<td valign="top">
			<b><%= request.getParameter ("filename") == null ? "&nbsp;" : request.getParameter ("filename")%></b>
			<div id="container"></div>
		</td>
	</tr>
</table>

</body>

</html>
