package com.microfinance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.controller.CustomerManagementController;
import com.microfinance.controller.CustomerSavingsController;
import com.microfinance.dto.ApiResponse;
import com.microfinance.dto.CustomerDto;
import com.microfinance.model.AccountTransaction;
import com.microfinance.model.CreateSavingsAccount;
import com.microfinance.model.SavingAccountActivity;
import com.microfinance.model.addCustomer;
import com.microfinance.model.savingAccountFundTransfer;
import com.microfinance.repository.AccountTransactionRepo;
import com.microfinance.repository.CreateSavingAccountRepo;
import com.microfinance.repository.CustomerRepo;
import com.microfinance.repository.SavingAccountActivityRepo;
import com.microfinance.repository.SavingAccountFundTransferRepo;
import com.microfinance.service.AccountManagementService;
import com.microfinance.service.CustomerBalanceService;
import com.microfinance.service.CustomerSavingsService;
import com.microfinance.service.DataCorrectionService;

@SpringBootTest
public class AddCustomerBalanceTest {

	@Autowired
	private CustomerManagementController customerController;

	@Autowired
	private CustomerSavingsController customerSavingsController;

	@Autowired
	private CustomerSavingsService customerSavingsService;

	@Autowired
	private AccountManagementService accountManagementService;

	@Autowired
	private DataCorrectionService dataCorrectionService;

	@Autowired
	private CustomerBalanceService customerBalanceService;

	@Autowired
	private CustomerRepo customerRepo;

	@Autowired
	private CreateSavingAccountRepo createSavingAccountRepo;

	@Autowired
	private AccountTransactionRepo accountTransactionRepo;

	@Autowired
	private SavingAccountActivityRepo savingAccountActivityRepo;

	@Autowired
	private SavingAccountFundTransferRepo savingAccountFundTransferRepo;

	private void deleteTestCustomerArtifacts(Long customerId, String accountNumber) {
		if (accountNumber != null && !accountNumber.trim().isEmpty()) {
			List<SavingAccountActivity> acts = savingAccountActivityRepo.findAllByAccountNumber(accountNumber);
			if (acts != null && !acts.isEmpty()) {
				savingAccountActivityRepo.deleteAll(acts);
			}
			List<savingAccountFundTransfer> ftsDr = savingAccountFundTransferRepo.findByDebitAccountNumber(accountNumber);
			if (ftsDr != null && !ftsDr.isEmpty()) {
				savingAccountFundTransferRepo.deleteAll(ftsDr);
			}
			List<savingAccountFundTransfer> ftsCr = savingAccountFundTransferRepo.findByCreditAccountNumber(accountNumber);
			if (ftsCr != null && !ftsCr.isEmpty()) {
				savingAccountFundTransferRepo.deleteAll(ftsCr);
			}
			List<AccountTransaction> txns = accountTransactionRepo.findByAccountNumberOrderByIdAsc(accountNumber);
			if (txns != null && !txns.isEmpty()) {
				accountTransactionRepo.deleteAll(txns);
			}
			createSavingAccountRepo.findByAccountNumber(accountNumber).ifPresent(createSavingAccountRepo::delete);
		}
		if (customerId != null) {
			customerRepo.findById(customerId).ifPresent(customerRepo::delete);
		}
	}

	private CustomerDto buildTestDto(String suffix, double openingBal, String memberFees) {
		CustomerDto dto = new CustomerDto();
		dto.setAuthenticateFor("aadhar");
		dto.setSignupDate("2026-12-01");
		dto.setFirstName("TEST");
		dto.setMiddleName("BAL");
		dto.setLastName(suffix);
		dto.setCustomerName("TEST BAL " + suffix);
		dto.setDob("1995-05-10");
		dto.setRelationToApplicant("FATHER");
		dto.setCustomerGender("MALE");
		dto.setCustomerAddress("NAGPUR");
		dto.setState("MAHARASHTRA");
		dto.setDistrict("NAGPUR");
		dto.setPinCode("440024");
		dto.setBranchName("NANDANVAN");
		dto.setAadharNo("999988887777");
		dto.setContactNo("9876543210");
		dto.setAccountType("SAVING");
		dto.setAccountCode("107");
		dto.setPaymentBy("CASH");
		dto.setOpeningBalance(openingBal);
		dto.setMemberFees(memberFees);
		dto.setBuildingFund("50");
		dto.setAdminCharge("25");
		dto.setDocumentCharge("25");
		dto.setEntryFee("50");
		dto.setOtherCharge("ADARSH UPAVIDHI");
		return dto;
	}

	@Test
	public void testEndToEndCustomerBalanceAcrossTransactions() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		Long cust1Id = null, cust2Id = null;
		String acc1 = null, acc2 = null;

