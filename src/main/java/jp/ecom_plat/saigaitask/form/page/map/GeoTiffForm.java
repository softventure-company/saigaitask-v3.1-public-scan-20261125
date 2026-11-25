package jp.ecom_plat.saigaitask.form.page.map;

import org.springframework.web.multipart.MultipartFile;

/**
 * GeoTIFF登録機能のアクションフォームクラスです.
 */
@lombok.Getter @lombok.Setter
public class GeoTiffForm {

	public String id;

	public String name;

	public MultipartFile file;

	public String addlayer;

	public String menuinfoid;

	public boolean delete;

	public boolean recreatetile;

	public Double layeropacity;

	// v2.8: 任意でGeoTiffアップロードと併せてSIP4D CKANへの登録もおこなう。
	public boolean registSip4d = false;

	public GeotiffSip4dForm geotiffSip4dForm = new GeotiffSip4dForm();
}
