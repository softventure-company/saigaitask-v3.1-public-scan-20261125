package jp.ecom_plat.saigaitask.action.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.seasar.framework.beans.util.BeanMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.SoboatomfeedInfo;
import jp.ecom_plat.saigaitask.service.SoboImportService;
import jp.ecom_plat.saigaitask.service.db.SoboatomfeedInfoService;
import jp.ecom_plat.saigaitask.util.SoboUtil.AtomEntry;
import jp.ecom_plat.saigaitask.util.SoboUtil.AtomFeed;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/sobo")
public class SoboAction extends AbstractAdminAction<LocalgovInfo> {
	public static final int MAX_RECORDS = 15;

	@Resource
	SoboatomfeedInfoService soboatomfeedInfoService;
	@Resource
	SoboImportService soboImportService;

	/**
	 * 初期表示
	 * @param model
	 * @return
	 * @throws ServiceException
	 */
	@RequestMapping(value="/index")
	public String index(Map<String, Object> model) throws ServiceException {
		model.put("initial", true);
		return "admin/grid/sobosearch_form";
	}

	/**
	 * 一覧画面を表示する
	 * @param model
	 * @return
	 * @throws ServiceException
	 */
	@RequestMapping(value="/search")
	public String search(Map<String, Object> model,
			@RequestParam(required = false) Integer startPosition,
			@RequestParam(required = false) Integer atomStart,
			@RequestParam(required = false) Integer entryStart,
			@RequestParam(required = false) String keyword
		) throws ServiceException {
		try {
			BeanMap conditions = new BeanMap();
			conditions.put(Names.soboatomfeedInfo().localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
			if (startPosition == null || startPosition < 0)
				startPosition = 0;
			if (atomStart == null || atomStart < 0)
				atomStart = 0;
			if (entryStart == null || entryStart < 0)
				entryStart = 0;

			// 「SOBO Atomフィード情報」を検索
			List<SoboatomfeedInfo> soboatomfeedInfoList = soboatomfeedInfoService.findByCondition(conditions, null, null, null, null);

			// 「キーワード」を解析
			List<String[]> keywords = null;
			if (StringUtils.isNotEmpty(keyword)) {
				keywords = new ArrayList<>();
				String[] keywordAry = keyword.split("[ 　]", -1);
				for (String word : keywordAry) {
					int semicolon = word.indexOf(":");
					if (semicolon >= 0) {
						String key = word.substring(0, semicolon);
						String val = word.substring(semicolon + 1);
						if (!key.isEmpty() && !val.isEmpty())
							keywords.add(new String[] { key, val });
					}
					else {
						if (!word.isEmpty())
							keywords.add(new String[] { "", word });
					}
				}
			}

			List<AtomEntry> allEntry = new ArrayList<>();
			List<SoboatomfeedInfo> allAtomfeedInfo = new ArrayList<>();
			boolean lastPage = false;
			// 全 Atomフィードで実行
			L1: for (; atomStart < soboatomfeedInfoList.size(); atomStart++) {
				// Atomフィードを取得
				SoboatomfeedInfo soboatomFeedInfo = soboatomfeedInfoList.get(atomStart);
				AtomFeed atomFeed = soboImportService.downloadAtomFeed(soboatomFeedInfo.id);
				List<AtomEntry> entryList = atomFeed.entry;
				// 全 entry で実行
				for (; entryStart < entryList.size(); entryStart++) {
					AtomEntry entry = entryList.get(entryStart);
					if (allEntry.size() >= MAX_RECORDS)
						break L1;
					
					// 拡張子が ZIP 以外は除外
					boolean found = false;
					for (String url : new String[] { entry.sftpPath, entry.httpsUrl }) {
						if (StringUtils.isNotEmpty(url)) {
							String suffix = url.substring(url.lastIndexOf(".") + 1).toUpperCase();
							if ("ZIP".equals(suffix)) {
								found = true;}
								break;
						}
					}
					if (!found)
						continue;

					// キーワード検索
					if (keywordMatch(keywords, entry)) {
						allEntry.add(entry);
						allAtomfeedInfo.add(soboatomFeedInfo);
					}
				}
				entryStart = 0;
			}
			if (atomStart == soboatomfeedInfoList.size())
				lastPage = true;

			String paging = lang.__("Search result: {0} / {1}", (startPosition + 1) + " - " + (startPosition + allEntry.size()), "-");
			
			model.put("list", true);
			model.put("allEntry", allEntry);
			model.put("start", startPosition);
			model.put("atomStart", atomStart);
			model.put("entryStart", entryStart);
			model.put("maxRecords", MAX_RECORDS);
			model.put("paging", paging);
			model.put("lastPage", lastPage);
			model.put("allAtomfeedInfo", allAtomfeedInfo);
			model.put("keyword", keyword);

		} catch(Exception e) {
			logger.error("", e);
		}
		return "admin/grid/sobosearch_form";
	}

	/**
	 * キーワード検索
	 * @param keywords
	 * @param entry
	 * @return
	 */
	private boolean keywordMatch(List<String[]> keywords, AtomEntry entry) {
		if (keywords == null || keywords.isEmpty())
			return true;
		for (String[] word : keywords) {
			String key = word[0];
			String val = word[1];
			switch (key) {
			case "":
				if ((entry.title == null || entry.title.indexOf(val) < 0) &&
					(entry.categoryTerm == null || entry.categoryTerm.indexOf(val) < 0) &&
					(entry.authorName == null || entry.authorName.indexOf(val) < 0) &&
					(entry.operationType == null || entry.operationType.indexOf(val) < 0))
					return false;
				break;
			case "title":
				if (entry.title == null || entry.title.indexOf(val) < 0)
					return false;
				break;
			case "category_term":
				if (entry.categoryTerm == null || entry.categoryTerm.indexOf(val) < 0)
					return false;
				break;
			case "authorName":
				if (entry.authorName == null || entry.authorName.indexOf(val) < 0)
					return false;
				break;
			case "operationType":
				if (entry.operationType == null || entry.operationType.indexOf(val) < 0)
					return false;
				break;
			default:
				return false;
			}
		}
		return true;
	}

	/**
	 * 詳細画面を表示する
	 * @param model
	 * @return
	 * @throws ServiceException
	 */
	@RequestMapping(value="/detail")
	public String detail(Map<String, Object> model,
			@RequestParam Long soboatomfeedinfoid,
			@RequestParam String title,
			@RequestParam String resourceid,
			@RequestParam Boolean mapPage) throws ServiceException {
		try {
			AtomFeed atomFeed = soboImportService.downloadAtomFeed(soboatomfeedinfoid);

			model.put("detail", true);
   			model.put("atomFeed", atomFeed);
   			model.put("soboatomfeedinfoid", soboatomfeedinfoid);
   			model.put("resourceid", resourceid);
   			model.put("title", title);
   			model.put("mapPage", mapPage);

			for (AtomEntry entry : atomFeed.entry) {
				if (resourceid.equals(entry.resourceid)) {
		   			model.put("atomEntry", entry);
		   			break;
				}
			}
		} catch(Exception e){
			model.put("error", e.toString());
			logger.error("", e);
		}
		return "admin/grid/sobosearch_form";
	}

}
