package jp.ecom_plat.saigaitask.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class SaigaiTaskPropertiesUtil {

    private SaigaiTaskPropertiesUtil() {
    }

    public static Properties getProperties() {
        Properties properties = new Properties();

        try (InputStream is = SaigaiTaskPropertiesUtil.class
                .getClassLoader()
                .getResourceAsStream("SaigaiTask.properties");
             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {

            properties.load(reader);
            return properties;

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}