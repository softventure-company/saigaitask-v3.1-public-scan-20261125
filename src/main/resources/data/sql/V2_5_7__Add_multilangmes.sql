
-- V2_5_6のメッセージIDの変更ミスを修正
-- メッセージIDをソースコードに合わせて修正（英語・日本語の２レコード）
update multilangmes_info set messageid='0: layer referred to not copied;1: only latest data copied(without history);2: copy with history;3: data copied with empty' where messageid='0: layer referred to not copied;1: only latest data copied(without history);2: copy with history;3: data co
pied with empty';

