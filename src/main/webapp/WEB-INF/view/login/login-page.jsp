<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../common/lang_resource.jsp" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8" />
<title>${f:h(loginForm.systemname)}</title>
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
<link rel="stylesheet" href="${f:url('/css/screen.css')}"  type="text/css" media="screen" title="default" />
<link rel="stylesheet" type="text/css" href="${f:url('/css/header.css')}" />
<style>
.domCenter{
  position: absolute;
  top: 0px;
  right: 0px;
  bottom: 0px;
  left: 0px;
  margin: auto;
}
.modeChangeBtn {
	padding: 0.5em 1.2em;
	font-size: 1.1rem;
	margin: 0.2rem 0.1rem 0 0.1rem;
	border-radius: 0.3rem 0.3rem 0 0;
}
.modeChangeBtnNoSelect{
	border-top: 1px solid #888;
	border-right: 1px solid #888;
	border-left: 1px solid #888;
    background: #e6e6e6 url(images/ui-bg_glass_75_e6e6e6_1x400.png) 50% 50% repeat-x;
    cursor: pointer;
}
.modeChangeBtnSelect{
	border-top: 1px solid #59b1eb;
	border-right: 1px solid #59b1eb;
	border-left: 1px solid #59b1eb;
	background: #fff url(images/ui-bg_glass_65_ffffff_1x400.png) 50% 50% repeat-x;
}

</style>
<script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
<script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
<%--
<script src="${f:url('/js/jquery.pngFix.pack.js')}" type="text/javascript"></script>
 --%>
<script type="text/javascript">
$(document).ready(function(){
    //$(document).pngFix( );
	reloadindex();
	//setInterval(reloadindex, 20000);//インターバル入れると、ユーザ画面でセッションが切れたときに大量アクセスが発生する

	<c:if test="${loginForm.type=='admin' || loginForm.type=='adminusual'}">
	$(document).on("click", "#submit-login-2", function(){
		if($("[name=type]").val() == "adminusual")
			$("[name=type]").val("admin");
	});
	</c:if>

	<c:if test="${not empty movebyOptions}">
	$('#loginForm').on('submit', function(evt) {
		if ($('#moveby').prop('selectedIndex') > 0 && !$('#registername').val()) {
			alert('「入力者名」を入力してください');
			return false;
		}
		return true;
	});
	</c:if>
});
function reloadindex() {
	//document.location.reload();
	$("#login-info").load("${f:url('/triggerinfo')}/${loginForm.localgovinfoid}");
}
function movepage(flag){
	//$("[name=type]").val(flag ? "page" : "usual");

	<c:if test="${loginForm.type=='page' || loginForm.type=='usual'}">
    if(flag){
    	location.href =  "${f:url('/login?type=page')}";
    }else{
    	location.href =  "${f:url('/login?type=usual')}";
    }
    </c:if>
    <c:if test="${loginForm.type=='admin' || loginForm.type=='adminusual'}">
    if(flag){
    	location.href =  "${f:url('/login?type=admin')}";
    }else{
    	location.href =  "${f:url('/login?type=adminusual')}";
    }
    </c:if>
}
</script>
</head>
<body id="login-bg">


<div id="login-info">
	<div id="logininfo_box_1" class="logininfo_box"></div>
</div>


<form:form modelAttribute="loginForm">
<div id="login-tabs" style="width:500px;margin: 0 auto; background:none;background-color:#cccccc;">

	<% FormUtils.printToken(out, request); %>
	<form:hidden path="currenttab" value="0" id="currenttab" />
	<form:hidden path="localgovinfoid"/>
	<form:hidden path="returnpath"/>
	<form:hidden path="type"/>

	<div style="width: 100%; display: flex; border-bottom: 1px solid #888; margin-bottom: 1rem;">
<c:if test="${loginForm.type=='page' || loginForm.type=='admin'}">
	<div class="modeChangeBtn modeChangeBtnSelect" style=""><%=lang.__("Disaster")%></div>
	<div class="modeChangeBtn modeChangeBtnNoSelect" onClick="movepage(false);"><%=lang.__("Normal")%></div>
