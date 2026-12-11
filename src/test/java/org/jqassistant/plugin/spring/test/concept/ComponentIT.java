package org.jqassistant.plugin.spring.test.concept;

import com.buschmais.jqassistant.core.report.api.model.Result;
import com.buschmais.jqassistant.core.rule.api.model.Concept;
import com.buschmais.jqassistant.plugin.java.api.model.TypeDescriptor;
import com.buschmais.jqassistant.plugin.java.test.assertj.TypeDescriptorCondition;
import org.assertj.core.api.Condition;
import org.jqassistant.plugin.spring.test.set.components.component.ComponentWithCustomAnnotation;
import org.jqassistant.plugin.spring.test.set.components.component.ComponentWithTransitiveCustomAnnotation;
import org.jqassistant.plugin.spring.test.set.components.component.CustomComponentAnnotation;
import org.jqassistant.plugin.spring.test.set.components.component.TransitiveCustomComponentAnnotation;
import org.jqassistant.plugin.spring.test.set.components.controller.*;
import org.jqassistant.plugin.spring.test.set.components.dependencies.direct.*;
import org.jqassistant.plugin.spring.test.set.components.repository.*;
import org.jqassistant.plugin.spring.test.set.components.security.*;
import org.jqassistant.plugin.spring.test.set.components.service.*;
import org.jqassistant.plugin.spring.test.set.components.service.Service;
import org.jqassistant.plugin.spring.test.set.injectables.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.buschmais.jqassistant.core.report.api.model.Result.Status.SUCCESS;
import static com.buschmais.jqassistant.plugin.java.test.assertj.TypeDescriptorCondition.typeDescriptor;
import static org.assertj.core.api.InstanceOfAssertFactories.list;
import static org.assertj.core.api.Assertions.assertThat;

class ComponentIT extends AbstractSpringIT {

    @Test
    void configuration() throws Exception {
        final Class<?>[] configurationComponents = { ConfigurationWithBeanProducer.class, EnableGlobalAuthenticationComponent.class,
            EnableGlobalMethodSecurityComponent.class, EnableReactiveMethodSecurityComponent.class,
            EnableWebFluxSecurityComponent.class, EnableWebMvcSecurityComponent.class,
            EnableWebSecurityComponent.class, ConfigurationWithTransitiveCustomAnnotation.class,
            ConfigurationWithCustomAnnotation.class,
            TypeWithAutoConfigurationAnnotation.class,
            TypeWithSpringBootConfigurationAnnotation.class,
        };

        @SuppressWarnings("unchecked")
        final Consumer<TypeDescriptor>[] configurationComponentDescriptors = Arrays.stream(configurationComponents)
            .map(TypeDescriptorCondition::typeDescriptor)
            .map(ComponentIT::createConsumer)
            .toArray(Consumer[]::new);

        scanClasses(configurationComponents);
        scanClasses(TransitiveCustomConfigurationAnnotation.class);
        scanClasses(CustomConfigurationAnnotation.class);
        final Result<Concept> conceptResult = applyConcept("spring-component:Configuration");
        assertThat(conceptResult.getStatus()).isEqualTo(SUCCESS);
        final List<TypeDescriptor> conceptConfigurations = conceptResult.getRows().stream()
            .map(row -> row.getColumns().get("Configuration").getValue())
            .map(TypeDescriptor.class::cast)
            .collect(Collectors.toList());

        store.beginTransaction();

        assertThat(conceptConfigurations).satisfiesExactlyInAnyOrder(configurationComponentDescriptors);

        final List<TypeDescriptor> queryConfigurations = query("MATCH (c:Spring:Configuration) RETURN c").getColumn("c");
        assertThat(queryConfigurations).satisfiesExactlyInAnyOrder(configurationComponentDescriptors);

        store.commitTransaction();
    }

    private static <T> Consumer<T> createConsumer (Condition<T> condition) {
        return condition::matches;
    }

