package jp.ecom_plat.saigaitask.service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.KafkalayerInfo;
import jp.ecom_plat.saigaitask.entity.db.KafkatopicInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.names.GeojsonimportInfoNames;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.TimerTask;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.KafkalayerInfoService;
import jp.ecom_plat.saigaitask.service.db.KafkatopicInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.util.Config;

/**
 * Kafka から SIP4D-ZIP メッセージを取得するサービス
 */
@org.springframework.stereotype.Service
public class KafkaSip4dImportService  implements ApplicationRunner{
	private static final boolean KAFKA_ENABLED = Boolean.parseBoolean(Config.getString("KAFKA_ENABLED", "false"));
	private static final String KAFKA_SECURITY_PROTOCOL = Config.getString("KAFKA_SECURITY_PROTOCOL", "SASL_PLAINTEXT");
	private static final String KAFKA_CONSUMER_SERVERS = Config.getString("KAFKA_CONSUMER_SERVERS");
	private static final String KAFKA_PRODUCER_SERVERS = Config.getString("KAFKA_PRODUCER_SERVERS");
	private static final String KAFKA_CONSUMER_GROUP = Config.getString("KAFKA_CONSUMER_GROUP", "sip4dgroup");
	private static final String KAFKA_CONSUMER_USERNAME = Config.getString("KAFKA_CONSUMER_USERNAME");
	private static final String KAFKA_CONSUMER_PASSWORD = Config.getString("KAFKA_CONSUMER_PASSWORD");
	private static final String KAFKA_PRODUCER_USERNAME = Config.getString("KAFKA_PRODUCER_USERNAME");
	private static final String KAFKA_PRODUCER_PASSWORD = Config.getString("KAFKA_PRODUCER_PASSWORD");
	private static final String KAFKA_SASL_MECHANISM = Config.getString("KAFKA_SASL_MECHANISM", "PLAIN");
	private static final int MAX_WAIT_SECONDS = 3;

	private Logger logger = LogManager.getLogger(KafkaSip4dImportService.class);
	private MapDB mapDB = MapDB.getMapDB();
	private ExecutorService executorService = null;
	boolean running = false;

	@Resource
	protected GeojsonImportService geojsonImportService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected KafkatopicInfoService kafkatopicInfoService;
	@Resource
	protected KafkalayerInfoService kafkalayerInfoService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;

