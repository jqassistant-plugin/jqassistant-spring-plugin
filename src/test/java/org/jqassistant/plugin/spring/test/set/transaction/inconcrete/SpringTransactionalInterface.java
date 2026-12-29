package org.jqassistant.plugin.spring.test.set.transaction.inconcrete;

import org.springframework.transaction.annotation.Transactional;

@Transactional
public interface SpringTransactionalInterface {

    void transactionalMethodWithRequiredSemantics();

}
