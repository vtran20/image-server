<html>
<head>
	<title>Upload a file please</title>
</head>
<body>
<h1>Please upload a file</h1>

<form method="post" action="/images/upload.json" enctype="multipart/form-data">
	Filename: <input type="file" name="file"/><br/>

<input type="hidden" name="path" value="abc"/>
<input type="hidden" name="imagesPathOverride" value="abc"/>
<input type="hidden" name="generateName" value="on"/>
<input type="hidden" name="skipOptimization" value="on"/>
<!--
	Synchronous: <input type="checkbox" name="synchronous"/><br/>
	Overwrite: <input type="checkbox" name="overwrite"/><br/>
	Skip Optimization: <input type="checkbox" name="skipOptimization"/><br/>
	Generate Unique Filename: <input type="checkbox" name="generateName"/><br/>
	-->
	<input type="submit"/>
</form>
</body>
</html>