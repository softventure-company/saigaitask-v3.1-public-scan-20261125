/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;

import org.seasar.struts.annotation.IntegerType;

@lombok.Getter @lombok.Setter
public class StatusmonitoritemInfoForm {

	public String id = "";

	public String statusmonitorinfoid = "";

	public String tablemasterinfoid = "";

	public String calculation = "";

	public String valid = "true";

	public String note = "";

	@IntegerType
	public String disporder = "";
}
