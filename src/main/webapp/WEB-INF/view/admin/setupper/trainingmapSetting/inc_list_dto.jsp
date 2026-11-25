<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
		<c:if test="${0<fn:length(listDto.columnNames) }">
		<div style="display:flex">
		<table border="1" cellpadding="3" cellspacing="2" id="${listDto.styleId}" class="tablesorter shortline" style="margin-left:10px;">
			<c:if test="${!empty listDto.title }">
			<caption style="font-weight: bold; font-size: large;">${listDto.title}</caption>
			</c:if>
			<thead>
				<tr id="column-header">
					<c:if test="${listDto.totalable}"><th class=""></th></c:if>
					<c:forEach varStatus="s" items="${listDto.columnNames}">
					<th id="column-${s.index}">${s.current}</th>
					</c:forEach>
					<c:if test="${!empty mapmasterInfo.trainingmapid && mapmasterInfo.trainingmapid != ''}">
					<th colspan="2"><%=lang.__("copy to  master map for drill")%></th>
					</c:if>
				</tr>
			</thead>
			<tbody>
				<c:forEach varStatus="s" items="${listDto.columnValues}">
				<tr>
					<c:if test="${listDto.totalable}"><td class=""></td></c:if>
					<c:forEach varStatus="s2" items="${s.current}">
					<c:set var="st2" value="text-align:${listDto.typeItems[listDto.columnNames[s2.index]]=='number'?pageDto.number_align:pageDto.text_align}" />
						<td class="showtip" headers="column-${s2.index}" style="${st2}; ${s2.current==lang.__('Not yet transformation')?'background-Color:yellow;':''}">${listDto.typeItems[name]}<c:if test="${s2.current!='null'}">${s2.current}</c:if></td>
					</c:forEach>
					<c:if test="${!empty mapmasterInfo.trainingmapid && mapmasterInfo.trainingmapid != ''}">
					<td><button name="${s.current[0]}" onclick="layerCopy(this.name, 1)"><%=lang.__("Duplicate only the latest data")%></button></td>
					<td><button name="${s.current[0]}" onclick="layerCopy(this.name, 3)"><%=lang.__("Duplicate data in empty state")%></button></td>
					</c:if>
				</tr>
				</c:forEach>
			</tbody>
		</table>
		
		<!-- 訓練マップ -->
		<table border="1" cellpadding="3" cellspacing="2" id="${trainingmapListDto.styleId}" class="tablesorter shortline" style="margin-left:10px;">
			<c:if test="${!empty trainingmapListDto.title}">
			<caption style="font-weight: bold; font-size: large;"><nobr>${trainingmapListDto.title}</nobr></caption>
			</c:if>
			<thead>
				<tr id="column-header">
					<c:if test="${trainingmapListDto.totalable}"><th class=""></th></c:if>
					<c:forEach varStatus="s" items="${trainingmapListDto.columnNames}">
					<th id="column-${s.index}">${s.current}</th>
					</c:forEach>
				</tr>
				<c:if test="${trainingmapListDto.totalable}">
				<tr id="total-header">
					<td class="sum"><%=lang.__("Total<!--2-->")%></td>
					<c:forEach var="name" varStatus="s" items="${trainingmapListDto.columnNames}">
					<td class="sum" headers="column-${s.index}">${trainingmapListDto.sumItems[name]}</td>
					</c:forEach>
				</tr>
				</c:if>
			</thead>
			<tbody>
				<c:forEach varStatus="s" items="${trainingmapListDto.columnValues}">
				<tr>
					<c:if test="${trainingmapListDto.totalable}"><td class=""></td></c:if>
					<c:forEach varStatus="s2" items="${s.current}">
					<c:set var="st2" value="text-align:${trainingmapListDto.typeItems[trainingmapListDto.columnNames[s2.index]]=='number'?pageDto.number_align:pageDto.text_align}" />
					<td class="showtip" headers="column-${s2.index}" style="${st2}; ${s2.current==lang.__('Not yet transformation')?'background-Color:yellow;':''} height:25px;">${trainingmapListDto.typeItems[name]}<c:if test="${s2.current!='null'}">${s2.current}</c:if></td>
					</c:forEach>
				</tr>
				</c:forEach>
			</tbody>
		</table>
		
		</div>
		<script type="text/javascript">
		$(function() {
		    $("#${listDto.styleId}, #${trainingmapListDto.styleId}").tablesorter({
		    	//widgets: ['zebra'],
				headers: {
		//<c:forEach var="e" varStatus="s" items="${listDto.columnNames}">
		//				${s.index}:{sorter:false},
		//</c:forEach>
				},
				<c:if test="${!empty listDto.defsort}">
				sortList: [[${f:h(listDto.defsort)}]]
				</c:if>
		    }).bind("sortEnd", function(sorter) {
				currentSort = sorter.target.config.sortList;
				SaigaiTask.PageURL.override({
					sort: currentSort.join(",")
				});
			});
		
		    // テーブルの各セルに対して、パディング設定
			$("#${listDto.styleId} td , #${trainingmapListDto.styleId} td, th").css("padding", "0 10px");
			// テーブルヘッダの背景色をグレーに変更
			$("#${listDto.styleId} thead tr, #${trainingmapListDto.styleId} thead tr").css("background-color", "#ddd");
		    
			//ボタンのスタイル設定
			$(".dialog-button").button();
		});

		function layerCopy(id, copy) {
			if ("${!empty mapmasterInfo.trainingmapid && mapmasterInfo.trainingmapid != ''}" == "true") {
				var body = $('body');
				body.mask(lang.__("duplicating ..."));
				$.ajax({
					url : "${f:url('/admin/setupper/trainingmapSetting/layerCopy')}",
					type : "POST",
					data: {
						layerid: id,
						copy: copy
					},
					dataType : "json",
					contentType: "application/x-www-form-urlencoded; charset=UTF-8",
					success : function(data, dataType){
						body.unmask();
						alert(data.msg);
						window.location = SaigaiTask.contextPath+'/admin/setupper/trainingmapSetting';
					},
					error: function(XMLHttpRequest, textStatus, errorThrown) {
						bodyDialog.unmask();
						alert("error : "+textStatus);				
					}
				});
			} else {
				alert(lang.__("The master map for drill not be copied because not created."))
			}
		}
		</script>
		</c:if>
