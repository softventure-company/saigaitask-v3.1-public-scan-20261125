UPDATE tablemaster_info SET alertarea = false WHERE alertarea IS NULL;
UPDATE tablemaster_info SET devicelocation = false WHERE devicelocation IS NULL;
UPDATE tablemaster_info SET alertmessage = false WHERE alertmessage IS NULL;
