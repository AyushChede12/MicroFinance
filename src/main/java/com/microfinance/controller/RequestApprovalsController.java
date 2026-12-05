package com.microfinance.controller;

import java.security.Policy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.microfinance.dto.ApiResponse;
import com.microfinance.model.AddnewinvestmentPM;
import com.microfinance.model.CreateSavingsAccount;
import com.microfinance.model.DailyPremiumRenewalPM;
import com.microfinance.model.FlexibleRenewal;
import com.microfinance.model.PolicyRenewal;
import com.microfinance.model.TransferShare;
import com.microfinance.model.addCustomer;
import com.microfinance.model.addFinancialConsultant;
import com.microfinance.model.partialMaturityPayment;
import com.microfinance.model.savingAccountFundTransfer;
import com.microfinance.model.AccountTransaction;
import com.microfinance.model.IncomingReceiptEntry;
import com.microfinance.model.LoanPayment;
import com.microfinance.service.RequestApprovalsService;

@RestController
@RequestMapping("/api/requestapproval")
public class RequestApprovalsController {

	@Autowired
	RequestApprovalsService requestApprovalsService;

	// anjali

	@GetMapping("/findAllMemberCode")
	public ApiResponse<List<addCustomer>> findAllMemberCode() {
		List<addCustomer> list = requestApprovalsService.findAllMemberCode();

		if (list != null && !list.isEmpty()) {
			return ApiResponse.success(HttpStatus.OK, "FILTERED CUSTOMERS FETCHED SUCCESSFULLY", list);
		} else {
			return ApiResponse.error(HttpStatus.NOT_FOUND, "NO UNAPPROVED CUSTOMERS FOUND");
		}
	}

