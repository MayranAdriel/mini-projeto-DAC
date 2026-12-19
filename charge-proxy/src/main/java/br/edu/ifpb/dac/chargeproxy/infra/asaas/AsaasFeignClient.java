package br.edu.ifpb.dac.chargeproxy.infra.asaas;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "asaasGatewayClient",
        url = "${asaas.api.base-url}",
        configuration = AsaasFeignConfiguration.class
)
public interface AsaasFeignClient {

    @PostMapping("/customers")
    AsaasCustomerResponse registerCustomer(@RequestBody AsaasCreateCustomerRequest request);

    @PostMapping("/payments")
    AsaasPaymentResponse registerPayment(@RequestBody AsaasCreatePaymentRequest request);

    @PutMapping("/payments/{id}")
    AsaasPaymentResponse modifyPayment(
            @PathVariable("id") String paymentId,
            @RequestBody AsaasUpdatePaymentRequest request
    );

    @DeleteMapping("/payments/{id}")
    AsaasDeletePaymentResponse removePayment(@PathVariable("id") String paymentId);

    @GetMapping("/payments/{id}/pixQrCode")
    AsaasPixQrCodeResponse fetchPixQrCode(@PathVariable("id") String paymentId);
}