</c:if>
<c:if test="${loginForm.type=='usual' || loginForm.type=='adminusual'}">
	<div class="modeChangeBtn modeChangeBtnNoSelect" onClick="movepage(true);"><%=lang.__("Disaster")%></div>
	<div class="modeChangeBtn modeChangeBtnSelect" style=""><%=lang.__("Normal")%></div>
</c:if>
	</div>


<div id="login-holder">
	<div id="loginbox" style="border:none; padding-bottom: 1rem;">
		<div id="loginbox-title">${f:h(loginForm.systemname)} <%=lang.__("Login")%></div>
<c:if test="${loginForm.type=='admin' || loginForm.type=='adminusual'}">
		<div id="loginbox-title"><%=lang.__("(Admin Window)")%></div>
</c:if>
		<p></p>
		<br />

		<div id="login-inner">
			<table border="0" cellpadding="0" cellspacing="0">
<c:if test="${0<loginForm.localgovinfoid && loginForm.type=='page'}">
			<%-- 記録データが無い場合は、災害種別を選択してログインする --%>
			<c:choose>
				<c:when test="${fn:length(trackDatas) == 0}">
					<c:if test="${!disasterCombined}">
				<tr>
					<th><%=lang.__("Disaster type")%></th>
						<c:if test="${(loginForm.disasterid != 0)}">
							<form:hidden path="disasterid"/>
						</c:if>
					<td>
						<form:select path="disasterid" cssClass="styledselect">
							<c:if test="${fn:length(disasterItems)!=1}">
								<form:option value=""> <%=lang.__("Select.")%></form:option>
							</c:if>
							<c:forEach var="e" varStatus="s" items="${disasterItems}">
								<form:option value="${e.id}"> ${f:h(e.name)} </form:option>
							</c:forEach>
			  			</form:select>
			  		</td>
				</tr>
					</c:if>
					<c:if test="${disasterCombined}">
						<input type="hidden" name="disasterid" value="1" >
					</c:if>
				</c:when>
			<%-- 記録データがある場合は、災害データを選択してログインする --%>
				<c:otherwise>
				<tr>
					<th><%=lang.__("Disaster name")%></th>

					<c:set var="dis" value="false" />
					<%-- 1つしかないなら、選ばせない --%>
					<c:if test="${fn:length(trackDatas) == 1}">
						<c:set var="dis" value="true" />
						<form:hidden path="trackdataid"/>
					</c:if>

					<td>
						<form:select path="trackdataid" cssClass="styledselect" disabled="${dis}">
							<c:forEach var="e" varStatus="s" items="${trackDatas}">
								<form:option value="${e.id}"> ${f:h(e.name)} </form:option>
							</c:forEach>
						</form:select>
					</td>
				</tr>
				</c:otherwise>
			</c:choose>
</c:if>
<c:if test="${(0<loginForm.localgovinfoid && loginForm.type=='page') || loginForm.type=='usual'}">
				<tr>
					<th><%=lang.__("Input name")%></th>
	  				<td><form:input path="registername" value=""  onfocus="this.value=''" cssClass="login-inp" /></td>
				</tr>
</c:if>
<c:if test="${not empty movebyOptions}">
				<tr>
					<th><%=lang.__("Movement method")%></th>
					<td>
						<form:select path="moveby" cssClass="styledselect">
							<c:forEach var="e" varStatus="s" items="${movebyOptions}">
								<form:option value="${e}"> ${f:h(e)} </form:option>
							</c:forEach>
						</form:select>
					</td>
				</tr>
</c:if>
<c:if test="${loginForm.type=='page' || loginForm.type=='admin'}">
				<tr>
					<th><%=lang.__("Group name<!--2-->")%></th>
	  				<td><form:input path="groupid" value=""  onfocus="this.value=''" cssClass="login-inp" /></td>
				</tr>
				<tr>
					<th><%=lang.__("Password")%></th>
					<td><input type="password" name="password" value=""  onfocus="this.value=''" class="login-inp" /></td>
				</tr>

