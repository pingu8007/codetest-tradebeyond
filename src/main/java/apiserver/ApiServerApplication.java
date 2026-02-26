package apiserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.Banner.Mode;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class ApiServerApplication {
  public static void main(String[] args) {
    SpringApplication app = new SpringApplicationBuilder(ApiServerApplication.class)
        .bannerMode(Mode.CONSOLE)
        .web(WebApplicationType.SERVLET)
        .logStartupInfo(true)
        .build();
    app.run(args);
  }
}
