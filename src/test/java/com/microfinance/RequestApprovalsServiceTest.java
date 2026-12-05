package com.microfinance;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.microfinance.controller.RequestApprovalsController;
import com.microfinance.dto.ApiResponse;
import com.microfinance.model.AccountTransaction;
import com.microfinance.model.FullMaturity;
import com.microfinance.model.IncomingReceiptEntry;
import com.microfinance.model.LoanPayment;
import com.microfinance.model.OutgoingPaymentEntry;
import com.microfinance.model.partialMaturityPayment;
import com.microfinance.repository.AccountTransactionRepo;
import com.microfinance.repository.AddCustomerRepo;
import com.microfinance.repository.AddInvestmentRepo;
import com.microfinance.repository.CreateSavingAccountRepo;
import com.microfinance.repository.DailyPremiumRenewalRepo;
import com.microfinance.repository.FlexibleRenewalRepo;
import com.microfinance.repository.FullMaturityRepo;
import com.microfinance.repository.IncomingReceiptRepo;
import com.microfinance.repository.LoanPaymentRepo;
import com.microfinance.repository.OutgoingPaymentRepo;
import com.microfinance.repository.PartialMaturitypaymentRepo;
import com.microfinance.repository.PolicyRenewalRepo;
import com.microfinance.repository.SavingAccountFundTransferRepo;
import com.microfinance.repository.TransferShareRepo;
import com.microfinance.service.RequestApprovalsService;

@ExtendWith(MockitoExtension.class)
public class RequestApprovalsServiceTest {

	@Mock AddCustomerRepo addCustomerRepo;
	@Mock CreateSavingAccountRepo createSavingAccountRepo;
	@Mock AddInvestmentRepo addInvestmentRepo;
	@Mock PolicyRenewalRepo policyRenewalRepo;
	@Mock FlexibleRenewalRepo flexibleRenewalRepo;
	@Mock DailyPremiumRenewalRepo dailyPremiumRenewalRepo;
	@Mock SavingAccountFundTransferRepo savingAccountFundTransferRepo;
	@Mock TransferShareRepo transferShareRepo;
	@Mock PartialMaturitypaymentRepo partialMaturitypaymentRepo;
	@Mock FullMaturityRepo fullMaturityRepo;
	@Mock AccountTransactionRepo accountTransactionRepo;
	@Mock LoanPaymentRepo loanPaymentRepo;
	@Mock IncomingReceiptRepo incomingReceiptRepo;
	@Mock OutgoingPaymentRepo outgoingPaymentRepo;

	@InjectMocks
	private RequestApprovalsService service;

	@InjectMocks
	private RequestApprovalsController controller;

