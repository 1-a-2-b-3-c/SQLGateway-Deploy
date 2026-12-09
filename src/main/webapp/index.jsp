<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>SQL Gateway</title>
    <link rel="stylesheet" href="style/main.css" type="text/css"/>
</head>
<body>
    <h1>The SQL Gateway</h1>

    <p>Enter an SQL statement and click Execute button.</p>

    <form action="execute" method="post">
        <label>SQL statement:</label>
        <textarea name="sqlStatement" id="sqlStatement" rows="8" required></textarea>
        <input type="submit" value="Execute">
    </form>

    <p>SQL result:</p>
    ${sqlResult}
</body>
</html>