package jp.ecom_plat.saigaitask.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.Vector;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jakarta.annotation.Resource;
import jakarta.transaction.HeuristicMixedException;
import jakarta.transaction.HeuristicRollbackException;
import jakarta.transaction.NotSupportedException;
import jakarta.transaction.RollbackException;
import jakarta.transaction.SystemException;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.FeatureResult.FileResult;
import jp.ecom_plat.map.db.writer.FeatureGeoJSONWriter;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypemicroInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.form.xics.XicsGeospatialForm;
import jp.ecom_plat.saigaitask.util.Config;

@org.springframework.stereotype.Service
public class Sip4dMicroExportService extends Sip4dExportService {
	private static final Logger logger = LogManager.getLogger(Sip4dMicroExportService.class);
	private static final SimpleDateFormat datetimeFormatUTC = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
	static {
		datetimeFormatUTC.setTimeZone(TimeZone.getTimeZone("UTC"));
	}

	@Resource
	protected H3indexService h3indexService;

	public void uploadZip(
			Sip4dinfotypemicroInfo sip4dinfotypeInfoMicro, OutputStream os, TracktableInfo tracktableInfo,
			LocalgovInfo localgovInfo,Sip4duploadInfo sip4duploadInfo, Long orgid, XicsGeospatialForm xicsGeospatialForm,
			Vector<FileResult> oldFileList, Vector<FileResult> latestFileList) {
		try {
			Sip4dinfotypeInfo sip4dinfotypeInfo = new Sip4dinfotypeInfo();
			BeanUtils.copyProperties(sip4dinfotypeInfo, sip4dinfotypeInfoMicro);
			MSip4dBuilder builder = new MSip4dBuilder(sip4duploadInfo, false, null, orgid, xicsGeospatialForm,
					oldFileList, latestFileList);
			builder.uploadZip(sip4dinfotypeInfo, os, tracktableInfo, localgovInfo.getSip4dversion());

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private class MSip4dBuilder extends TimerTask {
		private Long orgid;
		private XicsGeospatialForm xicsGeospatialForm;
		private Vector<FileResult> oldFileList;
		private Vector<FileResult> latestFileList;
		private List<DiffFile> diffFileList = new ArrayList<>();
		private String ttid;

		private MSip4dBuilder(Sip4duploadInfo sip4duploadInfo, boolean background, Long sip4dinfotypeinfoid, Long orgid, XicsGeospatialForm xicsGeospatialForm,
				Vector<FileResult> oldFileList, Vector<FileResult> latestFileList) {
			super(sip4duploadInfo, background, sip4dinfotypeinfoid);
			this.orgid = orgid;
			this.xicsGeospatialForm = xicsGeospatialForm;
			this.localgovInfo = localgovInfoService.findById(sip4duploadInfo.getLocalgovinfoid());
			this.oldFileList = oldFileList;
			this.latestFileList = latestFileList;

	        // 災害取得
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, false);
			List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, true);
			if (trainingTrackDataList.size() > 0) {
				isTraining = true;
				trackData = trainingTrackDataList.get(0);
			}
			else if (trackDataList.size() > 0) {
				isTraining = false;
				trackData = trackDataList.get(0);
			}
		}

		// 画像ファイル追加
		@Override
		protected void makeOtherFile(LayerInfo layerInfo, ZipOutputStream zos, boolean addAttrUpdate, Date modified) throws Exception {
			// 前回との画像ファイルの差分取得
			retDiffFeatureFiles(oldFileList, latestFileList, diffFileList, modified);
			// 追加画像のみzipに出力する
			includeFeatureImages(layerInfo, orgid, zos, addAttrUpdate, oldFileList, latestFileList, diffFileList);
		}

		// 属性定義ファイルに添付ファイル情報追加
		@Override
		protected void modifyColumns(JSONObject columnInfo) throws Exception {
			JSONArray columns = columnInfo.getJSONArray("columns");
			addColumns(columns, diffFileList);

			int num = columnInfo.getInt("num_column");
			Integer updatenum = num + diffFileList.size()*2;
			columnInfo.put("num_column", updatenum);
		}

		// style.json の出力有無
		@Override
		protected boolean makeStyleInfo() {
			return false;
		}

		// 添付ファイルに伴う除外処理
		@Override
		protected boolean excludeAttrid(String attrid) {
			return attrid.contains("file ") ? true : false;
		}

		// GeoJSON ファイルに属性追加
		@Override
		protected void addOtherProperties(FeatureGeoJSONWriter writer, LayerInfo layerInfo, ResultSet result, JSONObject properties) {
			try {
				if (properties.has("uuid"))
					this.ttid = properties.optString("uuid");
			} catch (JSONException e) {
			}
			addProperties(layerInfo, properties, orgid, diffFileList);
		}

		// 地物の検索条件追加
		@Override
		protected void featureSelectCondition(LayerInfo layerInfo, StringBuilder whereBuf) {
			//μSIP4D-ZIPでは、対象の地物のみに限定する
			whereBuf.append(" AND _orgid = "+orgid);
		}

		// メタデータ作成時の追加処理
		@Override
		protected void modifyMetaData(JSONObject meta) throws Exception {
			meta.put("ttid",this.ttid);
			xicsGeospatialForm.setTtid(this.ttid);
			xicsGeospatialForm.setH3index(h3indexService.wktToCell(singleWkt));
			
		}
	}

