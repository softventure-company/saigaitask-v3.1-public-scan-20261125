

WITH var AS (
  SELECT 'NIED disaster information sharing system' AS oldval, 'SIP4D-Xedge' AS newval
)
UPDATE multilangmes_info
SET message=replace(message, oldval, newval),
    messageid=replace(messageid, oldval, newval)
FROM var
WHERE messageid LIKE('%'||oldval||'%') OR message LIKE('%'||oldval||'%');


WITH var AS (
  SELECT '官民協働危機管理クラウドシステム' AS oldval, 'SIP4D-Xedge' AS newval
)
UPDATE multilangmes_info
SET message=replace(message, oldval, newval),
    messageid=replace(messageid, oldval, newval)
FROM var
WHERE messageid LIKE('%'||oldval||'%') OR message LIKE('%'||oldval||'%');


WITH var AS (
  SELECT '危機管理クラウド' AS oldval, 'SIP4D-Xedge' AS newval
)
UPDATE multilangmes_info
SET message=replace(message, oldval, newval),
    messageid=replace(messageid, oldval, newval)
FROM var
WHERE messageid LIKE('%'||oldval||'%') OR message LIKE('%'||oldval||'%');


WITH var AS (
  SELECT '自治体利活用システム' AS oldval, 'SIP4D-Xedge' AS newval
)
UPDATE multilangmes_info
SET message=replace(message, oldval, newval),
    messageid=replace(messageid, oldval, newval)
FROM var
WHERE messageid LIKE('%'||oldval||'%') OR message LIKE('%'||oldval||'%');


-- 確認SQL
-- select * from multilangmes_info where messageid like '%SIP4D-Xedge%' or message like '%SIP4D-Xedge%' order by id;
