/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;


@lombok.Getter @lombok.Setter
public class GeotifflayerInfoForm {

    public String id = "";
    public String localgovinfoid = "";
    public String name = "";
    public String filename = "";
    public String filepath = "";
    public String bbox = "";
    public String minzoom = "";
    public String maxzoom = "";
    public String tilestatus = "";
    public String tilecreated = "";
    public String trackdataid = "";
    public String registtime = "";
    public String disporder = "";
    public String valid = "true";
    public String deleted = "false";

}
