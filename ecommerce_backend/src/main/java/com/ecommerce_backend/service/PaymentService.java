package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.CreatePaymentRequest;
import com.ecommerce_backend.dto.PaymentResponse;
import com.ecommerce_backend.dto.VerifyPaymentRequest;
import com.ecommerce_backend.entity.Payment;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.exception.InvalidCredentialsException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.PaymentRepository;
import com.ecommerce_backend.repository.UserRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Order;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final CheckoutService checkoutService;
    private final String keyId;
    private final String keySecret;

    public PaymentService(PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          CheckoutService checkoutService,
                          @Value("${razorpay.key-id}") String keyId,
                          @Value("${razorpay.key-secret}") String keySecret) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.checkoutService = checkoutService;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    @Transactional
    public PaymentResponse createOrder(String email, CreatePaymentRequest request) {
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()) {
            throw new IllegalStateException("Razorpay test credentials are not configured.");
        }

        var checkout = checkoutService.createSummary(
                email,
                new com.ecommerce_backend.dto.CheckoutRequest(request.addressId()));

        long amountPaise = checkout.grandTotal().multiply(new BigDecimal("100")).longValueExact();

        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            JSONObject options = new JSONObject();
            options.put("amount", amountPaise);
            options.put("currency", "INR");
            options.put("receipt", "checkout-" + System.currentTimeMillis());

            Order razorpayOrder = client.orders.create(options);

            User user = findUser(email);
            Payment payment = new Payment(
                    user,
                    razorpayOrder.get("id"),
                    checkout.grandTotal()
            );

            payment = paymentRepository.save(payment);

            return new PaymentResponse(
                    payment.getId(),
                    payment.getRazorpayOrderId(),
                    keyId,
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getStatus()
            );
        } catch (RazorpayException exception) {
            throw new IllegalArgumentException("Unable to create Razorpay payment order.");
        }
    }

    @Transactional
    public PaymentResponse verifyPayment(String email, VerifyPaymentRequest request) {
        if (keySecret == null || keySecret.isBlank()) {
            throw new IllegalStateException("Razorpay test credentials are not configured.");
        }

        Payment payment = paymentRepository.findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment order not found."));

        User user = findUser(email);
        if (!payment.getUser().getId().equals(user.getId())) {
            throw new InvalidCredentialsException("Payment does not belong to this customer.");
        }

        String expectedSignature;
        try {
            expectedSignature = hmacSha256(
                    request.razorpayOrderId() + "|" + request.razorpayPaymentId(),
                    keySecret
            );
        } catch (Exception exception) {
            throw new IllegalArgumentException("Unable to verify payment signature.");
        }

        if (!expectedSignature.equalsIgnoreCase(request.razorpaySignature())) {
            payment.markFailed();
            paymentRepository.save(payment);
            throw new InvalidCredentialsException("Payment signature verification failed.");
        }

        payment.markSuccess(request.razorpayPaymentId());
        paymentRepository.save(payment);

        return new PaymentResponse(
                payment.getId(),
                payment.getRazorpayOrderId(),
                keyId,
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus()
        );
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private String hmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder result = new StringBuilder();
        for (byte value : hash) {
            result.append(String.format("%02x", value));
        }
        return result.toString();
    }
}
