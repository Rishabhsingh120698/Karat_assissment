package com.discover.authorization.pos.receipt.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.PaymentRefund;
import com.discover.authorization.merchant.entity.Merchant;
import com.discover.authorization.merchant.repository.MerchantRepository;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.pos.entity.PosPayment;
import com.discover.authorization.pos.receipt.dto.PosReceiptResponse;
import com.discover.authorization.pos.repository.PosPaymentRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.PaymentRefundRepository;

@Service
public class PosReceiptService {
    private final MerchantUserMappingRepository mappings;
    private final MerchantRepository merchants;
    private final PosPaymentRepository payments;
    private final AuthorizationRepository authorizations;
    private final PaymentRefundRepository refunds;

    public PosReceiptService(MerchantUserMappingRepository mappings, MerchantRepository merchants,
            PosPaymentRepository payments, AuthorizationRepository authorizations,
            PaymentRefundRepository refunds) {
        this.mappings = mappings;
        this.merchants = merchants;
        this.payments = payments;
        this.authorizations = authorizations;
        this.refunds = refunds;
    }

    @Transactional(readOnly = true)
    public PosReceiptResponse transactionReceipt(String username, Long posPaymentId) {
        PosPayment payment = ownedPayment(username, posPaymentId);
        PosReceiptResponse result = baseReceipt(payment);
        result.setReceiptType("CAPTURED".equals(payment.getStatus())
                || "PARTIALLY_REFUNDED".equals(payment.getStatus())
                || "REFUNDED".equals(payment.getStatus()) ? "PAYMENT_CAPTURE" : "PAYMENT_TRANSACTION");
        result.setReceiptAmount(payment.getAmount());
        result.setReprintNotice("REPRINT - This receipt is a copy. No payment was initiated.");
        return result;
    }

    @Transactional(readOnly = true)
    public PosReceiptResponse refundReceipt(String username, Long posPaymentId, Long refundId) {
        PosPayment payment = ownedPayment(username, posPaymentId);
        if (payment.getAuthorizationTransactionId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Refund not found for POS payment");
        }
        PaymentRefund refund = refunds.findById(refundId)
                .filter(r -> r.getAuthorizationTransactionId().equals(payment.getAuthorizationTransactionId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Refund not found for POS payment"));
        PosReceiptResponse result = baseReceipt(payment);
        result.setReceiptType("REFUND");
        result.setReceiptAmount(refund.getRefundAmount());
        result.setRefundId(refund.getRefundId());
        result.setRefundReference(refund.getRefundReference());
        result.setRefundStatus(refund.getRefundStatus());
        result.setRefundReason(refund.getRefundReason());
        result.setRefundDate(refund.getCreatedAt());
        result.setReprintNotice("REPRINT - This refund receipt is a copy. No refund was processed.");
        return result;
    }

    private PosReceiptResponse baseReceipt(PosPayment payment) {
        PosReceiptResponse result = new PosReceiptResponse();
        result.setPosPaymentId(payment.getPosPaymentId());
        result.setTransactionReference(payment.getTransactionReference());
        result.setMerchantCode(payment.getMerchantCode());
        result.setTerminalCode(payment.getTerminalCode());
        result.setOriginalAmount(payment.getAmount());
        result.setCurrencyCode(payment.getCurrencyCode());
        result.setPaymentStatus(payment.getStatus());
        result.setAuthorizationTransactionId(payment.getAuthorizationTransactionId());
        result.setTransactionDate(payment.getCreatedAt());
        if (payment.getAuthorizationTransactionId() != null) {
            AuthorizationTransaction auth = authorizations.findById(payment.getAuthorizationTransactionId()).orElse(null);
            if (auth != null) result.setAuthorizationId(auth.getAuthorizationId());
        }
        return result;
    }

    private PosPayment ownedPayment(String username, Long id) {
        MerchantUserMapping mapping = mappings.findByUsernameAndStatus(username, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No active merchant mapping"));
        Merchant merchant = merchants.findById(mapping.getMerchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Merchant not found"));
        return payments.findByPosPaymentIdAndMerchantCode(id, merchant.getMerchantCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "POS payment not found"));
    }
}
