package org.jqassistant.plugin.spring.test.set.test.spring_boot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * Uses the {@link DataJpaTest} annotation as provided by Spring Boot < 4.
 */
@DataJpaTest
public class LegacySpringDataJpaTestClass {
    @Test
    public void test() {}
}
