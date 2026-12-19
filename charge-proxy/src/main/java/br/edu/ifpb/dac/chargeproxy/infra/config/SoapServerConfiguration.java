package br.edu.ifpb.dac.chargeproxy.infra.config;

import br.edu.ifpb.dac.chargeproxy.api.soap.ChargeProxySoapEndpoint;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapServerConfiguration {

    @Bean
    public Endpoint chargeProxyJaxWsEndpoint(Bus bus, ChargeProxySoapEndpoint soapEndpoint) {
        EndpointImpl endpoint = new EndpointImpl(bus, soapEndpoint);
        endpoint.publish("/charges");
        return endpoint;
    }
}
