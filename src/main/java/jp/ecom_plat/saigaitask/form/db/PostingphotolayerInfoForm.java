/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;

@lombok.Getter @lombok.Setter
public class PostingphotolayerInfoForm {

	public String id = "";

	public String localgovinfoid = "";

	public String tablemasterinfoid = "";

	public String commentAttrid = "";

	public String groupAttrid = "";

	public String nameAttrid = "";

	public String contactAttrid = "";

	public String timeAttrid = "";

	public String directionAttrid = "";

	public String heightAttrid = "";

	public String flagAttrid = "";

	public String copytablemasterinfoid = "";

	public String copycommentAttrid = "";

	public String copygroupAttrid = "";

	public String copynameAttrid = "";

	public String copycontactAttrid = "";

	public String copytimeAttrid = "";

	public String copydirectionAttrid = "";

	public String copyheightAttrid = "";

	public String maximagewidth = "";

	public String disastertypeAttrid = ""; // 2018.12.01 高度化：新投稿写真画面

}
