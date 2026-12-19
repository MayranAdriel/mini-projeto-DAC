package br.edu.ifpb.dac.chargemanager.infra.config;

import br.edu.ifpb.dac.chargemanager.api.soap.ChargeManagerObserverSoapEndpoint;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObserverSoapServerConfiguration {

    @Bean
    public Endpoint chargeManagerObserverJaxWsEndpoint(
            Bus bus,
            ChargeManagerObserverSoapEndpoint observerEndpoint
    ) {
        EndpointImpl endpoint = new EndpointImpl(bus, observerEndpoint);
        endpoint.publish("/observer");
        return endpoint;
    }
}
