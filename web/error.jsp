<%@ page isErrorPage="true" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // The full error is printed in the Tomcat terminal (for you); visitors only see a friendly message.
    if (exception != null) {
        exception.printStackTrace();
    }
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Museo - Something went wrong</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500&family=Playfair+Display:ital,wght@0,500;1,400&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
    <link rel="stylesheet" href="<%= ctx %>/css/app.css">
</head>
<body class="app">
<main class="page">
    <div class="panel">
        <h1>Something went wrong</h1>
        <p class="muted">The page could not be shown. Please try again. If it keeps happening, check the Tomcat terminal for the error details.</p>
        <p><a class="btn btn-primary" href="<%= ctx %>/login.html">Back to login</a></p>
    </div>
</main>
</body>
</html>
