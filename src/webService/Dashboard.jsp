<page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1">
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1" />
<meta http-equiv="refresh" content="5" />
<style>
	div.banner {
		background-color: blue;
		padding-top:10px;
		padding-left:10px;
		padding-bottom:10px;
	}
	div.toolbar {
		background-color: linen;
		color: #00ff00;
	}
	.toolbar a {
		color: #005500;
		text-decoration: none;
	}
.dropdown {
    position: relative;
    display: inline-block;
}

.dropdown-content {
    display: none;
    position: absolute;
    background-color: #f9f9f9;
    min-width: 160px;
    box-shadow: 0px 8px 16px 0px rgba(0,0,0,0.2);
    padding: 12px 16px;
    z-index: 1;
}

.dropdown:hover .dropdown-content {
    display: block;
}

.right {
	position: absolute;
	right: 0px;
	width: 50px;
}
</style>
<title>App MD</title>
</head>
<body>
<div class=banner>
	<span><b><font color="white">App MD</font></span>
</div>
<div class=toolbar>
	<a href="hc.do">Home</a>&nbsp;&nbsp;&nbsp;
	<div class="dropdown">
		<a href="selective.do">Test</a>
		<div class="dropdown-content">
			<p><a href="hc.do">test all</a></p>
			<p><a href="selective.do">selective test</a></p>
		</div>
	</div>&nbsp;&nbsp;&nbsp;
	<a href="admin.do">Admin</a>&nbsp;&nbsp;&nbsp;
	<a href="history.do">History</a>
		<a href="help.jsp" class="right">help</a>
</div>
<table border=0>
<TR bgcolor='#ddddff'>
	<TD><Center><b>LAST AUTOMATED RUN RESULTS</b></Center></TD>
	<TR><TABLE border=1>
		<TR>
			<TD>RUNTIME</TD><TD>PASSED</TD><TD>WARNING</TD><TD>FAILED</TD>
		</TR>
		<TR>
			<TD>0</TD><TD>0</TD><TD>0</TD><TD>0</TD><TD><A HREF="details.do">Details</A></TABLE>
</table>
</body>
</html>