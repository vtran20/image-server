<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head><title>Color Matrix Test Page</title></head>
<body>
<script type="text/javascript">
	function prepareSubmit() {
		var action = "/get/" + document.matrixForm.imageName.value + ".image?";
		document.matrixForm.action = action;
		document.matrixForm.op.value = "colormatrix|" + document.matrixForm.matrix.value;
	}
</script>
<form name="matrixForm" method="get">
	Image Name: <input name="imageName" type="text" size="20"><br/>
	<input type="hidden" name="op"/>
	Matrix: <textarea name="matrix" rows="6" cols="26"></textarea><br/>
	<input type="submit" value="Apply Matrix" onclick="prepareSubmit();"/>
</form>

</body>
</html>