	// anjali (30/06/25)
	@PostMapping("/approvedCustomerData")
	public ResponseEntity<ApiResponse<addCustomer>> updateIsApprovedStatus(@RequestParam Long id,
			@RequestParam boolean isApproved) {

		Optional<addCustomer> optionalCustomer = requestApprovalsService.findByIdShowStatus(id);

		if (!optionalCustomer.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "CUSTOMER WITH ID " + id + " NOT FOUND."));
		}

		addCustomer customer = optionalCustomer.get();
		customer.setApproved(isApproved); // ✅ Use a proper setter method
		addCustomer updated = requestApprovalsService.save(customer);

		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "ISAPPROVED STATUS UPDATED FOR ID " + id, updated));
	}

	// anjali (2/07/25)

	@GetMapping("/unapproved")
	public ResponseEntity<ApiResponse<List<addCustomer>>> getAllUnapprovedCustomers() {
		List<addCustomer> list = requestApprovalsService.getUnapprovedCustomers();
		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED CUSTOMERS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED CUSTOMERS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// Janvi : get Unapproved Savings Data 01/07/2025
	@PostMapping("/getUnapprovedSavingTransaction")
	public ResponseEntity<ApiResponse<List<CreateSavingsAccount>>> getUnapprovedSavingTransaction() {
		List<CreateSavingsAccount> list = requestApprovalsService.getUnapprovedSavingTransaction();
		ApiResponse<List<CreateSavingsAccount>> response = ApiResponse.success(HttpStatus.OK,
				"UNAPPROVED SAVING TRANSACTION FETCHED SUCCESSFULLY", list);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// janvi: Approved Financial Consultant 30/06/2025
	@PostMapping("/approvedSavingTransactionData")
	public ResponseEntity<ApiResponse<CreateSavingsAccount>> updateSavingIsApprovedStatus(@RequestParam Long id,
			@RequestParam boolean isApproved) {

		Optional<CreateSavingsAccount> optionalCustomer = requestApprovalsService.SavingTransactionById(id);

		if (!optionalCustomer.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "CUSTOMER WITH ID " + id + " NOT FOUND."));
		}

		CreateSavingsAccount customer = optionalCustomer.get();
		customer.setApproved(isApproved); // ✅ Use a proper setter method
		CreateSavingsAccount updated = requestApprovalsService.save(customer);

		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "ISAPPROVED STATUS UPDATED FOR ID " + id, updated));
	}

	// anjali :unapprove data AddNewInvestment 14/07/2025

	@GetMapping("/unapprovedAddNewInvestment")
	public ResponseEntity<ApiResponse<List<AddnewinvestmentPM>>> getAllUnapprovedAddNewInvestment() {
		List<AddnewinvestmentPM> list = requestApprovalsService.getAllUnapprovedAddNewInvestment();

		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED INVESTMENTS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// anjali:: approve add invetment data 14/07/25

	@PostMapping("/approveInvestmentData")
	public ResponseEntity<ApiResponse<AddnewinvestmentPM>> updateIsApprovedStatusInvestment(@RequestParam("id") Long id,
			@RequestParam("isApproved") boolean isApproved) {

		Optional<AddnewinvestmentPM> optionalInvestment = requestApprovalsService.findByIdShowStatusInvestment(id);

		if (!optionalInvestment.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "INVESTMENT WITH ID " + id + " NOT FOUND."));
		}

		AddnewinvestmentPM investment = optionalInvestment.get();
		investment.setApproved(isApproved);

		AddnewinvestmentPM updatedInvestment = requestApprovalsService.save(investment);

		return ResponseEntity
				.ok(ApiResponse.success(HttpStatus.OK, "APPROVAL STATUS UPDATED FOR ID " + id, updatedInvestment));
	}

	// ANJALI (16/7/25)
	// get policy renewal data
	@GetMapping("/getUnapprovedPolicyRenewals")
	public ResponseEntity<ApiResponse<List<PolicyRenewal>>> getAllUnapprovedPolicyRenewalData() {
		List<PolicyRenewal> list = requestApprovalsService.getAllUnapprovedPolicyRenewalData();

		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED INVESTMENTS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// anjali (16/7/25)
	// approve RD data from approve renewql
	@PostMapping("/approveRDFromPolicyRenewal")
	public ResponseEntity<ApiResponse<PolicyRenewal>> approveRDFromPolicyRenewal(@RequestParam("id") Long id,
			@RequestParam("isApproved") boolean isApproved) {

		Optional<PolicyRenewal> optionalInvestment = requestApprovalsService.approveRDFromPolicyRenewal(id);

		if (!optionalInvestment.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "INVESTMENT WITH ID " + id + " NOT FOUND."));
		}

		PolicyRenewal Renewal = optionalInvestment.get();
		Renewal.setApproved(isApproved);

		PolicyRenewal updatedInvestment = requestApprovalsService.saveRenewal(Renewal);

		return ResponseEntity
				.ok(ApiResponse.success(HttpStatus.OK, "APPROVAL STATUS UPDATED FOR ID " + id, updatedInvestment));
	}

	// anjali (17/7/25)
	// get flexible renewal data
	@GetMapping("/getAllUnapproveFlexibleRenewals")
	public ResponseEntity<ApiResponse<List<FlexibleRenewal>>> getUnapprovedFlexibleRenewalData() {
		List<FlexibleRenewal> list = requestApprovalsService.getUnapprovedFlexibleRenewalData();

		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED INVESTMENTS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// anjali (16/7/25)
	// approve FD data from flexible renewql

	@PostMapping("/approveFDFromFlexibleRenewal")
	public ResponseEntity<ApiResponse<FlexibleRenewal>> approveFDFromFlexibleRenewalInApproval(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {

		Optional<FlexibleRenewal> optionalRenewal = requestApprovalsService.approveFDFromFlexibleRenewalInApproval(id);

		if (!optionalRenewal.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "FLEXIBLE RENEWAL WITH ID " + id + " NOT FOUND."));
		}

		FlexibleRenewal renewals = optionalRenewal.get();
		renewals.setApproved(isApproved);

		FlexibleRenewal updatedRenewal = requestApprovalsService.saveRenewal(renewals);

		return ResponseEntity
				.ok(ApiResponse.success(HttpStatus.OK, "APPROVAL STATUS UPDATED FOR ID " + id, updatedRenewal));
	}

	// anjali (17/7/25)
	// get DailyPremiumRenewalPM data
	@GetMapping("/getUnapprovedDailyPremiumRenewalPM")
	public ResponseEntity<ApiResponse<List<DailyPremiumRenewalPM>>> getUnapprovedDailyPremiumRenewalPMData() {
		List<DailyPremiumRenewalPM> list = requestApprovalsService.getUnapprovedDailyPremiumRenewalPMData();

		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED INVESTMENTS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// anjali (16/7/25)
	// approve DD data from DailyPremiumRenewalPM

	@PostMapping("/approveDDFromDailyPremiumRenewalPM")
	public ResponseEntity<ApiResponse<DailyPremiumRenewalPM>> approveDDFromDailyPremiumRenewalPMData(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {

		Optional<DailyPremiumRenewalPM> optionalRenewal = requestApprovalsService
				.approveDDFromDailyPremiumRenewalPMData(id);

		if (!optionalRenewal.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "FLEXIBLE RENEWAL WITH ID " + id + " NOT FOUND."));
		}

		DailyPremiumRenewalPM DailyRenewal = optionalRenewal.get();
		DailyRenewal.setApproved(isApproved);

		DailyPremiumRenewalPM updatedRenewal = requestApprovalsService.saveRenewal(DailyRenewal);

		return ResponseEntity
				.ok(ApiResponse.success(HttpStatus.OK, "APPROVAL STATUS UPDATED FOR ID " + id, updatedRenewal));
	}

	// anjali (21/7/25)
	// get savingAccountFundTransfer data
	@GetMapping("/getUnapprovedsavingAccountFundTransfer")
	public ResponseEntity<ApiResponse<List<savingAccountFundTransfer>>> getUnapprovedsavingAccountFundTransferData() {
		List<savingAccountFundTransfer> list = requestApprovalsService.getUnapprovedsavingAccountFundTransferData();

		if (list != null && !list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED TRANSFERS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// anjali (21/7/25)
	// approve Saving Account transfer

	@PostMapping("/approvesavingAccountFundTransfer")
	public ResponseEntity<ApiResponse<savingAccountFundTransfer>> approveSavingAccountFundTransfer(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {

		Optional<savingAccountFundTransfer> optionalTransfer = requestApprovalsService
				.approvesavingAccountFundTransferData(id);

		if (!optionalTransfer.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "FUND TRANSFER WITH ID " + id + " NOT FOUND."));
		}

		savingAccountFundTransfer transfer = optionalTransfer.get();
		transfer.setApproved(isApproved);

		savingAccountFundTransfer updated = requestApprovalsService.saveAccount(transfer);

		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UPDATED SUCCESSFULLY", updated));
	}

	// ANJALI (23/7/25)
	// get Transfer Share data
	@GetMapping("/getUnapprovedTransferShare")
	public ResponseEntity<ApiResponse<List<TransferShare>>> getUnapprovedTransferShareData() {
		List<TransferShare> list = requestApprovalsService.getUnapprovedTransferShareData();

		if (!list.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UNAPPROVED INVESTMENTS FETCHED", list));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO UNAPPROVED INVESTMENTS FOUND",
					java.util.Collections.emptyList()));
		}
	}

	// ANJALI (23/7/25)
	// approve share Transaction Data
	@PostMapping("/approveShareTransaction")
	public ResponseEntity<ApiResponse<TransferShare>> approveShareTransactionData(@RequestParam("id") Long id,
			@RequestParam("isApproved") boolean isApproved) {

		Optional<TransferShare> optionalTransfer = requestApprovalsService.approveShareTransactionData(id);

		if (!optionalTransfer.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "FUND TRANSFER WITH ID " + id + " NOT FOUND."));
		}

		TransferShare share = optionalTransfer.get();
		share.setApproved(isApproved);

		TransferShare updated = requestApprovalsService.saveTransferShare(share);

		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UPDATED SUCCESSFULLY", updated));
	}

	// anjali on (26/7/25)
	// get all policy code
	@GetMapping("/getAllPolicyCodes")
	public ResponseEntity<ApiResponse<List<partialMaturityPayment>>> getAllPolicyCodes() {
		List<partialMaturityPayment> policyCodes = requestApprovalsService.getAllPolicyCodes();

		if (policyCodes != null && !policyCodes.isEmpty()) {
			return ResponseEntity
					.ok(ApiResponse.success(HttpStatus.OK, "POLICY CODES FETCHED SUCCESSFULLY", policyCodes));
		} else {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NO POLICY CODES FOUND",
					java.util.Collections.emptyList()));
		}
	}

	@GetMapping("/getAllMaturityRequests")
	public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllMaturityRequests() {
		List<Map<String, Object>> list = requestApprovalsService.getAllMaturityRequests();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "MATURITY REQUESTS FETCHED SUCCESSFULLY", list));
	}

	@GetMapping("/getMaturityRequestDetails")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getMaturityRequestDetails(
			@RequestParam String policyCode,
			@RequestParam(required = false) String maturityType) {
		Map<String, Object> data = requestApprovalsService.getMaturityRequestDetails(policyCode, maturityType);
		if (data != null) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "DETAILS FOUND", data));
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ApiResponse.error(HttpStatus.NOT_FOUND, "NO DATA FOUND FOR POLICY CODE"));
	}

	@PostMapping("/approveMaturityRequest")
	public ResponseEntity<ApiResponse<Map<String, Object>>> approveMaturityRequest(
			@RequestParam("id") Long id,
			@RequestParam("approveStatus") boolean approveStatus,
			@RequestParam(value = "maturityType", required = false) String maturityType,
			@RequestParam(value = "deduction", required = false) String deduction,
			@RequestParam(value = "netPayable", required = false) String netPayable,
			@RequestParam(value = "approveBranch", required = false) String approveBranch,
			@RequestParam(value = "approveDate", required = false) String approveDate,
			@RequestParam(value = "approveComments", required = false) String approveComments) {
		Optional<Map<String, Object>> opt = requestApprovalsService.approveMaturityRequest(
				id, approveStatus, maturityType, deduction, netPayable, approveBranch, approveDate, approveComments);
		if (!opt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "MATURITY RECORD WITH ID " + id + " NOT FOUND."));
		}
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "MATURITY APPROVAL UPDATED SUCCESSFULLY", opt.get()));
	}

	// anjali on (26/7/25)
	// find all partialMaturitydata
	@GetMapping("/getDetailsByPolicyCode")
	public ResponseEntity<ApiResponse<partialMaturityPayment>> getDetailsByPolicyCode(@RequestParam String policyCode) {
		partialMaturityPayment data = requestApprovalsService.findByPolicyCode(policyCode);

		if (data != null) {
			return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "DETAILS FOUND", data));
		} else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "NO DATA FOUND FOR POLICY CODE"));
		}
	}

	// ANJALI (28/7/25)
	// approve Maturity Application
	@PostMapping("/approveMaturityApplication1")
	public ResponseEntity<ApiResponse<partialMaturityPayment>> approveMaturityApplication(@RequestParam("id") Long id,
			@RequestParam("approveStatus") boolean approveStatus) {

		Optional<partialMaturityPayment> optionalTransfer = requestApprovalsService.approveMaturityApplication(id);

		if (!optionalTransfer.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "FUND TRANSFER WITH ID " + id + " NOT FOUND."));
		}

		partialMaturityPayment maturity = optionalTransfer.get();
		maturity.setApproveStatus(approveStatus);

		partialMaturityPayment updated = requestApprovalsService.saveMaturity(maturity);

		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "UPDATED SUCCESSFULLY", updated));
	}

