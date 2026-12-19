package br.edu.ifpb.dac.chargeproxy.business.observer;

import br.edu.ifpb.dac.chargeproxy.business.domain.ChargeHookEvent;
import br.edu.ifpb.dac.chargeproxy.business.exception.InvalidGatewayRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChargeHookEventPublisher implements ChargeHookEventSubject {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChargeHookEventPublisher.class);

    private final Map<String, ChargeHookEventObserver> observers = new ConcurrentHashMap<>();

    @Override
    public void registerObserver(ChargeHookEventObserver observer) {
        if (observer == null || observer.endpointUrl() == null || observer.endpointUrl().isBlank()) {
            throw new InvalidGatewayRequestException("Observer endpoint URL must not be blank");
        }
        String normalizedUrl = observer.endpointUrl().trim();
        observers.put(normalizedUrl, observer);
        LOGGER.info("Observer registered for hook events: {}", normalizedUrl);
    }

    @Override
    public void removeObserver(String endpointUrl) {
        if (endpointUrl == null || endpointUrl.isBlank()) {
            return;
        }
        observers.remove(endpointUrl.trim());
        LOGGER.info("Observer removed: {}", endpointUrl.trim());
    }

    @Override
    public List<String> listObserverEndpoints() {
        return List.copyOf(observers.keySet());
    }

    @Override
    public void notifyObservers(ChargeHookEvent event) {
        for (ChargeHookEventObserver observer : observers.values()) {
            observer.onHookEvent(event);
        }
    }
}
