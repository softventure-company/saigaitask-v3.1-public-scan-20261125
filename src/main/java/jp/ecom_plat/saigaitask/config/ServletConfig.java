package jp.ecom_plat.saigaitask.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jp.ecom_plat.map.servlet.SaigaiTaskPdfServlet;
import jp.ecom_plat.map.servlet.SaigaiTaskPrintImageServlet;
import jp.ecom_plat.map.servlet.SaigaiTaskReportServlet;

/**
 * Servlet登録コンフィグ
 */
@Configuration
@SuppressWarnings({"rawtypes", "unchecked"})
public class ServletConfig {

	/**
	 * @return 地図PDF出力サーブレット
	 */
	@Bean
	public ServletRegistrationBean pdfServletRegistrationBean(){
	    return new ServletRegistrationBean(new SaigaiTaskPdfServlet(),"/PdfServlet/*");
	}

	/**
	 * @return 地図画像出力サーブレット
	 */
	@Bean
	public ServletRegistrationBean printImageServletRegistrationBean(){
	    return new ServletRegistrationBean(new SaigaiTaskPrintImageServlet(),"/PrintImageServlet/*");
	}

	/**
	 * @return ファイル出力サーブレット
	 */
	@Bean
	public ServletRegistrationBean reportServletRegistrationBean(){
	    return new ServletRegistrationBean(new SaigaiTaskReportServlet(),"/ReportServlet/*");
	}
}
