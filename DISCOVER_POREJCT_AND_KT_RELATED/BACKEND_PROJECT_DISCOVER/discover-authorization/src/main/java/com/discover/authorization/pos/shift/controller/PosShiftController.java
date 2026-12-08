package com.discover.authorization.pos.shift.controller;

import java.security.Principal;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.pos.shift.dto.*;
import com.discover.authorization.pos.shift.service.PosShiftService;

@RestController
@RequestMapping("/api/pos/shifts")
public class PosShiftController {
    private final PosShiftService service;
    public PosShiftController(PosShiftService service){this.service=service;}
    @PostMapping("/open") public ResponseEntity<PosShiftResponse> open(@Valid @RequestBody OpenPosShiftRequest request, Principal principal){return ResponseEntity.ok(service.open(principal.getName(),request));}
    @GetMapping("/active") public ResponseEntity<PosShiftResponse> active(Principal principal){return ResponseEntity.ok(service.active(principal.getName()));}
    @GetMapping("/{shiftId}") public ResponseEntity<PosShiftResponse> get(@PathVariable Long shiftId, Principal principal){return ResponseEntity.ok(service.get(principal.getName(),shiftId));}
    @PostMapping("/{shiftId}/cash-movements") public ResponseEntity<PosShiftResponse> movement(@PathVariable Long shiftId,@Valid @RequestBody CashMovementRequest request,Principal principal){return ResponseEntity.ok(service.recordCashMovement(principal.getName(),shiftId,request));}
    @PostMapping("/{shiftId}/close") public ResponseEntity<PosShiftResponse> close(@PathVariable Long shiftId,@Valid @RequestBody ClosePosShiftRequest request,Principal principal){return ResponseEntity.ok(service.close(principal.getName(),shiftId,request));}
    @GetMapping("/history") public ResponseEntity<List<PosShiftResponse>> history(Principal principal){return ResponseEntity.ok(service.history(principal.getName()));}
    @GetMapping("/{shiftId}/reconciliation") public ResponseEntity<PosShiftResponse> reconciliation(@PathVariable Long shiftId,Principal principal){return ResponseEntity.ok(service.reconciliation(principal.getName(),shiftId));}
}
