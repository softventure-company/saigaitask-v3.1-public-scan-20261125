<!DOCTYPE html>
<%@include file="../common/lang_resource.jsp" %>
<html style="width:100%; height:100%">
  <head>
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <style>
      body {
        width: 100%;
        height: 100%;
        margin: 0;
        background-color: #000;
      }
      img {
        position: absolute;
        top: 0;
        bottom: 0;
        left: 0;
        right: 0;
        margin: auto;
        max-width: 100%;
        max-height: 100%;
      }
      button {
        position: absolute;
        right: 0.5em;
        bottom: 0.5em;
        font-size: 1.2em;
        z-index: 10;
      }
    </style>
  </head>
  <body>
      <img src="${imageUrl}">
      <button onclick="window.close()"><%=lang.__("Close")%></button>
  </body>
</html>
