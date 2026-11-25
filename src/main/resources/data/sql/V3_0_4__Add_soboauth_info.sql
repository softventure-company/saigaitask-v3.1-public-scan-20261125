CREATE TABLE soboauth_info (
	id bigserial not null primary key,
	localgovinfoid bigint,
	name text,
	sftpprivatekeyfile text,
	sftpuserid text,
	httpsclientcert text,
	httpsclientcertpass text,
	note text
);
COMMENT ON TABLE  soboauth_info IS 'SOBO認証情報';
COMMENT ON COLUMN soboauth_info.id IS 'ID';
COMMENT ON COLUMN soboauth_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN soboauth_info.name IS '名称';
COMMENT ON COLUMN soboauth_info.sftpprivatekeyfile IS 'SFTPプライベートキーファイル';
COMMENT ON COLUMN soboauth_info.sftpuserid IS 'SFTPユーザID';
COMMENT ON COLUMN soboauth_info.httpsclientcert IS 'HTTPSクライアント証明書';
COMMENT ON COLUMN soboauth_info.httpsclientcertpass IS 'HTTPS証明書のパスワード';
COMMENT ON COLUMN soboauth_info.note IS '備考';

ALTER TABLE soboexport_info ADD COLUMN soboauthinfoid bigint;
ALTER TABLE soboexport_info ADD COLUMN url text;
ALTER TABLE soboexport_info ADD COLUMN directory text;
COMMENT ON COLUMN soboexport_info.soboauthinfoid IS 'SOBO認証情報ID';
COMMENT ON COLUMN soboexport_info.url IS 'URL';
COMMENT ON COLUMN soboexport_info.directory IS 'ローカルディレクトリ';
