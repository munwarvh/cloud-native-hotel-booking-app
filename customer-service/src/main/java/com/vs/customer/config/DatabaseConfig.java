package com.vs.customer.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import oracle.soda.OracleDatabase;
import oracle.soda.OracleException;
import oracle.soda.rdbms.OracleRDBMSClient;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.vs.customer.oci.OciHelperBean;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


@Configuration
public class DatabaseConfig {

    @Autowired(required = false)
    OciHelperBean ociHelperBean;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String userName;

    @Value("${spring.datasource.password}")
    private String password;

    public String getDbUrl() {
        return dbUrl;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }


    // OracleRDBMSClient and OracleDatabase beans are only needed for Oracle (non-local) profiles
    @Bean
    @Profile("!local")
    OracleRDBMSClient oracleRDBMSClient() {
        OracleRDBMSClient oracleRDBMSClient = new OracleRDBMSClient();
        return oracleRDBMSClient;
    }

    @Bean
    @Profile("!local")
    OracleDatabase oracleDatabase() throws OracleException, SQLException, Exception {

        String adbUsernameOcid = ociHelperBean != null ? ociHelperBean.getAdbUsernameOcid() : null;
        String adbPasswordOcid = ociHelperBean != null ? ociHelperBean.getAdbPasswordOcid() : null;

        if(adbUsernameOcid != null && adbUsernameOcid.startsWith("ocid1.vaultsecret") && adbPasswordOcid != null && adbPasswordOcid.startsWith("ocid1.vaultsecret")) {
            try {
                String adbUserName = ociHelperBean.getSecretValue(adbUsernameOcid);
                String adbPassword = ociHelperBean.getSecretValue(adbPasswordOcid);
                if(adbUserName != null && adbPassword != null) {
                    this.userName = adbUserName;
                    this.password = adbPassword;
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Unable to get  OCI Secrets");
            }
        }


        // This connection is created only for testing connectivity
        Connection connection = DriverManager.getConnection(dbUrl, userName, password);
        Properties props = new Properties();
        props.put("oracle.soda.sharedMetadataCache", "true");
        OracleDatabase oracleDatabase = new OracleRDBMSClient(props).getDatabase(connection);
        connection.close();
        return oracleDatabase;
    }

}
