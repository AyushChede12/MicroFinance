package com.microfinance.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.microfinance.dto.ApiResponse;
import com.microfinance.dto.CustomerDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.model.addCustomer;
import com.microfinance.model.addCustomerKYC;
import com.microfinance.model.states;
import com.microfinance.repository.CustomerRepo;
import com.microfinance.service.CustomerManagementService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/customermanagement")
public class CustomerManagementController {
	@Autowired
	CustomerManagementService customerService;

	@Autowired
	CustomerRepo customerRepo;

	@Autowired
	private com.microfinance.service.CustomerBalanceService customerBalanceService;

	@PostMapping("/saveOrUpdateCustomer")
	public ResponseEntity<ApiResponse<addCustomer>> saveOrUpdateCustomer(
			@RequestParam(value = "customerData", required = false) String customerDataJson,
			@ModelAttribute CustomerDto clientMasterDto,
			@RequestParam(value = "customerPhoto", required = false) MultipartFile customerPhoto,
			@RequestParam(value = "customerSignature", required = false) MultipartFile customerSignature,
			@RequestParam(value = "customerDriving", required = false) MultipartFile customerDriving,
			@RequestParam(value = "customerVoter", required = false) MultipartFile customerVoter,
			@RequestParam(value = "nomineAadhar", required = false) MultipartFile nomineAadhar,
			@RequestParam(value = "nomineSignature", required = false) MultipartFile nomineSignature,
			@RequestParam(value = "newlyAddedImage", required = false) MultipartFile newlyAddedImage)

	{

		try {
			CustomerDto dtoToUse = clientMasterDto;
			if (customerDataJson != null && !customerDataJson.trim().isEmpty()) {
				ObjectMapper mapper = new ObjectMapper();
				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
				dtoToUse = mapper.readValue(customerDataJson, CustomerDto.class);
			}

			ApiResponse<addCustomer> response = customerService.saveOrUpdateCustomer(dtoToUse, customerPhoto,
					customerSignature, customerDriving, customerVoter, nomineAadhar, nomineSignature, newlyAddedImage);
			return new ResponseEntity<>(response, response.getStatus());

		} catch (Exception e) {
			e.printStackTrace(); // Log to console
			Throwable root = e;
			while (root.getCause() != null && root.getCause() != root) {
				root = root.getCause();
			}
			String msg = root.getMessage() != null ? root.getMessage() : e.getMessage();
			return new ResponseEntity<>(
					ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR SAVING CUSTOMER: " + msg),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/getAllCustomer") // Niraj
	public ResponseEntity<ApiResponse<List<addCustomer>>> getAllCustomer() {

		List<addCustomer> list = customerService.getAllCustomer();

		return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK, "CUSTOMER DATA FETCHED SUCCESSFULLY", list));
	}

