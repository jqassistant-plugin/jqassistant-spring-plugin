package org.springframework.security.config.annotation.web.servlet.configuration;

import java.lang.annotation.*;

/**
 * Test stand-in for the Spring Security annotation which was removed in Spring Security 7.
 * <p>
 * Used to verify that rules still support applications using older Spring Security versions. The resulting violation of
 * {@code jqassistant-plugin-package:PackagesMustHaveGroupIdPrefix} is accepted in {@code jqassistant/jqassistant-baseline.xml}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableWebMvcSecurity {
}
