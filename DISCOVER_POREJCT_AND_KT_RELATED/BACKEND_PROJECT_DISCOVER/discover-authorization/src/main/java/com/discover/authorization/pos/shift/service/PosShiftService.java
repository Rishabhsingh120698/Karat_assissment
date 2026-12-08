package com.discover.authorization.pos.shift.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.merchant.entity.Merchant;
import com.discover.authorization.merchant.entity.PosTerminal;
import com.discover.authorization.merchant.repository.MerchantRepository;
import com.discover.authorization.merchant.repository.PosTerminalRepository;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.pos.shift.dto.*;
import com.discover.authorization.pos.shift.entity.*;
import com.discover.authorization.pos.shift.repository.*;
import com.discover.authorization.pos.cash.repository.PosCashSaleRepository;

@Service
public class PosShiftService {
    private final MerchantUserMappingRepository mappings;
    private final MerchantRepository merchants;
    private final PosTerminalRepository terminals;
    private final PosShiftRepository shifts;
    private final PosCashMovementRepository movements;
    private final PosCashSaleRepository cashSales;

    public PosShiftService(MerchantUserMappingRepository mappings, MerchantRepository merchants,
            PosTerminalRepository terminals, PosShiftRepository shifts, PosCashMovementRepository movements, PosCashSaleRepository cashSales) {
        this.mappings=mappings; this.merchants=merchants; this.terminals=terminals; this.shifts=shifts; this.movements=movements; this.cashSales=cashSales;
    }

    @Transactional
    public PosShiftResponse open(String username, OpenPosShiftRequest request) {
        Merchant merchant = merchantFor(username);
        PosTerminal terminal = terminals.findByTerminalCode(request.getTerminalCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "POS terminal not found"));
        if (!"ACTIVE".equals(terminal.getStatus()) || terminal.getStore()==null || terminal.getStore().getMerchant()==null
                || !merchant.getMerchantId().equals(terminal.getStore().getMerchant().getMerchantId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Terminal is not active or does not belong to this merchant");
        }
        if (shifts.existsByUsernameAndTerminalCodeAndStatus(username, request.getTerminalCode(), "OPEN")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An open shift already exists for this cashier and terminal");
        }
        PosShift shift = new PosShift();
        shift.setMerchantCode(merchant.getMerchantCode()); shift.setTerminalCode(request.getTerminalCode());
        shift.setUsername(username); shift.setOpeningCash(request.getOpeningCash()); shift.setCurrencyCode(request.getCurrencyCode());
        shift.setOpeningNote(request.getOpeningNote()); shift.setStatus("OPEN");
        return response(shifts.save(shift));
    }

    @Transactional(readOnly=true)
    public PosShiftResponse active(String username) {
        Merchant merchant=merchantFor(username);
        PosShift shift=shifts.findFirstByUsernameAndMerchantCodeAndStatusOrderByOpenedAtDesc(username, merchant.getMerchantCode(), "OPEN")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No active POS shift found"));
        return response(shift);
    }

    @Transactional
    public PosShiftResponse recordCashMovement(String username, Long shiftId, CashMovementRequest request) {
        PosShift shift=ownedShift(username, shiftId);
        ensureOpen(shift);
        PosCashMovement movement=new PosCashMovement(); movement.setShiftId(shiftId); movement.setMovementType(request.getMovementType());
        movement.setAmount(request.getAmount()); movement.setReason(request.getReason()); movement.setRecordedBy(username);
        movements.save(movement);
        return response(shift);
    }

    @Transactional
    public PosShiftResponse close(String username, Long shiftId, ClosePosShiftRequest request) {
        PosShift shift=ownedShift(username, shiftId); ensureOpen(shift);
        shift.setDeclaredClosingCash(request.getDeclaredClosingCash()); shift.setClosingNote(request.getClosingNote());
        shift.setStatus("CLOSED"); shift.setClosedAt(LocalDateTime.now());
        return response(shifts.save(shift));
    }

    @Transactional(readOnly=true)
    public PosShiftResponse get(String username, Long shiftId) { return response(ownedShift(username, shiftId)); }

    @Transactional(readOnly=true)
    public List<PosShiftResponse> history(String username) {
        Merchant merchant=merchantFor(username);
        return shifts.findTop100ByUsernameAndMerchantCodeOrderByOpenedAtDesc(username, merchant.getMerchantCode())
                .stream().map(this::response).toList();
    }

    @Transactional(readOnly=true)
    public PosShiftResponse reconciliation(String username, Long shiftId) { return response(ownedShift(username, shiftId)); }

    private PosShift ownedShift(String username, Long shiftId) {
        Merchant merchant=merchantFor(username);
        return shifts.findByShiftIdAndMerchantCode(shiftId, merchant.getMerchantCode())
                .filter(s -> username.equals(s.getUsername()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "POS shift not found"));
    }
    private Merchant merchantFor(String username) {
        MerchantUserMapping mapping=mappings.findByUsernameAndStatus(username,"ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant mapping"));
        return merchants.findById(mapping.getMerchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant not found"));
    }
    private void ensureOpen(PosShift shift) {
        if (!"OPEN".equals(shift.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"POS shift is already closed");
    }
    private PosShiftResponse response(PosShift shift) {
        List<PosCashMovement> list=movements.findByShiftIdOrderByCreatedAtAsc(shift.getShiftId());
        BigDecimal cashIn=list.stream().filter(m->"CASH_IN".equals(m.getMovementType())).map(PosCashMovement::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal cashOut=list.stream().filter(m->"CASH_OUT".equals(m.getMovementType())).map(PosCashMovement::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal salesTotal=cashSales.sumCompletedSalesByShiftId(shift.getShiftId());
        if(salesTotal==null) salesTotal=BigDecimal.ZERO;
        BigDecimal expected=shift.getOpeningCash().add(cashIn).subtract(cashOut).add(salesTotal);
        PosShiftResponse r=new PosShiftResponse(); r.setShiftId(shift.getShiftId()); r.setMerchantCode(shift.getMerchantCode());
        r.setTerminalCode(shift.getTerminalCode()); r.setUsername(shift.getUsername()); r.setStatus(shift.getStatus());
        r.setOpeningCash(shift.getOpeningCash()); r.setCashIn(cashIn); r.setCashOut(cashOut); r.setCashSales(salesTotal); r.setExpectedClosingCash(expected);
        r.setDeclaredClosingCash(shift.getDeclaredClosingCash());
        if (shift.getDeclaredClosingCash()!=null) r.setCashVariance(shift.getDeclaredClosingCash().subtract(expected));
        r.setCurrencyCode(shift.getCurrencyCode()); r.setOpenedAt(shift.getOpenedAt()); r.setClosedAt(shift.getClosedAt());
        r.setOpeningNote(shift.getOpeningNote()); r.setClosingNote(shift.getClosingNote()); return r;
    }
}
