package org.jqassistant.plugin.spring.test.constraint;

import com.buschmais.jqassistant.core.report.api.model.Result;
import com.buschmais.jqassistant.core.report.api.model.Row;
import com.buschmais.jqassistant.core.rule.api.model.Constraint;
import com.buschmais.jqassistant.plugin.java.api.model.MethodDescriptor;
import com.buschmais.jqassistant.plugin.java.api.model.TypeDescriptor;
import com.buschmais.jqassistant.plugin.java.test.AbstractJavaPluginIT;
import org.jqassistant.plugin.spring.test.set.transaction.*;
import org.jqassistant.plugin.spring.test.set.transaction.inconcrete.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.buschmais.jqassistant.core.report.api.model.Result.Status.FAILURE;
import static com.buschmais.jqassistant.core.report.api.model.Result.Status.SUCCESS;
import static com.buschmais.jqassistant.plugin.java.test.assertj.TypeDescriptorCondition.typeDescriptor;
import static com.buschmais.jqassistant.plugin.java.test.assertj.MethodDescriptorCondition.methodDescriptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

class AbstractOrInterfaceMethodAnnotatedWithTransactionalIT extends AbstractJavaPluginIT {

    @ParameterizedTest
    @ValueSource(classes = {ClassWithAbstractJtaJakartaTransactionalMethod.class, InterfaceWithJtaTransactionalMethod.class,
        InterfaceWithSpringTransactionalMethod.class})
    void abstractOrInterfaceMethodAnnotatedWithTransactional(Class<?> type) throws Exception {
        scanClasses(type);
        final Result<Constraint> constraintResult = validateConstraint("spring-transaction:AbstractOrInterfaceMethodAnnotatedWithTransactional");
        assertThat(constraintResult.getStatus()).isEqualTo(FAILURE);

        store.beginTransaction();
        assertThat(constraintResult.getRows()).hasSize(1);
        final Row row = constraintResult.getRows().get(0);
        assertThat(row.getColumns().get("Type").getValue()).asInstanceOf(type(TypeDescriptor.class))
            .is(typeDescriptor(type));
        assertThat(row.getColumns().get("Method").getValue()).asInstanceOf(type(MethodDescriptor.class))
            .is(methodDescriptor(type, "method"));
        store.commitTransaction();
    }

    @Test
    void abstractOrInterfaceMethodAnnotatedWithTransactionalNoViolations() throws Exception {
        scanClasses(JtaJakartaTransactionalClass.class, JtaTransactionalClass.class,
            SpringTransactionalClass.class, SpringTransactionalImplementingClass.class,
            SpringTransactionalSubClass.class,
            JtaJakartaTransactionalAbstractClass.class, JtaTransactionalInterface.class,
            SpringTransactionalInterface.class);
        final Result<Constraint> constraintResult = validateConstraint("spring-transaction:AbstractOrInterfaceMethodAnnotatedWithTransactional");
        assertThat(constraintResult.getStatus()).isEqualTo(SUCCESS);

        store.beginTransaction();
        assertThat(constraintResult.getRows()).isEmpty();
        store.commitTransaction();
    }

}
