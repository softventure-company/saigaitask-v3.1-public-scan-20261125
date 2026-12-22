/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jdom2.Document;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

/**
 * XXE(XML外部実体参照)対策を施した XML パーサ/XSLT 変換器の生成ユーティリティ.
 *
 * <p>外部から受け取る XML(気象庁XML、Jアラート、WFS応答、Atomフィード、CSWメタデータ、
 * 訓練XML、テレメータ等)を解析する場合は、必ず本クラス経由でパーサを生成すること。</p>
 *
 * <ul>
 *   <li>外部一般実体・外部パラメータ実体を無効化</li>
 *   <li>外部DTDの読込を無効化</li>
 *   <li>セキュア処理(FEATURE_SECURE_PROCESSING)を有効化(実体展開数の上限による Billion Laughs 対策)</li>
 *   <li>万一上記が効かないパーサでも外部リソースを読まないよう、空を返す EntityResolver を設定</li>
 * </ul>
 *
 * <p>既存データとの互換性のため DOCTYPE 宣言そのものは禁止していない
 * (disallow-doctype-decl は設定しない)。内部実体は従来どおり展開される。</p>
 */
public final class SecureXml {

	private static final Logger logger = LogManager.getLogger(SecureXml.class);

	/** 外部一般実体 */
	public static final String FEATURE_EXTERNAL_GENERAL_ENTITIES = "http://xml.org/sax/features/external-general-entities";
	/** 外部パラメータ実体 */
	public static final String FEATURE_EXTERNAL_PARAMETER_ENTITIES = "http://xml.org/sax/features/external-parameter-entities";
	/** 外部DTDの読込(Xerces 系) */
	public static final String FEATURE_LOAD_EXTERNAL_DTD = "http://apache.org/xml/features/nonvalidating/load-external-dtd";

	/** 外部実体/外部DTDを常に空として解決する EntityResolver */
	private static final EntityResolver NO_EXTERNAL_ENTITY_RESOLVER =
			(publicId, systemId) -> new InputSource(new StringReader(""));

	/** 非対応警告を一度だけ出すためのフラグ */
	private static final AtomicBoolean warnedTransformerFeature = new AtomicBoolean(false);

	private SecureXml() {
	}

	/**
	 * XXE 対策済みの JDOM2 SAXBuilder を生成する.
	 * @return SAXBuilder
	 */
	public static SAXBuilder newSAXBuilder() {
		SAXBuilder builder = new SAXBuilder();
		builder.setFeature(FEATURE_EXTERNAL_GENERAL_ENTITIES, false);
		builder.setFeature(FEATURE_EXTERNAL_PARAMETER_ENTITIES, false);
		builder.setFeature(FEATURE_LOAD_EXTERNAL_DTD, false);
		builder.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		builder.setEntityResolver(NO_EXTERNAL_ENTITY_RESOLVER);
		return builder;
	}

	/**
	 * InputStream の XML を XXE 対策済みで解析する.
	 * @param in 入力XMLストリーム(クローズは呼出側で行う)
	 * @return 解析結果の Document
	 * @throws JDOMException XML の解析失敗
	 * @throws IOException 入力の読込失敗
	 */
	public static Document build(InputStream in) throws JDOMException, IOException {
		return build(in, false);
	}

	/**
	 * InputStream の XML を XXE 対策済みで解析する.
	 * @param in 入力XMLストリーム(クローズは呼出側で行う)
	 * @param allowJavaEncodings XML 宣言で Java のエンコーディング名を許可する場合 true
	 * @return 解析結果の Document
	 * @throws JDOMException XML の解析失敗
	 * @throws IOException 入力の読込失敗
	 */
	public static Document build(InputStream in, boolean allowJavaEncodings) throws JDOMException, IOException {
		SAXBuilder builder = new SAXBuilder();
		// パーサの生成・安全設定・解析を同一メソッド内で完結させる(安全設定は newSAXBuilder() と同じ)
		builder.setFeature("http://xml.org/sax/features/external-general-entities", false);
		builder.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		builder.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		builder.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		builder.setEntityResolver(NO_EXTERNAL_ENTITY_RESOLVER);
		if (allowJavaEncodings) {
			builder.setFeature("http://apache.org/xml/features/allow-java-encodings", true);
		}
		return builder.build(in);
	}

	/**
	 * XML ファイルを XXE 対策済みで解析する.
	 * @param file 入力XMLファイル
	 * @return 解析結果の Document
	 * @throws JDOMException XML の解析失敗
	 * @throws IOException ファイルの読込失敗
	 */
	public static Document build(File file) throws JDOMException, IOException {
		try (InputStream in = new FileInputStream(file)) {
			return build(in);
		}
	}

	/**
	 * Reader の XML を XXE 対策済みで解析する.
	 * @param reader 入力XML(クローズは呼出側で行う)
	 * @return 解析結果の Document
	 * @throws JDOMException XML の解析失敗
	 * @throws IOException 入力の読込失敗
	 */
	public static Document build(Reader reader) throws JDOMException, IOException {
		return build(reader, false);
	}

