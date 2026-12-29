package org.jqassistant.plugin.spring.test.set.transaction.inconcrete;

import jakarta.transaction.Transactional;

public abstract class ClassWithAbstractJtaJakartaTransactionalMethod {

    @Transactional
    abstract void method();

}