	@BeforeEach
	void setupController() {
		// Mockito @InjectMocks doesn't nested-inject service into controller automatically
		try {
			java.lang.reflect.Field f = RequestApprovalsController.class.getDeclaredField("requestApprovalsService");
			f.setAccessible(true);
			f.set(controller, service);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Test
	void emptyUnapprovedEndpointsReturn200Ok() {
		when(addCustomerRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(addInvestmentRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(policyRenewalRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(flexibleRenewalRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(dailyPremiumRenewalRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(savingAccountFundTransferRepo.findByIsApprovedFalse()).thenReturn(Collections.emptyList());
		when(partialMaturitypaymentRepo.findAll()).thenReturn(Collections.emptyList());

		assertEquals(HttpStatus.OK, controller.getAllUnapprovedCustomers().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getAllUnapprovedAddNewInvestment().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getAllUnapprovedPolicyRenewalData().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getUnapprovedFlexibleRenewalData().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getUnapprovedDailyPremiumRenewalPMData().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getUnapprovedsavingAccountFundTransferData().getStatusCode());
		assertEquals(HttpStatus.OK, controller.getAllPolicyCodes().getStatusCode());
	}

	@Test
	void regularAndIrregularEmiFilteringAndRejectionWork() {
		LoanPayment reg = new LoanPayment();
		reg.setId(10L);
		reg.setTypeOfLoan("PERSONAL LOAN");
		reg.setRemarks("INSTALLMENT 1");
		reg.setNoOfInst("1");

		LoanPayment irregByRemark = new LoanPayment();
		irregByRemark.setId(11L);
		irregByRemark.setTypeOfLoan("PERSONAL LOAN");
		irregByRemark.setRemarks("IRREGULAR INSTALLMENT 2");
		irregByRemark.setNoOfInst("2");

		LoanPayment disbOnly = new LoanPayment();
		disbOnly.setId(12L);
		disbOnly.setTypeOfLoan("PERSONAL LOAN");
		disbOnly.setRemarks("DISBURSEMENT");

		when(loanPaymentRepo.findAll()).thenReturn(Arrays.asList(reg, irregByRemark, disbOnly));

		List<LoanPayment> regs = service.getRegularEmiPayments();
		List<LoanPayment> irregs = service.getIrregularEmiPayments();

		assertEquals(1, regs.size());
		assertEquals(10L, regs.get(0).getId());
		assertEquals(1, irregs.size());
		assertEquals(11L, irregs.get(0).getId());

		when(loanPaymentRepo.findById(11L)).thenReturn(Optional.of(irregByRemark));
		when(loanPaymentRepo.save(any(LoanPayment.class))).thenAnswer(inv -> inv.getArgument(0));
		Optional<LoanPayment> rejected = service.approveIrregularEmiPayment(11L, false);
		assertTrue(rejected.isPresent());
		assertEquals("REJECTED", rejected.get().getPaymentStatus());
	}

	@Test
	void interBranchApprovalSyncsPairedReceiveEntry() {
		AccountTransaction debitSide = new AccountTransaction();
		debitSide.setId(1L);
		debitSide.setReferenceNo("IBT-999");
		debitSide.setStatus("SUCCESS");

		AccountTransaction creditSide = new AccountTransaction();
		creditSide.setId(2L);
		creditSide.setReferenceNo("IBT-999");
		creditSide.setStatus("SUCCESS");

		when(accountTransactionRepo.findById(1L)).thenReturn(Optional.of(debitSide));
		when(accountTransactionRepo.findByReferenceNo("IBT-999")).thenReturn(Arrays.asList(debitSide, creditSide));
		when(accountTransactionRepo.save(any(AccountTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

		Optional<AccountTransaction> res = service.approveInterBranchCashTransfer(1L, true);
		assertTrue(res.isPresent());
		assertEquals("APPROVED", debitSide.getStatus());
		assertEquals("APPROVED", creditSide.getStatus());
	}

	@Test
	void manualPaymentEntriesCoverBothIncomingAndOutgoingWithoutDuplicateTags() {
		IncomingReceiptEntry inc = new IncomingReceiptEntry();
		inc.setId(5L);
		inc.setDateOfEntry("2026-12-01");
		inc.setRemarks("CASH RECEIPT");

		OutgoingPaymentEntry out = new OutgoingPaymentEntry();
		out.setId(6L);
		out.setDateOfEntry("2026-12-02");
		out.setRemarks("OFFICE RENT | APPROVED");

		when(incomingReceiptRepo.findAll()).thenReturn(Collections.singletonList(inc));
		when(outgoingPaymentRepo.findAll()).thenReturn(Collections.singletonList(out));
		when(outgoingPaymentRepo.findById(6L)).thenReturn(Optional.of(out));
		when(outgoingPaymentRepo.save(any(OutgoingPaymentEntry.class))).thenAnswer(inv -> inv.getArgument(0));

		List<Map<String, Object>> all = service.getAllManualPaymentEntries();
		assertEquals(2, all.size());
		assertEquals("OUTGOING PAYMENT", all.get(0).get("entryType"));
		assertEquals("APPROVED", all.get(0).get("status"));

		Optional<Map<String, Object>> updated = service.approveManualPaymentEntryByType(6L, false, "OUTGOING PAYMENT");
		assertTrue(updated.isPresent());
		assertEquals("OFFICE RENT | REJECTED", updated.get().get("remarks"));
		assertEquals("REJECTED", updated.get().get("status"));
	}

	@Test
	void maturityRequestsSupportBothPartialAndFullWithUpdates() {
		partialMaturityPayment pm = new partialMaturityPayment();
		pm.setId(21L);
		pm.setPolicyCode("RD001");
		pm.setSysPayable("10000");

		FullMaturity fm = new FullMaturity();
		fm.setId(22L);
		fm.setPolicyCode("FD001");
		fm.setSysPayable("25000");

		when(partialMaturitypaymentRepo.findAll()).thenReturn(Collections.singletonList(pm));
		when(fullMaturityRepo.findAll()).thenReturn(Collections.singletonList(fm));
		when(fullMaturityRepo.findById(22L)).thenReturn(Optional.of(fm));
		when(fullMaturityRepo.save(any(FullMaturity.class))).thenAnswer(inv -> inv.getArgument(0));

		ResponseEntity<ApiResponse<List<Map<String, Object>>>> listResp = controller.getAllMaturityRequests();
		assertEquals(HttpStatus.OK, listResp.getStatusCode());
		assertEquals(2, listResp.getBody().getData().size());

		ResponseEntity<ApiResponse<Map<String, Object>>> approveResp = controller.approveMaturityRequest(
				22L, true, "FULL MATURITY", "500.00", "24500.00", "MAIN BRANCH", LocalDate.now().toString(), "CLEARED");
		assertEquals(HttpStatus.OK, approveResp.getStatusCode());
		assertTrue(fm.isApproveStatus());
		assertEquals("24500.00", fm.getNetPayable());
		assertEquals("CLEARED", fm.getPayComment());
	}
}