	private void includeFeatureImages(LayerInfo layerInfo, Long orgid, ZipOutputStream zos, boolean addAttrUpdate, Vector<FileResult> oldFileList, Vector<FileResult> latestFileList, List<DiffFile> diffFileList) throws Exception {
		logger.info("sip4d upload: include images start.");

		for (DiffFile data: diffFileList) {

			if (!data.getAdd())
				continue;

			String url = data.getFileResult().getUrl();
			if(StringUtil.isNotEmpty(data.getFileResult().getUrl()) && data.getFileResult().getUrl().startsWith("http")==false) {
				url = Config.getEcommapURL().replaceAll("/$", "") + url;
			}

			try (InputStream is = new URL(url).openStream()) {
				// ZIPエントリを作成
				zos.putNextEntry(new ZipEntry(data.getDecodeUrl()));

				// 画像データをZIPに書き込む
				byte[] buffer = new byte[1024];
				int length;
				while ((length = is.read(buffer)) > 0) {
					zos.write(buffer, 0, length);
				}

				// 現在のエントリを閉じる
				zos.closeEntry();

			} catch (IOException e) {
				logger.info("sip4d upload: include images fail.", e);
			} finally {
				zos.closeEntry();
			}
		}
		logger.info("sip4d upload: include images end.");
	}

	// 属性定義ファイルに添付ファイル情報追加
	private void addColumns(JSONArray columns, List<DiffFile> diffFileList) {
		try {
			int i = 1;
			for (DiffFile data: diffFileList) {
				JSONObject filecolumn = new JSONObject();
				filecolumn.put("name", "file "+i);
				filecolumn.put("show", true);
				filecolumn.put("desctiption", "添付ファイル");
				filecolumn.put("jname", data.getFileResult().getTitle());
				filecolumn.put("type", "String");
				columns.put(filecolumn);

				JSONObject updtcolumn = new JSONObject();
				updtcolumn.put("name", "file "+ i + "_update");
				updtcolumn.put("show", false);
				updtcolumn.put("desctiption", "画像登録削除日付");
				updtcolumn.put("jname", "画像登録削除日付");
				updtcolumn.put("type", "String");
				columns.put(updtcolumn);

				i++;
			}
		} catch (JSONException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
	}

	//添付ファイル情報の追加
	private void addProperties(LayerInfo layerInfo, JSONObject properties, Long orgid, List<DiffFile> diffFileList) {
		List<String> fileColums = new ArrayList<String>();

		//添付ファイル物理名で出力
		int filecount = 1;
		for (DiffFile file : diffFileList) {
			try {
				// 削除の場合はマイナス記号をつける。
				String name = file.getAdd() ? file.getDecodeUrl() : file.getDecodeUrl()+"-";
				fileColums.add(lang.__("file ")+(filecount));
				properties.put(lang.__("file ")+filecount, name);
				fileColums.add(lang.__("file ")+filecount+"_update");
				properties.put(lang.__("file ")+filecount+"_update", file.getTimeUpload());
			} catch (JSONException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
			}
			filecount++;
		}
	}

	/**
	 * 災害情報を取得する
	 * @param Sip4duploadInfo
	 * @return
	 */
	protected TrackData trackData(Sip4duploadInfo sip4duploadInfo) {
		TrackData trackData = null;
        // 災害取得
		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, false);
		List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, true);
		if (trainingTrackDataList.size() > 0) {
			trackData = trainingTrackDataList.get(0);
		}
		else if (trackDataList.size() > 0) {
			trackData = trackDataList.get(0);
		}