	@Override
	public void run(ApplicationArguments args) {
		if (!KAFKA_ENABLED || StringUtils.isEmpty(KAFKA_CONSUMER_SERVERS))
			return;

		logger.info("KafkaSip4dImportService: background task started.");
		executorService = Executors.newSingleThreadExecutor();
		executorService.submit(() -> {

			// KafkaConsumer の初期化
			Properties props = new Properties();
			props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_CONSUMER_SERVERS);
			props.put(ConsumerConfig.GROUP_ID_CONFIG, KAFKA_CONSUMER_GROUP);
			props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
			props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
			props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
			props.put(SaslConfigs.SASL_MECHANISM, KAFKA_SASL_MECHANISM);
			props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, KAFKA_SECURITY_PROTOCOL);

			// SASL 認証（PLAIN, SCRAM）
			if (KAFKA_CONSUMER_USERNAME != null && KAFKA_CONSUMER_PASSWORD != null) {
				String jaasConfig;
				if (KAFKA_SASL_MECHANISM.equalsIgnoreCase("SCRAM-SHA-256") || KAFKA_SASL_MECHANISM.equalsIgnoreCase("SCRAM-SHA-512"))
					jaasConfig = "org.apache.kafka.common.security.scram.ScramLoginModule required username=\"%s\" password=\"%s\";";
				else
					jaasConfig = "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";";
				props.put(SaslConfigs.SASL_JAAS_CONFIG, String.format(jaasConfig, KAFKA_CONSUMER_USERNAME, KAFKA_CONSUMER_PASSWORD));
			}

			// SSL 設定
			if ("SSL".equalsIgnoreCase(KAFKA_SECURITY_PROTOCOL) || "SASL_SSL".equalsIgnoreCase(KAFKA_SECURITY_PROTOCOL)) {
				props.put("ssl.endpoint.identification.algorithm", "https");
				props.put("ssl.truststore.location", Config.getString("KAFKA_SSL_TRUSTSTORE_LOCATION"));
				props.put("ssl.truststore.password", Config.getString("KAFKA_SSL_TRUSTSTORE_PASSWORD"));
				props.put("ssl.truststore.type", Config.getString("KAFKA_SSL_TRUSTSTORE_TYPE", "JKS"));
			}

			running = true;
			while (running && !Thread.currentThread().isInterrupted()) {
				try (KafkaConsumer<String,String> consumer = new KafkaConsumer<>(props)) {
					Set<String> lastConsumerTopics = new HashSet<>();
					while (running && !Thread.currentThread().isInterrupted()) {
		
						// Kafka topic情報テーブル検索
						List<KafkatopicInfo> kafkatopicInfos = kafkatopicInfoService.findByValid();
	
						// topic の登録がない場合は、30秒待機して再度検索する
						if (kafkatopicInfos.isEmpty()) {
							for (int i = 0; running && i < 30; i += MAX_WAIT_SECONDS)
								Thread.sleep(MAX_WAIT_SECONDS * 1000);
							continue;
						}
	
						// 全 topic の Set
						Set<String> consumerTopics = kafkatopicInfos.stream().map(info -> info.consumertopic).collect(Collectors.toSet());
	
						// topic の登録が変更されている場合は、KafkaConsumer の topic を更新する
						if (!consumerTopics.equals(lastConsumerTopics)) {
							lastConsumerTopics = consumerTopics;
							consumer.unsubscribe();
							consumer.subscribe(consumerTopics);
						}
	
						// localgovinfoid から topic の Set を求める Map を作成する
						Map<Long, Set<String>> localgovinfoidToTopics = kafkatopicInfos.stream()
							.collect(Collectors.groupingBy(
								info -> info.localgovinfoid,
								Collectors.mapping(info -> info.consumertopic, Collectors.toSet())
							));
	
						// Kafka からメッセージを取得する
						ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(MAX_WAIT_SECONDS));
						for (ConsumerRecord<String, String> record : records) {
							logger.info("\"KafkaSip4dImportService: received message: key={}, value length={}, partition={}, offset={}",
								record.key(),
								record.value().length(),
								record.partition(),
								record.offset()
							);
							JSONObject json = new JSONObject(record.value());

							// type が "sip4d-zip" でない場合は処理しない
							String type = json.optString("type");
							System.out.println("Kafka message received: type=" + type);
							if (!"sip4d-zip".equals(type))
								continue;

							// Kafkaレイヤ情報テーブル検索
							List<KafkalayerInfo> kafkalayerInfos = kafkalayerInfoService.findByValid();
							if (kafkalayerInfos.isEmpty())
								continue;
	
							// javascript で JSON を処理するための GraalVM の準備
							try (Context context = Context.create("js")) {
								context.getBindings("js").putMember("topic", record.topic());
								context.getBindings("js").putMember("key", record.key());
								context.getBindings("js").putMember("json", record.value());
								context.eval("js", "var json = JSON.parse(json);");
		
								for (KafkalayerInfo kafkalayerInfo : kafkalayerInfos) {
									try {
		
										// 自治体ID と topic が一致するか確認する
										Set<String> topics = localgovinfoidToTopics.get(kafkalayerInfo.localgovinfoid);
										if (topics == null || !topics.contains(record.topic()))
											continue;
		
										// 配信対象の場合のみ処理する
										String filterExpr = kafkalayerInfo.filterexpr;;
										if (!StringUtils.isEmpty(filterExpr)) {
											Value result = context.eval("js", filterExpr);
											if (result.isNull() ||
													result.isBoolean() && !result.asBoolean() ||
													result.isString() && StringUtils.isEmpty(result.asString()) ||
													result.isNumber() && result.asInt() == 0)
												continue;
										}
		
										// SIP4D-ZIP の登録処理
										processRecord(kafkalayerInfo, json);
		
									} catch (Exception e) {
										logger.error("KafkaSip4dImportService error", e);
									}
								}
							}
						}
					}
	
				} catch (Exception e) {
					logger.error("KafkaSip4dImportService error", e);
					try {
						for (int i = 0; running && i < 60; i += MAX_WAIT_SECONDS)
							Thread.sleep(MAX_WAIT_SECONDS * 1000);
					} catch (InterruptedException e1) {
					}
				}
			}
		});
	}

	private void processRecord(KafkalayerInfo kafkalayerInfo, JSONObject json) throws Exception {

		// javascript で JSON を処理するための GraalVM の準備
		try (Context context = Context.create("js")) {
			context.getBindings("js").putMember("json", json.toString());
			context.eval("js", "var json = JSON.parse(json);");
	
			// ttid
			Value result = context.eval("js", kafkalayerInfo.ttid);
			String ttid = result.asString();
			String resourceId = "kafka:" + ttid;
			System.out.println("Kafka sip4d-zip: ttid=" + ttid);
	
			// SIP4D-ZIP をダウンロードする URL
			result = context.eval("js", kafkalayerInfo.downloadurl);
			String downloadUrl = result.asString();
	
			// geojonimort_info を検索する
			BeanMap conditions = new BeanMap();
			conditions.put(GeojsonimportInfoNames.resourceid().toString(), resourceId);
			conditions.put(GeojsonimportInfoNames.valid().toString(), true);
			List<GeojsonimportInfo> geojsonimportInfoList = geojsonimportInfoService.findByCondition(conditions);
			GeojsonimportInfo geojsonimportInfo = null;
	
			// FTP の場合はユーザ名とパスワードを取得する
			String[] userPass = null;
			if (downloadUrl.startsWith("ftp://")) {
				userPass = geojsonImportService.getFtpUserPassword(kafkalayerInfo.localgovinfoid, downloadUrl, "GEOJSON_IMPORT_FTPUSERPASSWORD");
			}
	
			// 存在する場合は更新
			if (!geojsonimportInfoList.isEmpty()) {
				geojsonimportInfo = geojsonimportInfoList.get(0);
				geojsonimportInfo.url = downloadUrl;
				geojsonimportInfo.importmode = kafkalayerInfo.importmode;
				geojsonimportInfo.lastmodified = null;
				if (userPass != null) {
					geojsonimportInfo.ftpuser = userPass[0];
					geojsonimportInfo.ftppassword = userPass[1];
				}
				geojsonimportInfoService.update(geojsonimportInfo);
			}
	
			// 存在しない場合は新規作成
			else {
				geojsonimportInfo = new GeojsonimportInfo();
				geojsonimportInfo.localgovinfoid = kafkalayerInfo.localgovinfoid;
				geojsonimportInfo.resourcename = "";
				geojsonimportInfo.resourceid = resourceId;
				geojsonimportInfo.url = downloadUrl;
				geojsonimportInfo.flag = 1;
				geojsonimportInfo.format = GeojsonImportService.FORMAT_SIP4DZIP;;
				geojsonimportInfo.importmode = kafkalayerInfo.importmode;
				if (userPass != null) {
					geojsonimportInfo.ftpuser = userPass[0];
					geojsonimportInfo.ftppassword = userPass[1];
				}
				geojsonimportInfo.valid = true;
				geojsonimportInfoService.insert(geojsonimportInfo);
			}
	
			LoginDataDto loginDataDto = new LoginDataDto();
			loginDataDto.setLocalgovinfoid(kafkalayerInfo.localgovinfoid);
	
			// SIP4D-ZIP の処理を実行する
			TimerTask timerTask = geojsonImportService.new TimerTask(geojsonimportInfo, null, false);
			timerTask.setLayerPublish();
			timerTask.run();
			/*
			JSONObject result;
			result = timerTask.sendHttpRequest(loginDataDto, geojsonimportInfo.url, geojsonimportInfo, null, 0l);
			if (result.has("error")) {
				throw new GeojsonImportException(result);
			}
			*/
	
			// Kafka にメタデータを返信する
			LocalgovInfo localgovInfo = localgovInfoService.findById(kafkalayerInfo.localgovinfoid);
			String metadata = makeResponseJson(geojsonimportInfo.id, localgovInfo, kafkalayerInfo, json, timerTask.getLayerName(),
					timerTask.getMetaJson());
			if (metadata != null) {
				sendMetaData(null, metadata, KAFKA_PRODUCER_SERVERS, kafkalayerInfo.producertopic);
			}
		}
	}

	/**
     * Tomcat が終了時にバックグラウンド処理を停止する
     */
    @EventListener(ContextClosedEvent.class)
    public void stopBackgroundTask() {
    	running = false;
	   	if (executorService == null)
			return;
	    executorService.shutdownNow();
        try {
            // スレッドが終了するまで最大5秒待つ
            if (!executorService.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
            	logger.info("KafkaSip4dImportService: background task did not terminate within the timeout.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("KafkaSip4dImportService: background task stopped.");
    }

	/**
	 * Kafka に返信するメタデータを作成する
	 * @param geojsonimportInfo
	 * @param localgovInfo
	 * @param json
	 * @param string 
	 * @return
	 * @throws UnsupportedEncodingException
	 * @throws JSONException 
	 */
	private String makeResponseJson(Long geojsonimportinfoid, LocalgovInfo localgovInfo, KafkalayerInfo kafkalayerInfo, JSONObject json, String layerName,
			JSONObject metaJson) throws UnsupportedEncodingException, Exception {
		GeojsonimportInfo geojsonimportInfo = geojsonimportInfoService.findById(geojsonimportinfoid);
		if (StringUtils.isEmpty(kafkalayerInfo.responsemetadata))
			return null;

		// ecomimap の WMS URL を作成
		String ecomimapUrl = Config.getEcommapURL(null, localgovInfo);
		if (!ecomimapUrl.endsWith("/"))
			ecomimapUrl += "/";
		StringBuilder wms = null;
		for (String geomType : GeojsonImportService.GEOMETRY_TYPES) {
			String layerId = geojsonimportInfo.getLayerId(geomType);
			// WMS URL
			if(StringUtils.isNotEmpty(layerId)) {
				LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
				if (wms == null) {
					wms = new StringBuilder(ecomimapUrl);
					wms.append("map/wms?SERVICE=wms&REQUEST=getCapabilities&mid=").append(layerInfo.ownerMapId).append("&layers=");
				}
				else
					wms.append(URLEncoder.encode(",", "UTF-8"));
				wms.append(layerId);
			}
		}
		if (wms == null)
			return null;

		// 情報日付を UTC に変換
		String metaJsonStr = null;
		String informationDateUTC = null;
		if (metaJson != null) {
			metaJsonStr =metaJson.toString();
			if (metaJson.has("information_date")) {
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
				Date date = format.parse(metaJson.getString("information_date"));
				format.setTimeZone(TimeZone.getTimeZone("UTC"));
				informationDateUTC = format.format(date);
			}
		}
		
		// javascript で JSON を処理するための GraalVM の準備
		try (Context context = Context.newBuilder("js")
		        .allowExperimentalOptions(true)
		        .option("js.crypto", "true")
		        .build()) {
			context.getBindings("js").putMember("json", json.toString());
			context.getBindings("js").putMember("metaJsonStr", metaJsonStr);
			context.getBindings("js").putMember("wmsUrl", wms.toString());
			context.getBindings("js").putMember("layerName",layerName);
			context.getBindings("js").putMember("informationDateUTC", informationDateUTC);
			context.getBindings("js").putMember("testflgmode", localgovInfo.testflgmode);
			context.eval("js", "var metaJson = JSON.parse(metaJsonStr);");
			context.eval("js", "var json = JSON.parse(json);");
		
			// 「返信メタデータ」を取得
			Value result = context.eval("js", "(" + kafkalayerInfo.responsemetadata + ")");
	
	        // jvascript より JSON.stringify 関数を取得
	        Value stringify = context.eval("js", "JSON.stringify");
	
	        // JSON.stringify 関数で JSON 文字列に変換し、返却する
			return stringify.execute(result).asString();
		}
	}

	/**
	 * Kafka にメタデータを返信する
	 *
	 */
	private void sendMetaData(String key, String metaDataJson, String servers, String topic) {
		if (StringUtils.isEmpty(servers))
			return;

		// KafkaProducer の初期化
		Properties props = new Properties();
		props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
		props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
		props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
		props.put(SaslConfigs.SASL_MECHANISM, KAFKA_SASL_MECHANISM);
		props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, KAFKA_SECURITY_PROTOCOL);

		// SASL 認証（PLAIN, SCRAM）
		if (KAFKA_PRODUCER_USERNAME != null && KAFKA_PRODUCER_PASSWORD != null) {
			String jaasConfig;
			if (KAFKA_SASL_MECHANISM.equalsIgnoreCase("SCRAM-SHA-256") || KAFKA_SASL_MECHANISM.equalsIgnoreCase("SCRAM-SHA-512"))
				jaasConfig = "org.apache.kafka.common.security.scram.ScramLoginModule required username=\"%s\" password=\"%s\";";
			else
				jaasConfig = "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";";
			props.put(SaslConfigs.SASL_JAAS_CONFIG, String.format(jaasConfig, KAFKA_CONSUMER_USERNAME, KAFKA_CONSUMER_PASSWORD));
		}

		// SSL 設定
		if ("SSL".equalsIgnoreCase(KAFKA_SECURITY_PROTOCOL) || "SASL_SSL".equalsIgnoreCase(KAFKA_SECURITY_PROTOCOL)) {
			props.put("ssl.endpoint.identification.algorithm", "https");
			props.put("ssl.truststore.location", Config.getString("KAFKA_SSL_TRUSTSTORE_LOCATION"));
			props.put("ssl.truststore.password", Config.getString("KAFKA_SSL_TRUSTSTORE_PASSWORD"));
			props.put("ssl.truststore.type", Config.getString("KAFKA_SSL_TRUSTSTORE_TYPE", "JKS"));
		}

		// メッセージ送信
		try (Producer<String, String> producer = new KafkaProducer<>(props)) {
			ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, metaDataJson);
			producer.send(record, (metadata, exception) -> {
					if (exception == null) {
						logger.info("Sent metadata: key={}, value length={}, partition={}, offset={}",
									record.key(),
									record.value().length(),
									metadata.partition(),
									metadata.offset()
									);
					} else {
						logger.error("", exception);
					}
				});
			producer.flush();
		}
	}

}


