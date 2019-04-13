<html>
<head>
    <title>Upload a file please</title>
</head>
<body>
<h1>Please upload a file</h1>

<form method="post" action="/images/upload.json" enctype="multipart/form-data">
    Filename: <input type="file" name="file"/><br/>
    VFS Path: <input type="text" size="100" name="path" value="abc"/><br/>
    Image Path Override: <input type="text" size="100" name="imagesPathOverride" value="abc"/><br/>
    Synchronous: <input type="checkbox" name="synchronous"/><br/>
    Overwrite: <input type="checkbox" name="overwrite"/><br/>
    Skip Optimization: <input type="checkbox" name="skipOptimization" checked=""/><br/>
    Generate Unique Filename: <input type="checkbox" name="generateName" checked=""/><br/>
    Resize Width: <input type="text" size="100" name="resizeWidth" value=""/><br/><br/>
    <input type="submit"/>
</form>
</body>
</html>