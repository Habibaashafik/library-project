package com.library.fines_service.service;

import com.library.fines_service.client.LoanClient;
import com.library.fines_service.client.LoanResponse;
import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.entity.Fine;
import com.library.fines_service.entity.FineStatus;
import com.library.fines_service.exception.BusinessRuleException;
import com.library.fines_service.exception.DownstreamServiceException;
import com.library.fines_service.exception.NotFoundException;
import com.library.fines_service.repository.FineRepository;
import feign.FeignException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FineService {
    private final FineRepository fines;
    private final LoanClient loans;
    private final BigDecimal dailyRate;

    public FineService(FineRepository fines, LoanClient loans,
                       @Value("${library.fine.daily-rate}") BigDecimal dailyRate) {
        this.fines = fines;
        this.loans = loans;
        this.dailyRate = dailyRate;
    }

    /** Called by Loan Service only after a librarian confirms the physical return. */
    @Transactional
    public FineResponse generateForReturnedLoan(Long loanId) {
        return fines.findByLoanId(loanId).map(FineResponse::from).orElseGet(() -> {
            LoanResponse loan;
            try {
                loan = loans.getLoan(loanId);
            } catch (FeignException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new DownstreamServiceException("Could not contact Loan Service", ex);
            }

            if (loan == null || loan.id() == null || loan.memberId() == null
                    || loan.bookCopyId() == null || loan.dueDate() == null
                    || !"RETURNED".equals(loan.status()) || loan.returnDate() == null) {
                throw new BusinessRuleException("A fine can only be generated after the loan is returned");
            }
            if (loan.overdueDays() <= 0) {
                throw new BusinessRuleException("This loan was returned on time; no fine is due");
            }
            if (dailyRate.signum() <= 0) {
                throw new BusinessRuleException("Configured fine rate must be greater than zero");
            }

            Fine fine = new Fine(loan.id(), loan.memberId(), loan.bookId(), loan.bookCopyId(),
                    loan.dueDate(), loan.returnDate(), loan.overdueDays(), dailyRate);
            return FineResponse.from(fines.save(fine));
        });
    }

    @Transactional(readOnly = true)
    public FineResponse getById(Long id) {
        return FineResponse.from(fines.findById(id)
                .orElseThrow(() -> new NotFoundException("Fine " + id + " was not found")));
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getAll() {
        return fines.findAll().stream().map(FineResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getByMember(Long memberId) {
        return fines.findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream().map(FineResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getUnpaid() {
        return fines.findAllByStatusOrderByCreatedAtDesc(FineStatus.UNPAID)
                .stream().map(FineResponse::from).toList();
    }
}