</c:if>
<c:if test="${loginForm.type=='usual' || loginForm.type=='adminusual'}">
				<tr>
					<th><%=lang.__("Unit name<!--2-->")%></th>
	  				<td><form:input path="unitid" value=""  onfocus="this.value=''" cssClass="login-inp" />
				</tr>
				<tr>
					<th><%=lang.__("Password")%></th>
					<td><input type="password" name="password2" value=""  onfocus="this.value=''" class="login-inp" /></td>
				</tr>
</c:if>

<c:if test="${0<loginForm.localgovinfoid && loginForm.type=='page'}">
				<tr>
					<th><%=lang.__("Map display")%></th>
					<td>
						<form:radiobutton path="mapVisible" value="1" /> <%=lang.__("Display")%>
						<form:radiobutton path="mapVisible" value="0" /> <%=lang.__("Hide")%>
					</td>
				</tr>
</c:if>
				<tr>
					<th><%=lang.__("Language code")%></th>
					<td>
						<form:select path="langCode" cssClass="styledselect">
							<c:forEach var="e" varStatus="s" items="${multilangInfoItems}">
								<form:option value="${e.code}" > ${f:h(e.name)} </form:option>
							</c:forEach>
						</form:select>
					</td>
				</tr>
				<tr>
					<th></th>
<c:if test="${loginForm.type=='page' || loginForm.type=='admin'}">
					<td>
						<c:if test="${(!bmaster)}"><input type="submit" name="logintask" class="submit-login" id="submit-login-1" value="<%=lang.__("Login")%>" /></c:if>
						<!--<c:if test="${(loginForm.disasterid == 0)}"><input type="submit" name="loginview" value="閲覧ログイン" /></c:if>-->
						<c:if test="${(bmaster)}"><input type="submit" name="loginmaster" value="<%=lang.__("Master login")%>" /></c:if>
					</td>
</c:if>
<c:if test="${loginForm.type=='usual' || loginForm.type=='adminusual'}">
					<td>
						<c:if test="${(!bmaster)}"><input type="submit" name="loginusual" class="submit-login" id="submit-login-2" value="<%=lang.__("Login")%>" /></c:if>
						<!--<c:if test="${(loginForm.disasterid == 0)}"><input type="submit" name="loginview" value="閲覧ログイン" /></c:if>-->
						<c:if test="${(bmaster)}"><input type="submit" name="loginmasterusual" value="<%=lang.__("Master login")%>" /></c:if>
					</td>
</c:if>
				</tr>
			</table>
			<font color="red"><ul><c:forEach var="msg" items="${errors}"><li><c:out value="${f:h(msg)}" escapeXml="false"/></li></c:forEach></ul></font>
		</div>

		<div style="margin:1.5em auto 1em auto; width:fit-content; filter: brightness(0.95); text-align:center;"">
			<div style="font-size: medium; font-weight: bold;">
				<%=lang.__("login for sp")%>
			</div>
			<div style="font-size: small; font-weight: bold; color: #555; margin-top: 0.3em;">
			    <%=lang.__("You can also navigate by tapping the QR image")%>
			</div>
			<a href="/SaigaiTask/sp">
				<img src="${smartPhoneQR}" style="margin:0.5em 0 0 0.5em;">
			</a>
		</div>
	</div>
 </div>

</div>

</form:form>

<%-- セキュリティ対策でバージョン表示は管理画面に移動
<div style="position: absolute; bottom: 0%; right: 0%;">
	<%-- <span title="${f:h(versionDetail)}"><c:if test="${! empty version}">Ver ${f:h(version)}</c:if></span> -- %>
	<span title="">${f:h(versionDetail)}</span>
</div>
 --%>
</body>
</html>
