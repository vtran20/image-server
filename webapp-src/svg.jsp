<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
	<title>SVG Test Page</title>
	<script type="text/javascript" src="http://ajax.googleapis.com/ajax/libs/jquery/1.4.1/jquery.min.js"></script>
	<script type="text/javascript">
		function createImage () {
			$('#svgForm').attr ('action', '/images/createFromSvg.json') ;
			return true ;
		}
		function getImage () {
			$('#svgForm').attr ('action', '/get/svg.' + $('#format').val()) ;
			return true ;
		}

        function showFontSVG() {
            $('#svg').val("<?xml version=\"1.0\" standalone=\"no\"?>\n" +
            "<svg width=\"3000\" height=\"3000\" viewBox=\"0 0 3000 3000\" zoomAndPan=\"magnify\" contentStyleType=\"text/css\" version=\"1.1\" preserveAspectRatio=\"none\" externalResourcesRequired=\"true\" contentScriptType=\"text/ecmascript\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" xmlns:msvg=\"http://www.seehere.com/2010/metasvg\" xmlns:svg=\"http://www.w3.org/2000/svg\">\n" +
            "    <msvg:meta>\n" +
            "      <msvg:background maxPrintWidth=\"9000\" maxPrintHeight=\"6000\" fileName=\"fc8ee152-0cbe-4bd5-accf-0590eb144802\" composerElementId=\"207\"/>\n" +
            "    </msvg:meta>\n" +
            "    <g transform=\"translate(10,100)\">\n" +
            "      <text width=\"1453\" height=\"212\" fill=\"#000000\" font-size=\"80\" xml:space=\"preserve\" text-weight=\"bold\"\n" +
            "      text-anchor=\"start\">Font List (installed fonts)</text>\n" +
            "    </g>\n" +
            "<g transform=\"translate(10,120)\">\n" +
            "    <g transform=\"translate(100,100)\">\n" +
            "      <text width=\"1453\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Bergamo\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Bergamo</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,250)\">\n" +
            "      <text width=\"1453\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Chantilly\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Chantilly</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,400)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Churchward FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Churchward FS</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,550)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Engravers Gothic FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Engravers</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,700)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Function\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Function</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,850)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Function Script\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Function Script</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1000)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Garamond FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Garamond FS</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1150)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Hudson\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Hudson</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1300)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Legend\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Legend</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1450)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Litho Antique\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Litho Antique</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1600)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Litho Antique ExBd\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Litho Antique ExBd</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1750)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Melville\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Melville</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,1900)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Park Avenue FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Park Avenue FS</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,2050)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Platz Condensed\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Platz Condensed</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,2200)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Rundschrift\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Rundschrift</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,2350)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Salut\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Salut</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,2500)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Typewriter FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Typewriter FS</text>\n" +
            "    </g>\n" +
            "    <g transform=\"translate(100,2650)\">\n" +
            "      <text width=\"2400\" height=\"212\" fill=\"#000000\" font-size=\"100\" font-family=\"Walbaum FS\" xml:space=\"preserve\" text-anchor=\"start\">abcdefghijklmnopqrstuvwxyz Walbaum FS</text>\n" +
            "    </g>\n" +
            "</g>\n" +
            "</svg>");
            return false;
        }
	</script>
</head>
<body>
	<form name="svgForm" method="post" id="svgForm">
		SVG:<br/>
		<textarea id="svg" name="svg" rows="40" style="width:100%"><?xml version="1.0" standalone="no"?>
        </textarea><br/>
		<label>
			Format:
			<select name="format" id="format">
				<option value="jpg">JPG</option>
				<option value="png">PNG</option>
			</select>
		<input type="submit" value="Get Image" onclick="return getImage();" />
		</label><br/>
		Filename: <input type="text" name="filename" value=""/>
		Overwrite: <input type="checkbox" name="overwrite"/>
		<input type="submit" value="Create Image" onclick="return createImage();" />
		        <input type="submit" value="Show Font SVG" onclick="return showFontSVG()" />
	</form>
</body>
</html>
<!-- 


