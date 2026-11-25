/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;

@lombok.Getter @lombok.Setter
public class KafkalayerInfoForm {

    public String id = "";

    public String localgovinfoid = "";

    public String producertopic = "";

    public String filterexpr = "";

    public String downloadurl = "";

    public String ttid = "";

    public String importmode = "0";

    public String responsemetadata = "";

    public String valid = "";
}
