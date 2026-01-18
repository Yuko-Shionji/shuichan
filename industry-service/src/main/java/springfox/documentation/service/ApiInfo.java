package springfox.documentation.service;

/**
 * 空的ApiInfo类，用于避免NoClassDefFoundError
 */
public class ApiInfo {
    public static class Builder {
        public ApiInfo build() {
            return new ApiInfo();
        }
        
        public Builder title(String title) {
            return this;
        }
        
        public Builder description(String description) {
            return this;
        }
        
        public Builder version(String version) {
            return this;
        }
        
        public Builder termsOfServiceUrl(String termsOfServiceUrl) {
            return this;
        }
        
        public Builder contact(Contact contact) {
            return this;
        }
        
        public Builder license(String license) {
            return this;
        }
        
        public Builder licenseUrl(String licenseUrl) {
            return this;
        }
        
        public Builder extensions(java.util.List<?> extensions) {
            return this;
        }
    }
}
