package dev.marktruong.portcheck.soap;

import dev.marktruong.portcheck.service.ImporterNotFoundException;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;
import java.util.Properties;

/**
 * Contract-first SOAP endpoint wiring: a dedicated {@link MessageDispatcherServlet}
 * at /ws/*, an auto-generated WSDL from manifest-filing.xsd, schema validation on
 * every inbound request (so malformed submissions never reach the endpoint method),
 * and exception-to-SOAP-fault mapping mirroring the REST GlobalExceptionHandler's
 * philosophy — known failure modes get a specific fault, everything else a generic
 * server fault.
 */
@EnableWs
@Configuration
public class WebServiceConfig extends WsConfigurerAdapter {

    private static final String NAMESPACE = "http://portcheck.marktruong.dev/manifest-filing";

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "manifest-filing")
    public DefaultWsdl11Definition manifestFilingWsdl(XsdSchema manifestFilingSchema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("ManifestFilingPort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace(NAMESPACE);
        definition.setSchema(manifestFilingSchema);
        return definition;
    }

    @Bean
    public XsdSchema manifestFilingSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/manifest-filing.xsd"));
    }

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        PayloadValidatingInterceptor validatingInterceptor = new PayloadValidatingInterceptor();
        validatingInterceptor.setXsdSchema(manifestFilingSchema());
        try {
            validatingInterceptor.afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize SOAP payload validator", e);
        }
        interceptors.add(validatingInterceptor);
    }

    @Bean
    public SoapFaultMappingExceptionResolver exceptionResolver() {
        SoapFaultMappingExceptionResolver resolver = new SoapFaultMappingExceptionResolver();

        SoapFaultDefinition serverFault = new SoapFaultDefinition();
        serverFault.setFaultCode(SoapFaultDefinition.SERVER);
        serverFault.setFaultStringOrReason("An unexpected error occurred");
        resolver.setDefaultFault(serverFault);

        Properties exceptionMappings = new Properties();
        exceptionMappings.setProperty(ImporterNotFoundException.class.getName(), "CLIENT");
        resolver.setExceptionMappings(exceptionMappings);
        resolver.setOrder(1);
        return resolver;
    }
}