		return trackData;
	}

	// ファイル名のカウントを更新する
	protected void countUpdate(Sip4duploadInfo sip4duploadInfo, String filenamedate) throws NotSupportedException, SystemException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException {
		sip4duploadInfo = sip4duploadInfoService.findByIdAndUpdateCount(sip4duploadInfo.getLocalgovinfoid(), sip4duploadInfo.id, filenamedate, 1);
	}

	// 追加・削除ファイルの取得
	private void retDiffFeatureFiles(Vector<FileResult> oldFileList, Vector<FileResult> latestFileList, List<DiffFile> diffFileList, Date modified) throws ParseException, JSONException, UnsupportedEncodingException {

		String timeUploadUTC = datetimeFormatUTC.format(modified);

		// 削除されたファイル名を取得
		/* みちのくアラートでは対象外
		for (FileResult oldElement: oldFileList) {
			String oldFileName = getFileName(oldElement.getUrl());

		    // jpg, jpeg, png のみ対象とする
			if(!oldFileName.toLowerCase().matches(".*\\.(jpg|jpeg|png)$"))
				continue;

			boolean exist = false;
			for (FileResult latestElement: latestFileList) {
				String latestFileName = getFileName(latestElement.getUrl());
				if (oldFileName.equals(latestFileName)) {
					exist = true;
					break;
				}
			}
			if (!exist) {
				DiffFile data = new DiffFile();
				data.setDecodeUrl(oldFileName);
				data.setFileResult(oldElement);
				data.setTimeUpload(timeUploadUTC);
				data.setAdd(false);
				diffFileList.add(data);
			}
		}
		*/

		// 追加されたファイル名を取得
		for (FileResult latestElement: latestFileList) {
			String latestFileName = getFileName(latestElement.getUrl());

		    // jpg, jpeg, png のみ対象とする
			if(!latestFileName.toLowerCase().matches(".*\\.(jpg|jpeg|png)$"))
				continue;

			boolean exist = false;
			for (FileResult oldElement: oldFileList) {
				String oldFileName = getFileName(oldElement.getUrl());
				if (latestFileName.equals(oldFileName)) {
					exist = true;
					break;
				}
			}
			if (!exist) {
				DiffFile data = new DiffFile();
				data.setDecodeUrl(latestFileName);
				data.setFileResult(latestElement);
				data.setTimeUpload(timeUploadUTC);
				data.setAdd(true);
				diffFileList.add(data);
			}
		}
	}

	// ファイル名を取得するメソッド
	private String getFileName(String path) throws UnsupportedEncodingException {
		int lastIndex = path.lastIndexOf('/');
		if (lastIndex != -1) {
			// '/' が見つかったら、その後ろをURLデコードをして返す
			return URLDecoder.decode(path.substring(lastIndex + 1), StandardCharsets.UTF_8.toString());
		} else {
			// '/' がない場合は、そのまま文字列全体がファイル名
			return URLDecoder.decode(path, StandardCharsets.UTF_8.toString());
		}
	}

	@lombok.Getter @lombok.Setter
	private class DiffFile {
		// 添付ファイル情報
		FileResult fileResult;
		// 添付ファイルのURLデコード(元のファイル名)
		String decodeUrl;
		// propertiesに使用する更新日時
		String timeUpload;
		// 追加(true) 削除(false)
		Boolean add;
	}
}
