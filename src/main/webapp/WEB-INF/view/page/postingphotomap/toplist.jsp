<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../common/lang_resource.jsp" %>

<div id="toplistcontents">

<c:choose><c:when test="${nowTabNo == 0}"> <%-- 未チェック --%>
<c:forEach var="e" varStatus="s" items="${result_noncheck}">
<p style="line-height : 7px;">　</p>
<table border=1 id="photo_${e.get('_layer_id')}_${e.get('_orgid')}">
	<tbody>
		<tr>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;border-right-style: hidden;" rowspan="5">
			<c:if test="${e.get('_feature_files')!=null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #ff0000; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #aaaaff; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
			</c:if>
			<c:if test="${e.get('_feature_files')==null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #ff0000; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #aaaaff; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
			</c:if>
			</td>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;" rowspan="5">
			<input type="button" value="<%=lang.__("no check")%>" onclick="onDelete( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<p style="margin-left:3px;margin-right:3px">${disasterTypeLabel}</p> <%-- 2019.07.24 kawada lang.__("disaster type")から変更 --%>
			<%-- <select name="disastype"></select> --%>
			<select name="disastertype" id="disastertype_${e.get('_orgid')}" onchange="changeDisasterType();" style="margin-left:3px;margin-right:3px">
				<option value= "-1"><%=lang.__("-select-")%></option>
				<c:forEach var="event" varStatus="s" items="${aryselectStrs}">
					<option value= "${f:h(event.disaid)}"><c:out value="${f:h(event.disaname)}" /></option>
				</c:forEach>
			</select>
			<br>
			<input type="button" value="<%=lang.__("adoption")%>" onclick="onAdopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("map registration")%>" onclick="onPicture( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("no selection")%>" onclick="onNonadopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			</td>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("comment")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_comment_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender group")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_groupname_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender name")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_senduser_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender contact info")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_sendusertel_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("photo taken time")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_registtime_")}</td>
		</tr>
	</tbody>
</table>

<pre>

</pre>
<hr size=1>
<pre>

</pre>
</c:forEach>
</c:when></c:choose>

<c:choose><c:when test="${nowTabNo == 1}"> <%-- 採用 --%>
<c:forEach var="e" varStatus="s" items="${result_adopt}">
<p style="line-height : 7px;">　</p>
<table border=1 id="photo_${e.get('_layer_id')}_${e.get('_orgid')}">
	<tbody>
		<tr>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;border-right-style: hidden;" rowspan="5">
			<c:if test="${e.get('_feature_files')!=null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #ff0000; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #aaaaff; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
			</c:if>
			<c:if test="${e.get('_feature_files')==null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #ff0000; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #aaaaff; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
			</c:if>
			</td>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;" rowspan="5">
			<input type="button" value="<%=lang.__("no check")%>" onclick="onDelete( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<p style="margin-left:3px;margin-right:3px">${disasterTypeLabel}</p> <%-- 2019.07.24 kawada lang.__("disaster type")から変更 --%>
			<%-- <select name="disastype"></select> --%>
			<select name="disastertype" id="disastertype_${e.get('_orgid')}" onchange="changeDisasterType();" style="margin-left:3px;margin-right:3px">
				<option value= "-1"><%=lang.__("-select-")%></option>
				<c:forEach var="event" varStatus="s" items="${aryselectStrs}">
					<option value="${f:h(event.disaid)}" <c:if test="${f:h(event.disaname) == e.get('_disas_type')}">selected</c:if>><c:out value="${f:h(event.disaname)}" /></option>
				</c:forEach>
			</select>
			<br>
			<input type="button" value="<%=lang.__("Registration")%>" onclick="onRegist( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("map registration")%>" onclick="onPicture( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("no selection")%>" onclick="onNonadopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			</td>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("comment")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_comment_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender group")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_groupname_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender name")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_senduser_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender contact info")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_sendusertel_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("photo taken time")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_registtime_")}</td>
		</tr>
	</tbody>
</table>

<pre>

</pre>
<hr size=1>
<pre>

</pre>
</c:forEach>
</c:when></c:choose>

