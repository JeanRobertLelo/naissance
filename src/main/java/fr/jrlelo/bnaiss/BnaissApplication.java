package fr.jrlelo.bnaiss;

import fr.jrlelo.bnaiss.security.RsaKeys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

//Desactivation temporaire de la securite dans spring security avec :
// exclude = {SecurityAutoConfiguration.class,SecuredAuthorizationManager.class}
@EnableConfigurationProperties(RsaKeys.class)
@SpringBootApplication
public class BnaissApplication {

    public static void main(String[] args) {
        SpringApplication.run(BnaissApplication.class, args);
    }

}
