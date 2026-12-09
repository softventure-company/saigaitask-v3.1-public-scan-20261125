package jp.ecom_plat.saigaitask.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.Namespace;
import org.jdom2.input.SAXBuilder;
import org.springframework.web.bind.annotation.RequestMapping;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/sobo")
public class SoboUtil {
 	private static Namespace nsAtom = Namespace.getNamespace("http://www.w3.org/2005/Atom");
 	private static Namespace nsSoboFeed = Namespace.getNamespace("http://sobo.go.jp/sobo-feeds/ns/atom/1.0");

	/**
	 * Atomフィードをパーズする
	 * @param is
	 * @return
	 * @throws JDOMException
	 * @throws IOException
	 */
	public static AtomFeed parseAtom(InputStream is, Long atomId) throws JDOMException, IOException {
		SAXBuilder saxBuilder = SecureXml.newSAXBuilder();
	 	Document doc = saxBuilder.build(is);
	 	Element feed = doc.getRootElement();
		AtomFeed atomFeed = new AtomFeed();
		atomFeed.title = feed.getChildText("title", nsAtom);
		atomFeed.updated = feed.getChildText("updated", nsAtom);
	 	List<Element> entries = feed.getChildren("entry", nsAtom);
	 	atomFeed.entry = new ArrayList<>();
	 	for (Element entry : entries) {
	 		AtomEntry atomEntry = new AtomEntry();
	 		atomEntry.title =  entry.getChildText("title", nsAtom);
	 		atomEntry.categoryTerm = entry.getChild("category", nsAtom).getAttributeValue("term");
	 		atomEntry.categoryLabel = entry.getChild("category", nsAtom).getAttributeValue("label");
	 		atomEntry.sharedAt =  entry.getChildText("sharedAt", nsSoboFeed);
	 		atomEntry.sftpPath = entry.getChildText("sftpPath", nsSoboFeed);
	 		atomEntry.httpsUrl = entry.getChildText("httpsUrl", nsSoboFeed);
	 		Element author = entry.getChild("author", nsAtom);
	 		atomEntry.authorName = author.getChildText("name", nsAtom);
	 		atomEntry.soboId = entry.getChildText("soboID", nsSoboFeed);
	 		atomEntry.dataId = entry.getChildText("dataID", nsSoboFeed);
	 		atomEntry.operationType = entry.getChildText("operationType", nsSoboFeed);
	 		atomEntry.resourceid = getResourceid(entry, atomId);
	 		atomFeed.entry.add(atomEntry);
	 	}
		return atomFeed;
	}

	/**
	 * feed のクラス
	 */
	@lombok.Getter @lombok.Setter
	public static class AtomFeed {
		public String title;
		public String updated;
		public List<AtomEntry> entry;
	}

	/**
	 * entry のクラス
	 */
	@lombok.Getter @lombok.Setter
	public static class AtomEntry {
		public String title;
		public String categoryTerm;
		public String categoryLabel;
		public String sharedAt;
		public String sftpPath;	
		public String httpsUrl;
		public String authorName;
		public String soboId;
		public String dataId;
		public String operationType;
		public String resourceid;
		
		public String getName() {
			return title.replaceAll(" .*", "");
		}
		public String getDatetime() {
			return sharedAt.replaceAll("^(....).(..).(..).(.....).*$", "$1/$2/$3 $4");
		}
	}

	/**
	 * リソースID（レイヤを特定する指標）を求める
	 * @param elements
	 * @return
	 */
	private static String getResourceid(Element entry, Long atomId) {
		List<Element> elements = entry.getChildren("link", nsAtom);

		// <atom:link> で /meta/ を含むものを探す
		String hrefSelected = null;
		for (Element element : elements) {
			String href = element.getAttributeValue("href");
			if (href != null) {
				if (hrefSelected == null)
					hrefSelected = href;
				if (href.indexOf("/meta/") >= 0) {
					hrefSelected = href;
					break;
				}
			}
		}
		if (hrefSelected == null)
			return null;

		String resourceid = atomId + ":";
		// "/files/" の次の文字列
		if (hrefSelected.indexOf("/files/") >= 0)
			resourceid += hrefSelected.replaceAll("^.*/files/([^/]*)/.*$", "$1");
		// "/d/" の次の文字列を追加（もしあれば）
		if (hrefSelected.indexOf("/d/") >= 0)
			resourceid += "/" + hrefSelected.replaceAll("^.*/d/([^/]*)/.*$", "$1");
		return resourceid;
	}

	/**
	 * リソースID より soboatomfeed_info の id を求める
	 * @param resourceId
	 * @return
	 */
	public static Long getAtomfeedInfoId(String resourceId) {
		return Long.valueOf(resourceId.substring(0, resourceId.indexOf(":")));
	}
}
