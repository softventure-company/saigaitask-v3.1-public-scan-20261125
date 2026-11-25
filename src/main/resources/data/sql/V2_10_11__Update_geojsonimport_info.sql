ALTER TABLE geojsonimport_info ADD COLUMN importmode integer NOT NULL DEFAULT 0;
COMMENT ON COLUMN geojsonimport_info.importmode IS 'SIP4D-ZIP取込モード';