    @Test
    void controller() throws Exception {
        scanClasses(Service.class);
        assertThat(applyConcept("spring-component:Controller").getVerificationResult().isSuccess()).isFalse();
        clearConcepts();
        scanClasses(Controller.class, ControllerWithTransitiveCustomAnnotation.class, TransitiveCustomControllerAnnotation.class,
            ControllerWithCustomAnnotation.class, CustomControllerAnnotation.class);
        assertThat(applyConcept("spring-component:Controller").getStatus()).isEqualTo(SUCCESS);
        store.beginTransaction();
        List<Object> controller = query("MATCH (c:Spring:Controller) RETURN c").getColumn("c");
        assertThat(controller.size()).isEqualTo(3);
        assertThat(controller).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(Controller.class));
        assertThat(controller).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ControllerWithTransitiveCustomAnnotation.class));
        assertThat(controller).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ControllerWithCustomAnnotation.class));
        store.commitTransaction();
    }

    @Test
    void service() throws Exception {
        scanClasses(AnnotatedRepository.class);
        assertThat(applyConcept("spring-component:Service").getVerificationResult().isSuccess()).isFalse();
        clearConcepts();
        scanClasses(Service.class, ServiceWithTransitiveCustomAnnotation.class, TransitiveCustomServiceAnnotation.class,
            ServiceWithCustomAnnotation.class, CustomServiceAnnotation.class);
        assertThat(applyConcept("spring-component:Service").getStatus()).isEqualTo(SUCCESS);
        store.beginTransaction();
        List<Object> services = query("MATCH (s:Spring:Service) RETURN s").getColumn("s");
        assertThat(services.size()).isEqualTo(3);
        assertThat(services).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(Service.class));
        assertThat(services).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ServiceWithTransitiveCustomAnnotation.class));
        assertThat(services).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ServiceWithCustomAnnotation.class));
        store.commitTransaction();
    }

    @Test
    void repository() throws Exception {
        scanClasses(AnnotatedRepository.class, ImplementedRepository.class, RepositoryWithTransitiveCustomAnnotation.class,
            TransitiveCustomRepositoryAnnotation.class, RepositoryWithCustomAnnotation.class, CustomRepositoryAnnotation.class);
        assertThat(applyConcept("spring-component:Repository").getStatus()).isEqualTo(SUCCESS);
        store.beginTransaction();
        List<Object> repositories = query("MATCH (r:Spring:Repository) RETURN r").getColumn("r");
        assertThat(repositories.size()).isEqualTo(4);
        assertThat(repositories).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(AnnotatedRepository.class));
        assertThat(repositories).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ImplementedRepository.class));
        assertThat(repositories).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(RepositoryWithTransitiveCustomAnnotation.class));
        assertThat(repositories).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(RepositoryWithCustomAnnotation.class));
        store.commitTransaction();
    }

    @Test
    void directComponentDependencies() throws Exception {
        scanClasses(TestController1.class, TestService1.class, TestService2.class, TestRepository1.class, TestRepository2.class, TestComponent.class);
        assertThat(applyConcept("spring-component:Controller").getStatus()).isEqualTo(SUCCESS);
        assertThat(applyConcept("spring-component:Service").getStatus()).isEqualTo(SUCCESS);
        assertThat(applyConcept("spring-component:Repository").getStatus()).isEqualTo(SUCCESS);
        assertThat(applyConcept("spring-component:Component").getStatus()).isEqualTo(SUCCESS);
        verifyComponentDependencies("MATCH (:Spring:Controller{name:'TestController1'})-[:DEPENDS_ON]->(c:Spring:Component) RETURN c", TestService1.class, TestRepository1.class, TestComponent.class);
        verifyComponentDependencies("MATCH (:Spring:Service{name:'TestService1'})-[:DEPENDS_ON]->(c:Spring:Component) RETURN c", TestService2.class, TestRepository1.class, TestComponent.class);
        verifyComponentDependencies("MATCH (:Spring:Repository{name:'TestRepository1'})-[:DEPENDS_ON]->(c:Spring:Component) RETURN c", TestRepository2.class, TestComponent.class);
    }

    @Test
    void component() throws Exception {
        scanClasses(ComponentWithCustomAnnotation.class, CustomComponentAnnotation.class, TransitiveCustomComponentAnnotation.class, ComponentWithTransitiveCustomAnnotation.class);
        assertThat(applyConcept("spring-component:Component").getStatus()).isEqualTo(SUCCESS);
        store.beginTransaction();
        List<Object> metaComponents = query("MATCH (c:Spring:Component) RETURN c").getColumn("c");
        assertThat(metaComponents.size()).isEqualTo(2);
        assertThat(metaComponents).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ComponentWithCustomAnnotation.class));
        assertThat(metaComponents).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(ComponentWithTransitiveCustomAnnotation.class));
    }

    private void verifyComponentDependencies(String query, Class<?>... dependencies) {
        store.beginTransaction();
        TestResult result = query(query);
        assertThat(result.getRows().size()).isEqualTo(dependencies.length);
        List<Object> components = result.getColumn("c");
        for (Class<?> dependency : dependencies) {
            assertThat(components).asInstanceOf(list(TypeDescriptor.class)).haveExactly(1, typeDescriptor(dependency));
        }
        store.commitTransaction();
    }
}
