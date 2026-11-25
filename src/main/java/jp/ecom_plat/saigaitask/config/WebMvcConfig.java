package jp.ecom_plat.saigaitask.config;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
 
import jp.ecom_plat.saigaitask.interceptor.RememberLocationInterceptor;
import jp.ecom_plat.saigaitask.service.AsyncUpcsvService;
 
@Configuration
@EnableAsync
public class WebMvcConfig implements WebMvcConfigurer {
 
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new RememberLocationInterceptor()).addPathPatterns("/**");
	}
	
	public static final String MVC_ASYNC_EXECUTOR = "mvcAsyncExecutor";
 
	/**
	 * 非同期処理の有効化
	 * 現状では {@link AsyncUpcsvService} で利用している。
	 */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setTaskExecutor(mvcAsyncExecutor()); // スレッドプールを利用するようにカスタマイズ
    }
 
    // ThreadPoolTaskExecutorはDIコンテナ上で管理するのがポイント
    // SpringのDIコンテナのライフサイクルに合わせて、適切なタイミングでinitializeとshutdownメソッドが呼び出される
    @Bean
    public AsyncTaskExecutor mvcAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(10);
        return executor;
    }
 
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
     configurer.setUseTrailingSlashMatch(true);
    }
}