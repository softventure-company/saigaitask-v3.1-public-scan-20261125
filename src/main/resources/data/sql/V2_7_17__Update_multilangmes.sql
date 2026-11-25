UPDATE multilangmes_info set message = REPLACE(message, 'Add - ', '追加 - ') WHERE message LIKE 'Add - %' AND multilanginfoid = 2;
UPDATE multilangmes_info set message = REPLACE(message, 'Edit - ', '編集 - ') WHERE message LIKE 'Edit - %' AND multilanginfoid = 2;
UPDATE multilangmes_info set message = REPLACE(message, 'Delete - ', '削除 - ') WHERE message LIKE 'Delete - %' AND multilanginfoid = 2;
UPDATE multilangmes_info set message = REPLACE(message, 'Record copy - ', 'レコードコピー - ') WHERE message LIKE 'Record copy - %' AND multilanginfoid = 2;
