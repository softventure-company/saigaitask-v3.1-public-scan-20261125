

WITH var AS (
  SELECT 'SIP4D-Xedge' AS oldval, 'Open-Xedge' AS newval
)
UPDATE multilangmes_info
SET message=replace(message, oldval, newval),
    messageid=replace(messageid, oldval, newval)
FROM var
WHERE messageid LIKE('%'||oldval||'%') OR message LIKE('%'||oldval||'%');


-- 確認SQL
-- select * from multilangmes_info where messageid like '%SIP4D-Xedge%' or message like '%SIP4D-Xedge%' order by id;
-- select * from multilangmes_info where messageid like '%Open-Xedge%' or message like '%Open-Xedge%' order by id;