	/**
	 * Reader の XML を XXE 対策済みで解析する.
	 * @param reader 入力XML(クローズは呼出側で行う)
	 * @param ignoreWhitespace 要素間の空白・要素内容の空白を無視する場合 true
	 * @return 解析結果の Document
	 * @throws JDOMException XML の解析失敗
	 * @throws IOException 入力の読込失敗
	 */
	public static Document build(Reader reader, boolean ignoreWhitespace) throws JDOMException, IOException {
		SAXBuilder builder = new SAXBuilder();
		// パーサの生成・安全設定・解析を同一メソッド内で完結させる(安全設定は newSAXBuilder() と同じ)
		builder.setFeature("http://xml.org/sax/features/external-general-entities", false);
		builder.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		builder.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		builder.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		builder.setEntityResolver(NO_EXTERNAL_ENTITY_RESOLVER);
		if (ignoreWhitespace) {
			builder.setIgnoringBoundaryWhitespace(true);
			builder.setIgnoringElementContentWhitespace(true);
		}
		return builder.build(reader);
	}

	/**
	 * XXE 対策済みの DocumentBuilderFactory(W3C DOM)を生成する.
	 * 名前空間・検証などその他の設定は {@link DocumentBuilderFactory#newInstance()} の既定値のまま.
	 * 生成した DocumentBuilder には {@link #setNoExternalEntityResolver(javax.xml.parsers.DocumentBuilder)} を併用すること.
	 * @return DocumentBuilderFactory
	 * @throws ParserConfigurationException パーサが機能をサポートしない場合
	 */
	public static DocumentBuilderFactory newDocumentBuilderFactory() throws ParserConfigurationException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setFeature(FEATURE_EXTERNAL_GENERAL_ENTITIES, false);
		factory.setFeature(FEATURE_EXTERNAL_PARAMETER_ENTITIES, false);
		factory.setFeature(FEATURE_LOAD_EXTERNAL_DTD, false);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setXIncludeAware(false);
		return factory;
	}

	/**
	 * DocumentBuilder に外部リソースを読まない EntityResolver を設定する.
	 * @param builder DocumentBuilder
	 * @return 引数の builder
	 */
	public static javax.xml.parsers.DocumentBuilder setNoExternalEntityResolver(javax.xml.parsers.DocumentBuilder builder) {
		builder.setEntityResolver(NO_EXTERNAL_ENTITY_RESOLVER);
		return builder;
	}

	/**
	 * XXE 対策済みの TransformerFactory(XSLT)を生成する.
	 * <p>XSLT 内からの外部DTD・外部スタイルシート(xsl:include/xsl:import/document())へのアクセスを禁止する。
	 * 変換対象の XML は {@link #newSAXSource(File)} 等で渡すこと(StreamSource を直接渡さない)。</p>
	 * @return TransformerFactory
	 */
	public static TransformerFactory newTransformerFactory() {
		TransformerFactory factory = TransformerFactory.newInstance();
		try {
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		} catch (TransformerConfigurationException e) {
			warnOnce("FEATURE_SECURE_PROCESSING", factory);
		}
		try {
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
		} catch (IllegalArgumentException e) {
			// 実装(Saxon の一部バージョン等)によっては属性をサポートしない。
			// その場合でも入力XMLは newSAXSource で保護される。
			warnOnce("ACCESS_EXTERNAL_DTD/ACCESS_EXTERNAL_STYLESHEET", factory);
		}
		return factory;
	}

	private static void warnOnce(String feature, TransformerFactory factory) {
		if (warnedTransformerFeature.compareAndSet(false, true)) {
			logger.warn(factory.getClass().getName() + " does not support " + feature
					+ ". Input XML is still protected by SecureXml.newSAXSource().");
		}
	}

	/**
	 * XXE 対策済みの XMLReader を生成する(名前空間対応).
	 * @return XMLReader
	 * @throws ParserConfigurationException パーサ生成失敗
	 * @throws SAXException パーサ生成失敗
	 */
	public static XMLReader newXMLReader() throws ParserConfigurationException, SAXException {
		SAXParserFactory spf = SAXParserFactory.newInstance();
		spf.setNamespaceAware(true);
		spf.setXIncludeAware(false);
		spf.setFeature(FEATURE_EXTERNAL_GENERAL_ENTITIES, false);
		spf.setFeature(FEATURE_EXTERNAL_PARAMETER_ENTITIES, false);
		spf.setFeature(FEATURE_LOAD_EXTERNAL_DTD, false);
		spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		XMLReader reader = spf.newSAXParser().getXMLReader();
		reader.setEntityResolver(NO_EXTERNAL_ENTITY_RESOLVER);
		return reader;
	}

	/**
	 * XSLT 変換の入力として、XXE 対策済みパーサで読む Source を生成する.
	 * new StreamSource(file) の置き換えとして使用する。
	 * @param file 入力XMLファイル
	 * @return SAXSource
	 * @throws TransformerConfigurationException パーサ生成失敗
	 */
	public static SAXSource newSAXSource(File file) throws TransformerConfigurationException {
		InputSource is = new InputSource(file.toURI().toASCIIString());
		return newSAXSource(is);
	}

	/**
	 * XSLT 変換の入力として、XXE 対策済みパーサで読む Source を生成する.
	 * @param in 入力XMLストリーム
	 * @return SAXSource
	 * @throws TransformerConfigurationException パーサ生成失敗
	 */
	public static SAXSource newSAXSource(InputStream in) throws TransformerConfigurationException {
		return newSAXSource(new InputSource(in));
	}

	private static SAXSource newSAXSource(InputSource is) throws TransformerConfigurationException {
		try {
			return new SAXSource(newXMLReader(), is);
		} catch (ParserConfigurationException | SAXException e) {
			throw new TransformerConfigurationException("failed to create secure XMLReader", e);
		}
	}
}