<?xml version="1.0" standalone="no"?>
<svg width="6000" height="3000" viewBox="0 0 6000 3000" zoomAndPan="magnify" contentStyleType="text/css" version="1.1" preserveAspectRatio="none" externalResourcesRequired="true" contentScriptType="text/ecmascript" xmlns:xlink="http://www.w3.org/1999/xlink" xmlns:msvg="http://www.seehere.com/2010/metasvg" xmlns:svg="http://www.w3.org/2000/svg">
    <msvg:meta>
      <msvg:background maxPrintWidth="9000" maxPrintHeight="6000" fileName="fc8ee152-0cbe-4bd5-accf-0590eb144802" composerElementId="207"/>
    </msvg:meta>
    <g transform="translate(10,100)">
      <text width="1453" height="212" fill="#000000" font-size="80" xml:space="preserve" text-weight="bold"
      text-anchor="start">Font List (installed fonts)</text>
    </g>
<g transform="translate(10,120)">
    <g transform="translate(100,100)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Bergamo" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Bergamo</text>
    </g>
    <g transform="translate(100,250)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Chantilly" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Chantilly</text>
    </g>
    <g transform="translate(100,400)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Churchward FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Churchward FS</text>
    </g>
    <g transform="translate(100,550)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Engravers Gothic FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Engravers</text>
    </g>
    <g transform="translate(100,700)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Function" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Function</text>
    </g>
    <g transform="translate(100,850)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Function Script" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Function Script</text>
    </g>
    <g transform="translate(100,1000)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Garamond FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Garamond FS</text>
    </g>
    <g transform="translate(100,1150)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Hudson" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Hudson</text>
    </g>
    <g transform="translate(100,1300)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Legend" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Legend</text>
    </g>
    <g transform="translate(100,1450)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Litho Antique" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Litho Antique</text>
    </g>
    <g transform="translate(100,1600)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Litho Antique ExBd" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Litho Antique ExBd</text>
    </g>
    <g transform="translate(100,1750)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Melville" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Melville</text>
    </g>
    <g transform="translate(100,1900)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Park Avenue FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Park Avenue FS</text>
    </g>
    <g transform="translate(100,2050)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Platz Condensed" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Platz Condensed</text>
    </g>
    <g transform="translate(100,2200)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Rundschrift" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Rundschrift</text>
    </g>
    <g transform="translate(100,2350)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Salut" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Salut</text>
    </g>
    <g transform="translate(100,2500)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Typewriter FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Typewriter FS</text>
    </g>
    <g transform="translate(100,2650)">
      <text width="2400" height="212" fill="#000000" font-size="100" font-family="Walbaum FS" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Walbaum FS</text>
    </g>
    <g transform="translate(2500,100)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Typewriter" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Typewriter</text>
    </g>
    <g transform="translate(2500,300)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Typewriter" font-style="italic" font-weight='bold' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Typewriter Bold Oblique</text>
    </g>
    <g transform="translate(2500,500)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Typewriter" font-style="italic" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Typewriter Oblique</text>
    </g>

    <g transform="translate(2500,700)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Typewriter" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Sans Typewriter regular</text>
    </g>
    <g transform="translate(2500,900)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Regular" xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Sans Regular</text>
    </g>
    <g transform="translate(2500,1100)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans Regular" font-weight='bold' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bold</text>
    </g>
    <g transform="translate(2500,1300)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Bright" font-weight='regular' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bright</text>
    </g>
    <g transform="translate(2500,1500)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Bright" font-weight='bold' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bright Bold</text>
    </g>
    <g transform="translate(2500,1700)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Bright" font-weight='bold' font-style='italic' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bright Bold Italic</text>
    </g>
    <g transform="translate(2500,1900)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Bright" font-weight='demibold' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bright DemiBold </text>
    </g>

    <g transform="translate(2500,2100)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Bright" font-weight='demibold' font-style='italic' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Bright DemiBold Italic</text>
    </g>
    <g transform="translate(2500,2300)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans" font-weight='demibold'  xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Sans DemiBold Italic</text>
    </g>

    <g transform="translate(2500,2500)">
      <text width="1453" height="212" fill="#000000" font-size="100" font-family="Lucida Sans" font-weight='demibold' font-style='italic' xml:space="preserve" text-anchor="start">abcdefghijklmnopqrstuvwxyz Lucida Sans DemiBold Italic</text>
    </g>

</g>
</svg>

 -->