<c:choose><c:when test="${nowTabNo == 2}"> <%-- 写真登録済 --%>
<c:forEach var="e" varStatus="s" items="${result_picture}">
<p style="line-height : 7px;">　</p>
<table border=1 id="photo_${e.get('_layer_id')}_${e.get('_orgid')}">
	<tbody>
		<tr>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;border-right-style: hidden;" rowspan="5">
			<c:if test="${e.get('_feature_files')!=null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #ff0000; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #aaaaff; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
			</c:if>
			<c:if test="${e.get('_feature_files')==null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #ff0000; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #aaaaff; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
			</c:if>
			</td>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;" rowspan="5">
			<input type="button" value="<%=lang.__("no check")%>" onclick="onDelete( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<p style="margin-left:3px;margin-right:3px">${disasterTypeLabel}</p> <%-- 2019.07.24 kawada lang.__("disaster type")から変更 --%>
			<%-- <select name="disastype"></select> --%>
			<select name="temp" disabled style="margin-left:3px;margin-right:3px">
			</select>
			<br>
			<input type="button" value="<%=lang.__("adoption")%>" onclick="onAdopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("map registration")%>" onclick="onPicture( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("no selection")%>" onclick="onNonadopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			</td>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("comment")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_comment_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender group")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_groupname_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender name")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_senduser_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender contact info")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_sendusertel_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("photo taken time")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_registtime_")}</td>
		</tr>
	</tbody>
</table>

<pre>

</pre>
<hr size=1>
<pre>

</pre>
</c:forEach>
</c:when></c:choose>

<c:choose><c:when test="${nowTabNo == 3}"> <%-- 非採用 --%>
<c:forEach var="e" varStatus="s" items="${result_nonadopt}">
<p style="line-height : 7px;">　</p>
<table border=1 id="photo_${e.get('_layer_id')}_${e.get('_orgid')}">
	<tbody>
		<tr>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;border-right-style: hidden;" rowspan="5">
			<c:if test="${e.get('_feature_files')!=null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #ff0000; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #aaaaff; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
			</c:if>
			<c:if test="${e.get('_feature_files')==null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #ff0000; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #aaaaff; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
			</c:if>
			</td>
			<td valign="top" style="border-left-style: hidden;border-top-style: hidden;border-bottom-style: hidden;" rowspan="5">
			<input type="button" value="<%=lang.__("no check")%>" onclick="onDelete( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<p style="margin-left:3px;margin-right:3px">${disasterTypeLabel}</p> <%-- 2019.07.24 kawada lang.__("disaster type")から変更 --%>
			<%-- <select name="disastype"></select> --%>
			<select name="disastertype" id="disastertype_${e.get('_orgid')}" onchange="changeDisasterType();" style="margin-left:3px;margin-right:3px">
				<option value= "-1"><%=lang.__("-select-")%></option>
				<c:forEach var="event" varStatus="s" items="${aryselectStrs}">
					<option value= "${f:h(event.disaid)}"><c:out value="${f:h(event.disaname)}" /></option>
				</c:forEach>
			</select>
			<br>
			<input type="button" value="<%=lang.__("adoption")%>" onclick="onAdopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("map registration")%>" onclick="onPicture( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" style="width:75px;margin-left:3px;margin-right:3px;cursor:pointer"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			<input type="button" value="<%=lang.__("no selection")%>" onclick="onNonadopt( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )" disabled style="width:75px;margin-left:3px;margin-right:3px"><br> <%-- 2019.07.24 kawada ボタン幅固定 --%>
			</td>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("comment")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_comment_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender group")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_groupname_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender name")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_senduser_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("sender contact info")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_sendusertel_")}</td>
		</tr>
		<tr>
			<td bgcolor=#eeeeee style="padding : 3px 3px;"><%=lang.__("photo taken time")%>：</td>
			<td style="width:100pt;padding : 3px 3px;">${e.get("_registtime_")}</td>
		</tr>
	</tbody>
</table>

<pre>

</pre>
<hr size=1>
<pre>

</pre>
</c:forEach>
</c:when></c:choose>

</div>
