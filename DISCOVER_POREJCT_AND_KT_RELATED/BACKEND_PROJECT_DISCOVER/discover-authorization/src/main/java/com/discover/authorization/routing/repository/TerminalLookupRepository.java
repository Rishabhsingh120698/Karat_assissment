package com.discover.authorization.routing.repository;
import com.discover.authorization.merchant.entity.PosTerminal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TerminalLookupRepository extends JpaRepository<PosTerminal,Long>{Optional<PosTerminal> findByTerminalCode(String terminalCode);}