	@GetMapping("/getNextCustomerDetails")
	public ResponseEntity<ApiResponse<Map<String, String>>> getNextCustomerDetails() {
		Map<String, String> data = new HashMap<>();
		data.put("memberCode", customerService.generateNextMemberCode());
		data.put("accountNumber", customerService.generateNextAccountNumber());
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "NEXT CODES GENERATED SUCCESSFULLY", data));
	}

	@GetMapping("/getCustomerBalance")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomerBalance(
			@RequestParam(value = "accountNumber", required = false) String accountNumber,
			@RequestParam(value = "memberCode", required = false) String memberCode) {
		String identifier = (accountNumber != null && !accountNumber.trim().isEmpty()) ? accountNumber : memberCode;
		Double balance = customerBalanceService != null ? customerBalanceService.getCustomerBalance(identifier) : 0.0;
		Map<String, Object> data = new HashMap<>();
		data.put("identifier", identifier);
		data.put("customerbalance", balance);
		return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "CUSTOMER BALANCE FETCHED SUCCESSFULLY", data));
	}

	// get Data by MemberCode
	@PostMapping("/fetchBySelectedCustomer")
	public List<addCustomer> fetchBySelectedMember(@RequestBody addCustomer customer) {
		List<addCustomer> list = customerService.fetchBySelectedMember(customer.getMemberCode());
		return list;
	}

	// Add Member Kyc //

	/*
	 * @PostMapping("/saveOrUpdateCustomerKYC") public
	 * ResponseEntity<ApiResponse<addCustomerKYC>> saveOrUpdateCustomerKYC(
	 *
	 * @ModelAttribute addCustomerKYC kyc,
	 *
	 * @RequestParam(value = "customerPhoto", required = false) MultipartFile
	 * customerPhoto,
	 *
	 * @RequestParam(value = "customerSignature", required = false) MultipartFile
	 * customerSignature,
	 *
	 * @RequestParam(value = "aadharFrontPhoto", required = false) MultipartFile
	 * aadharFrontPhoto,
	 *
	 * @RequestParam(value = "aadharBackPhoto", required = false) MultipartFile
	 * aadharBackPhoto,
	 *
	 * @RequestParam(value = "panPhoto", required = false) MultipartFile panPhoto) {
	 *
	 * ApiResponse<addCustomerKYC> response =
	 * customerService.saveOrUpdateCustomerKYC( kyc, customerPhoto,
	 * customerSignature, aadharFrontPhoto, aadharBackPhoto, panPhoto);
	 *
	 * return new ResponseEntity<>(response, response.getStatus()); }
	 */

	@PostMapping("/verifyFetchedData")
	public ResponseEntity<Map<String, Object>> verifyFetchedData(@RequestBody Map<String, Object> fetchedData) {
		String customerCode = (String) fetchedData.get("memberCode");

		Map<String, Object> response = new HashMap<>();

		// Fetch customer by code
		Optional<addCustomer> optionalCustomer = customerRepo.findByMemberCode(customerCode);

		if (!optionalCustomer.isPresent()) {
			response.put("isVerified", false);
			response.put("message", "CUSTOMER NOT FOUND!");
			return ResponseEntity.ok(response);
		}

		addCustomer customer = optionalCustomer.get();

		if (customer.isVerified()) {
			response.put("isVerified", true);
			response.put("message", "THIS CUSTOMER IS ALREADY VERIFIED!");
			return ResponseEntity.ok(response);
		}

		// Required fields to validate
		String[] requiredFields = { "memberCode", "customerName", "contactNo", "signupDate", "aadharNo", "pan",
				"voterNo", "drivingLicenceNo" };

		boolean isVerified = true;
		StringBuilder missingFields = new StringBuilder();

		for (String field : requiredFields) {
			Object value = fetchedData.get(field);
			if (value == null || value.toString().trim().isEmpty()) {
				isVerified = false;
				missingFields.append(field).append(", ");
			}
		}

		if (!isVerified) {
			response.put("isVerified", false);
			response.put("message", "VERIFICATION FAILED. MISSING FIELDS: " + missingFields.toString());
		} else {
			customer.setVerified(true);
			customerRepo.save(customer);

			response.put("isVerified", true);
			response.put("message", "VERIFICATION SUCCESSFUL!");
		}

		return ResponseEntity.ok(response);
	}

	@GetMapping("/approved")
	public ResponseEntity<ApiResponse<List<addCustomer>>> getApprovedCustomers() {
		List<addCustomer> customers = customerService.getApprovedCustomers();

		ApiResponse<List<addCustomer>> response = ApiResponse.success(HttpStatus.OK,
				"APPROVED CUSTOMERS FETCHED SUCCESSFULLY.", customers);

		return ResponseEntity.ok(response);
	}

	// DYNAMIC MULTIPLE IMAGES UPLOAD
	@PostMapping(value = "/upload/{customerId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> uploadCustomerImage(@PathVariable Long customerId, @RequestParam String fieldName,
			@RequestParam MultipartFile file) {
		try {
			return ResponseEntity.ok(customerService.saveOrUpdateCustomerImage(customerId, fieldName, file));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("UPLOAD FAILED: " + e.getMessage());
		}
	}

	// GET ALL CUSTOMER IMAGES
	@GetMapping("/images/{customerId}")
	public ResponseEntity<?> getCustomerImages(@PathVariable Long customerId) {
		return ResponseEntity.ok(customerService.getCustomerImages(customerId));
	}

	// DELETE CUSTOMER IMAGE
	@PostMapping("/delete/{id}")
	public ResponseEntity<?> deleteCustomerImage(@PathVariable String id) {
		boolean deleted = customerService.deleteCustomerImage(id);
		if (!deleted) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("IMAGE NOT FOUND");
		}
		return ResponseEntity.ok("IMAGE DELETED SUCCESSFULLY");
	}

}