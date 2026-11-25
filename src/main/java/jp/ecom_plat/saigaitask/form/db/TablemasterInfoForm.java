/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;

@lombok.Getter @lombok.Setter

public class TablemasterInfoForm {

	public String id = "";

	public String mapmasterinfoid = "";

	public String layerid = "";

	public String tablename = "";
	
	public String traininglayerid = "";
	
	public String trainingtablename = "";

	public String name = "";

	public String geometrytype = "";

	public String copy = "";

	public String addresscolumn = "";

	public String updatecolumn = "";

	public String coordinatecolumn = "";

	public String registernamecolumn = "";

	public String controlnumbercolumn = "";

	public String mgrscolumn = "";

	public String mgrsdigit = "";

	public String alerttime = "";
	
	public String aiflagtype = "";

	public String note = "";

	public String deleted = "false";

	public String reset = "false";

	public String paging = "true";

	public String alertarea = "false";

	public String devicelocation = "false";

	public String alertmessage = "false";

	public String imported = "false";
}