//		     @GetMapping("/approved")
//		     public Map<String, Object> getApprovedCustomers() {
//		         List<addCustomer> list = requestApprovalsService.getApprovedCustomers();
//
//		         Map<String, Object> response = new HashMap<>();
//		         response.put("success", true);
//		         response.put("data", list);
//
//		         return response;
//		     }

	// Inter-Branch Cash Transfer Approvals
	@GetMapping("/getUnapprovedInterBranchTransfers")
	public ResponseEntity<ApiResponse<List<AccountTransaction>>> getUnapprovedInterBranchTransfers() {
		List<AccountTransaction> list = requestApprovalsService.getInterBranchCashTransfers();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "INTER BRANCH TRANSFERS FETCHED SUCCESSFULLY", list));
	}

	@PostMapping("/approveInterBranchTransfer")
	public ResponseEntity<ApiResponse<AccountTransaction>> approveInterBranchTransfer(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {
		Optional<AccountTransaction> opt = requestApprovalsService.approveInterBranchCashTransfer(id, isApproved);
		if (!opt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "TRANSACTION NOT FOUND"));
		}
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "TRANSACTION APPROVAL UPDATED SUCCESSFULLY", opt.get()));
	}

	// Regular EMI Payments Approvals
	@GetMapping("/getUnapprovedRegularEmiPayments")
	public ResponseEntity<ApiResponse<List<LoanPayment>>> getUnapprovedRegularEmiPayments() {
		List<LoanPayment> list = requestApprovalsService.getRegularEmiPayments();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "REGULAR EMI PAYMENTS FETCHED SUCCESSFULLY", list));
	}

	@PostMapping("/approveRegularEmiPayment")
	public ResponseEntity<ApiResponse<LoanPayment>> approveRegularEmiPayment(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {
		Optional<LoanPayment> opt = requestApprovalsService.approveRegularEmiPayment(id, isApproved);
		if (!opt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "PAYMENT RECORD NOT FOUND"));
		}
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "EMI PAYMENT APPROVAL UPDATED SUCCESSFULLY", opt.get()));
	}

	// Irregular EMI Payments Approvals
	@GetMapping("/getUnapprovedIrregularEmiPayments")
	public ResponseEntity<ApiResponse<List<LoanPayment>>> getUnapprovedIrregularEmiPayments() {
		List<LoanPayment> list = requestApprovalsService.getIrregularEmiPayments();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "IRREGULAR EMI PAYMENTS FETCHED SUCCESSFULLY", list));
	}

	@PostMapping("/approveIrregularEmiPayment")
	public ResponseEntity<ApiResponse<LoanPayment>> approveIrregularEmiPayment(
			@RequestParam("id") Long id, @RequestParam("isApproved") boolean isApproved) {
		Optional<LoanPayment> opt = requestApprovalsService.approveIrregularEmiPayment(id, isApproved);
		if (!opt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "PAYMENT RECORD NOT FOUND"));
		}
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "EMI PAYMENT APPROVAL UPDATED SUCCESSFULLY", opt.get()));
	}

	// Manual Payment Entries Approvals
	@GetMapping("/getUnapprovedManualPaymentEntries")
	public ResponseEntity<ApiResponse<List<IncomingReceiptEntry>>> getUnapprovedManualPaymentEntries() {
		List<IncomingReceiptEntry> list = requestApprovalsService.getManualPaymentEntries();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "MANUAL PAYMENT ENTRIES FETCHED SUCCESSFULLY", list));
	}

	@GetMapping("/getAllManualPaymentEntries")
	public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllManualPaymentEntries() {
		List<Map<String, Object>> list = requestApprovalsService.getAllManualPaymentEntries();
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "ALL MANUAL PAYMENT ENTRIES FETCHED SUCCESSFULLY", list));
	}

	@PostMapping("/approveManualPaymentEntry")
	public ResponseEntity<ApiResponse<Map<String, Object>>> approveManualPaymentEntry(
			@RequestParam("id") Long id,
			@RequestParam("isApproved") boolean isApproved,
			@RequestParam(value = "entryType", required = false) String entryType) {
		Optional<Map<String, Object>> opt = requestApprovalsService.approveManualPaymentEntryByType(id, isApproved, entryType);
		if (!opt.isPresent()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ApiResponse.error(HttpStatus.NOT_FOUND, "MANUAL PAYMENT ENTRY NOT FOUND"));
		}
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "MANUAL PAYMENT ENTRY APPROVAL UPDATED SUCCESSFULLY", opt.get()));
	}
}
