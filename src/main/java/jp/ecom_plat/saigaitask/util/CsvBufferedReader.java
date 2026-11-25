package jp.ecom_plat.saigaitask.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

public class CsvBufferedReader extends BufferedReader {
    public CsvBufferedReader(Reader in) {
        super(in);
    }
 
    public CsvBufferedReader(Reader in, int sz) {
        super(in, sz);
    }
 
    @Override
    public String readLine() throws IOException {
        int num = 0;
        StringBuffer strBfr = new StringBuffer();
        try {
        	boolean r = false;
        	int dq = 0;
            while ((num = this.read()) >= 0) {
                strBfr.append((char) num);
                switch ((char) num) {
                case '"':
                	dq++; break;
                case '\r':
                	r = true; break;
                case '\n':
                	if (r && dq%2==0)
                		return strBfr.substring(0, strBfr.length()-2);
                	break;
                case ',':
                	// 「"」の中に「,」がある場合があるので、dqはリセットしない
                	//dq = 0; break;
                	break;
                default:
                    break;
                }
            }
        } catch (IOException e) {
            throw e;
        }
 
        if (strBfr.length() == 0) {
            return null;
        } else {
            return strBfr.toString();
        }
    }
}
