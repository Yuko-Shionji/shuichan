package springfox.documentation.spring.web.plugins;

import org.springframework.context.annotation.Bean;

/**
 * 空的Docket类，用于避免NoClassDefFoundError
 */
public class Docket {
    public static class Builder {
        public Docket build() {
            return new Docket();
        }
        
        public Builder apiInfo(springfox.documentation.service.ApiInfo apiInfo) {
            return this;
        }
        
        public Builder select() {
            return this;
        }
        
        public Builder paths(springfox.documentation.builders.PathSelectors any) {
            return this;
        }
        
        public Builder apis(springfox.documentation.builders.RequestHandlerSelectors basePackage) {
            return this;
        }
    }
    
    @Bean
    public static Builder builder() {
        return new Builder();
    }
}
