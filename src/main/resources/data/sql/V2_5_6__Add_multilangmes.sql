
-- 英語メッセージを変更
update multilangmes_info set message='0: layer referred to not copied;1: only latest data copied(without history);2: copy with history;3: data copied with empty' where message='0: layer referred to not copied; 1: only latest data copied(without history); 2: copy with history; 3: data copied with empty';
-- メッセージIDをソースコードに合わせて修正（英語・日本語の２レコード）
update multilangmes_info set messageid='0: layer referred to not copied;1: only latest data copied(without history);2: copy with history;3: data co
pied with empty' where messageid='0: layer referred to not copied; 1: only latest data copied(without history); 2: copy with history; 3: data copied with empty';


-- 英語メッセージを変更
update multilangmes_info set message='true: enable;false: disable' where message='True: enable; false: disable';
-- メッセージIDをソースコードに合わせて修正（英語・日本語の２レコード）
update multilangmes_info set messageid='true: enable;false: disable' where messageid='True: enable; false: disable';


-- 英語メッセージを変更
update multilangmes_info set message='ACTUAL: performance;EXERCISE: training;TEST: test' where message='ACTUAL: performance; EXERCISE: training; TEST: test';
-- メッセージIDをソースコードに合わせて修正（英語・日本語の２レコード）
update multilangmes_info set messageid='ACTUAL: performance;EXERCISE: training;TEST: test' where messageid='ACTUAL: performance; EXERCISE: training; TEST: test';
