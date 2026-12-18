package jp.ecom_plat.saigaitask.action;

import jakarta.annotation.Resource;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jp.ecom_plat.saigaitask.entity.db.AimapquestionData;
import jp.ecom_plat.saigaitask.action.page.MapAction;
import jp.ecom_plat.saigaitask.service.AskGeminiService;
import jp.ecom_plat.saigaitask.service.CopilotMapService;
import jp.ecom_plat.saigaitask.service.db.AimapquestionDataService;
import jp.ecom_plat.saigaitask.util.TimeUtil;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@EnableAsync
public class CopilotAction extends AbstractAction {

	@Resource
	protected AskGeminiService askGeminiService;
	@Resource
	protected AimapquestionDataService aimapquestionDataService;
	@Resource
	protected MapAction mapAction;
	@Resource
	protected CopilotMapService copilotMapService;

	/**
	 * コパイロットダイアログを表示する。
	 * 
	 * @return フォワード先
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value = { "/copilot", "/copilot/index" })
	public String index(Map<String, Object> model) throws ParseException {
		setupModel(model);
		return "/copilot/index";
	}

	// 通ってる
	// 後段処理のコントローラ
	@org.springframework.web.bind.annotation.RequestMapping(value = { "/copilot/askLater" })
	@ResponseBody
	public Map<String, Object> askLater(HttpServletRequest request) throws ParseException {
		String question = request.getParameter("question");
		String time = request.getParameter("time");
		Date[] timeParams = null;
		if (time != null && !time.isEmpty()) {
			Date parsedTime = TimeUtil.parseISO8601(time);
			if (parsedTime == null) throw new IllegalArgumentException("Invalid time parameter: " + time);
			timeParams = new Date[] { parsedTime };
		} else if (loginDataDto.getTime() != null) {
			// 過去災害でログイン中は終了時刻を表示時刻とする
			timeParams = new Date[] { loginDataDto.getTime() };
		}
		// 相談履歴登録
		AimapquestionData data = new AimapquestionData();

		data.questiontext = question;
		data.localgovinfoid = loginDataDto.getLocalgovinfoid();
		data.trackdataid = loginDataDto.getTrackdataid();
		data.questiontime = new Timestamp(System.currentTimeMillis());
		data.status = "RECEIVED";
		aimapquestionDataService.insert(data);
		ServletContext context = request.getServletContext();
		askGeminiService.geminiMapOpen(question, data, context, timeParams);
		Map<String, Object> model = new HashMap<>();
		model.put("questionId", data.id);
		return model;
	}

	@RequestMapping("/copilot/progress")
	@ResponseBody
	public Map<String, Object> progress(@RequestParam Long questionId) {
		AimapquestionData data = aimapquestionDataService.findById(questionId);
		Map<String, Object> result = new HashMap<>();
		result.put("questionId", questionId);
		result.put("questionText", data.questiontext);
		result.put("status", data.status);
		result.put("progress", data.progress);
		return result;
	}

	@ResponseBody
	@RequestMapping("/copilot/questionText")
	public String questionText(@RequestParam Long questionId) {
		AimapquestionData data = aimapquestionDataService.findById(questionId);
		return data.questiontext;
	}

	@RequestMapping("/copilot/progressPage")
	public String progressPage(
			@RequestParam Long questionId,
			Map<String, Object> model) {
		model.put("questionId", questionId);
		return "/copilot/progressPage";
	}

	@RequestMapping("/copilot/map")
	public String map(@RequestParam Long questionId, Map<String, Object> model) {
		initAction();
		model.put("questionId", questionId);
		model.put("copilotStandalone", true);
		model.put("googleMapsApiUrl", copilotMapService.getGoogleMapsApiUrl());
		setupModel(model);
		return "/page/map/content";
	}
}
