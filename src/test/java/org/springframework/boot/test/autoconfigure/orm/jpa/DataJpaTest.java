package org.springframework.boot.test.autoconfigure.orm.jpa;

import java.lang.annotation.*;

/**
 * Test stand-in for the Spring Boot 3.x annotation which was moved in Spring Boot 4 to
 * {@code org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest}.
 * <p>
 * Used to verify that rules still support the legacy FQN. The resulting violation of
 * {@code jqassistant-plugin-package:PackagesMustHaveGroupIdPrefix} is accepted in {@code jqassistant/jqassistant-baseline.xml}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface DataJpaTest {
}
