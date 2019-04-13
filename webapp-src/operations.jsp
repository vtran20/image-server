<%@ page import="org.apache.commons.lang.StringUtils" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
		  "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
	<script type="text/javascript" src="http://ajax.googleapis.com/ajax/libs/jquery/1.4.1/jquery.min.js"></script>
	<script type="text/javascript">
		function setSrc () {
			var src = $('#before').val() + $('#image').val() + $('#after').val() ;
			$('img').attr ('src', src) ; 
			return false ;
		}
		$(document).ready (function() {
			setSrc() ;
		}) ;
		
	</script>
	<title>Polaroid Test</title>
</head>
<body bgcolor="beige">
<div style="text-align: center;">

	<form name="swapImage">
		<label>Image URL: </label>
		<input type="text" id="before" value="/get/w/500/" size="15" />
		<select name="image" id="image">
			<option value="Desert">Desert</option>
			<option value="atouchofred">ATouchOfRed</option>
			<option value="grandcanyon">GrandCanyon</option>
		</select>
		<input type="text" id="after" value=".png?op=polaroid" size="35"/>
		<input type="submit" value="Generate" onclick="return setSrc()">
		<input type="reset" value="Reset" onclick="">
	</form>
	<br/>
	<br/>
	<img src="/get/w/400/Desert.png?op=polaroid" />
</div>
</body>
</html>