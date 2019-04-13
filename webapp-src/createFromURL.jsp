<html>
<head>
	<title>Specify a URL</title>
</head>
<body>
<h1>Specify an image URL</h1>

<form method="post" action="/images/createFromUrl.json">
	Image URL: <input type="text" size="100" name="url"/><br/>
	VFS Path: <input type="text" size="100" name="path"/><br/>
	Images Path Override: <input type="text" size="100" name="imagesPathOverride"/><br/>
	Synchronous: <input type="checkbox" name="synchronous"/><br/>
	Overwrite: <input type="checkbox" name="overwrite"/><br/>
	Generate Unique Filename: <input type="checkbox" name="generateName"/><br/>
	<input type="submit"/>
</form>
</body>
</html>