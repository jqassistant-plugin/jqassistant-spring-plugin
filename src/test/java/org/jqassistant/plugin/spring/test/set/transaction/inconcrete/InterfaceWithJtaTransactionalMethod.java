package org.jqassistant.plugin.spring.test.set.transaction.inconcrete;

import javax.transaction.Transactional;

public interface InterfaceWithJtaTransactionalMethod {

    @Transactional
    void method();

}
