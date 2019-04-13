<html>
<head>
	<style type="text/css">
		table { border-collapse: collapse; }
		table th { border: 1px dotted #999; padding:5px; }
		table td { text-align:center; font-size:1.1em; padding:5px; color:#666; border: 1px dotted #999 ; }
	</style>
</head>
<body>
	<table cellspacing="0" cellpadding="0">
		<tr>
			<th>Get Cache Keys (Metadata)</th>
			<th>Get Cache Keys (Images)</th>
			<th>Remove Image Metadata From Cache</th>
			<th>Clear all Cache</th>
		</tr>
		<tr>
			<td><a href="/cache/metadata/keys.json">X</a></td>
			<td><a href="/cache/images/keys.json">X</a></td>
			<td>
				<form method="post" action="/cache/metadata/remove.json">
					<input type="text" name="name" />
					<input type="submit" value="Remove" />
				</form>
			</td>
			<td><a href="/cache/clear.json">X</a></td>
		</tr>		
	</table>
</body>
</html>