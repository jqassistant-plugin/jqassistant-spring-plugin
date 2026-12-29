package org.jqassistant.plugin.spring.test.set.transaction.inconcrete;

import org.springframework.transaction.annotation.Transactional;

public interface InterfaceWithSpringTransactionalMethod {

    @Transactional
    void method();

}
