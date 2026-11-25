package jp.ecom_plat.saigaitask.service;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import jp.ecom_plat.saigaitask.action.ServiceException;

/**
 * 非同期処理汎用サービスクラス
 */
@org.springframework.stereotype.Service
public class AsyncService extends BaseService {

	/**
	 * 非同期処理を実行する
	 * @param callable
	 * @return
	 */
	@Async//(WebMvcConfig.MVC_ASYNC_EXECUTOR)
	public <T> Future<T> execute(Callable<T> callable) {
		try {
			return new AsyncResult<T>(callable.call());
		} catch (Exception e) {
			throw new ServiceException("Async Error", e);
		}
	}

	/**
	 * 非同期処理が終わるまで待つ
	 * @param future
	 */
	public void wait(Future<?> future) {
		wait(future, 10);
	}

	/**
	 * 非同期処理が終わるまで待つ
	 * @param future
	 */
	public void wait(Future<?> future, long millis) {
		try {
			// Wait Async
			while(future.isDone()==false) {
				Thread.sleep(millis);
			}
		} catch(Exception e) {
			throw new ServiceException("Async Wait Error", e);
		}
	}
}