		try {
			// 1. Create Customer 1: OpeningBalance=1000, Charges=250 -> 1250
			CustomerDto dto1 = buildTestDto("ONE", 1000.0, "100");
			addCustomer saved1 = customerController
					.saveOrUpdateCustomer(mapper.writeValueAsString(dto1), new CustomerDto(), null, null, null, null, null, null, null)
					.getBody().getData();
			cust1Id = saved1.getId();
			acc1 = saved1.getAccountNumber();

			assertEquals(1000.0, customerRepo.findById(cust1Id).get().getOpeningBalance(), 0.001);
			assertEquals(1250.0, customerRepo.findById(cust1Id).get().getCustomerbalance(), 0.001);
			assertEquals("1250.00", createSavingAccountRepo.findByAccountNumber(acc1).get().getBalance());

			// Approve accounts for fund transfer checks
			CreateSavingsAccount sa1 = createSavingAccountRepo.findByAccountNumber(acc1).get();
			sa1.setApproved(true);
			createSavingAccountRepo.save(sa1);

			// Create Customer 2: OpeningBalance=500, Charges=150 (0 memberFees + 50+25+25+50) -> 650
			CustomerDto dto2 = buildTestDto("TWO", 500.0, "0");
			addCustomer saved2 = customerController
					.saveOrUpdateCustomer(mapper.writeValueAsString(dto2), new CustomerDto(), null, null, null, null, null, null, null)
					.getBody().getData();
			cust2Id = saved2.getId();
			acc2 = saved2.getAccountNumber();
			CreateSavingsAccount sa2 = createSavingAccountRepo.findByAccountNumber(acc2).get();
			sa2.setApproved(true);
			createSavingAccountRepo.save(sa2);
			assertEquals(650.0, customerRepo.findById(cust2Id).get().getCustomerbalance(), 0.001);

			// 2. Deposit +500 via SavingAccountActivity -> 1250 + 500 = 1750
			SavingAccountActivity depAct = new SavingAccountActivity();
			depAct.setAccountNumber(acc1);
			depAct.setCustomerCode(saved1.getMemberCode());
			depAct.setCustomerName(saved1.getCustomerName());
			depAct.setSelectBranchName("NANDANVAN");
			depAct.setTransactionType("DEPOSIT");
			depAct.setTransactionAmount("500");
			depAct.setPayBy("CASH");
			depAct.setTransactionDate("2026-12-01");
			SavingAccountActivity savedDepAct = customerSavingsService.saveSavingAccountActivityData(depAct);
			assertEquals(1750.0, customerBalanceService.getCustomerBalance(acc1), 0.001);

			// 3. Withdraw -200 via SavingAccountActivity -> 1750 - 200 = 1550
			SavingAccountActivity wdAct = new SavingAccountActivity();
			wdAct.setAccountNumber(acc1);
			wdAct.setCustomerCode(saved1.getMemberCode());
			wdAct.setCustomerName(saved1.getCustomerName());
			wdAct.setSelectBranchName("NANDANVAN");
			wdAct.setTransactionType("WITHDRAWAL");
			wdAct.setTransactionAmount("200");
			wdAct.setPayBy("CASH");
			wdAct.setTransactionDate("2026-12-01");
			customerSavingsService.saveSavingAccountActivityData(wdAct);
			assertEquals(1550.0, customerBalanceService.getCustomerBalance(acc1), 0.001);

			// 4. Cash Deposit +100 via AccountManagementService.depositAmount -> 1550 + 100 = 1650
			accountManagementService.depositAmount(acc1, 100.0);
			assertEquals(1650.0, customerBalanceService.getCustomerBalance(acc1), 0.001);

			// 5. Fund Transfer 300 from Customer 1 -> Customer 2 (no double debit/credit!)
			savingAccountFundTransfer ft = new savingAccountFundTransfer();
			ft.setDebitAccountNumber(acc1);
			ft.setCreditAccountNumber(acc2);
			ft.setAmount("300");
			ft.setTransferDate("2026-12-01");
			ft.setComment("TEST TRANSFER");
			ResponseEntity<?> ftResp = customerSavingsController.transferAmount(ft);
			assertEquals(201, ftResp.getStatusCodeValue());
			assertEquals(1350.0, customerRepo.findById(cust1Id).get().getCustomerbalance(), 0.001);
			assertEquals(950.0, customerRepo.findById(cust2Id).get().getCustomerbalance(), 0.001);

			// 6. Delete deposit activity (+500) in DataCorrectionService -> recalculates activities
			// Note: registration activities (1250) - wd(200) - ft(300) = 750.00
			assertTrue(dataCorrectionService.deleteSavingTransaction(savedDepAct.getId()));
			assertEquals(750.0, customerRepo.findById(cust1Id).get().getCustomerbalance(), 0.001);

		} finally {
			deleteTestCustomerArtifacts(cust1Id, acc1);
			deleteTestCustomerArtifacts(cust2Id, acc2);
		}
	}
}
