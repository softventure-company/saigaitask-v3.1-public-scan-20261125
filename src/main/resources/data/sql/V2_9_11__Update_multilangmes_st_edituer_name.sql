

-- st_edituserの「[NIED DISS]Editor」はmessageidを「EDITUSERATTR_NAME」に変更
DELETE FROM multilangmes_info WHERE messageid='[NIED DISS]Editor';
insert into multilangmes_info values (DEFAULT,2,'EDITUSERATTR_NAME','編集班');
insert into multilangmes_info values (DEFAULT,1,'EDITUSERATTR_NAME','Editorial group');
