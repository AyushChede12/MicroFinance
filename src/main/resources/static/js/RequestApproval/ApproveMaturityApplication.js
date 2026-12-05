$(document).ready(function() {
    loadPolicyCodes();

    function loadPolicyCodes() {
        $.ajax({
            url: "api/requestapproval/getAllMaturityRequests",
            type: "GET",
            success: function(response) {
                if (response.status === "OK" && Array.isArray(response.data) && response.data.length > 0) {
                    $('#policyCode').empty().append('<option value="">SELECT POLICY CODE</option>');
                    response.data.forEach(function(item) {
                        if (item.policyCode) {
                            const statusLabel = item.approveStatus ? 'APPROVED' : 'PENDING';
                            const typeLabel = item.maturityType || 'PARTIAL MATURITY';
                            $('#policyCode').append(
                                `<option value="${item.policyCode}" data-type="${typeLabel}">${item.policyCode.toUpperCase()} (${typeLabel} - ${statusLabel})</option>`
                            );
                        }
                    });
                } else {
                    $('#policyCode').empty().append('<option value="">NO POLICY CODES FOUND</option>');
                }
            },
            error: function(xhr) {
                console.error("ERROR LOADING POLICY CODES:", xhr.responseJSON?.message || "Unknown error");
            }
        });
    }

    function recalculateNetPayable() {
        const sysPay = parseFloat($('#SysPayable').val()) || 0;
        const ded = parseFloat($('#deduction').val()) || 0;
        const adj = parseFloat($('#Adjustment').val()) || 0;
        const net = Math.max(0, sysPay - ded + adj);
        $('#netPayable').val(net.toFixed(2));
    }

    $('#deduction, #Adjustment').on('input change', recalculateNetPayable);

    // On FIND button click
    $('#saveBtn, #findBtn').click(function(e) {
        e.preventDefault();

        const $selectedOpt = $('#policyCode option:selected');
        const selectedPolicyCode = $('#policyCode').val();
        const maturityType = $selectedOpt.data('type') || '';
        if (!selectedPolicyCode) {
            alert('PLEASE SELECT A POLICY CODE.');
            return;
        }

        $.ajax({
            url: 'api/requestapproval/getMaturityRequestDetails',
            type: 'GET',
            data: { policyCode: selectedPolicyCode, maturityType: maturityType },
            success: function(response) {
                if (response && response.data) {
                    const data = response.data;

                    $('#policyId').val(data.id || '');
                    $('#maturityType').val(data.maturityType || maturityType || 'PARTIAL MATURITY');
                    $('#selectedPolicyCode').val((data.policyCode || selectedPolicyCode).toUpperCase());
                    $('#clientName').val((data.customerName || '').toUpperCase());
                    $('#policyType').val((data.policyName || '').toUpperCase());
                    $('#modeOfOperation').val((data.modeofPayment || data.maturityType || 'CASH').toUpperCase());
                    $('#schemeTerm').val((data.duration || '').toUpperCase());
                    $('#policyDate').val(data.paymentDate || data.closingDate || '');
                    $('#payoffDate').val(data.maturityDate || '');
                    $('#planAmount').val(data.policyAmount || '0.00');
                    $('#maturityAmount').val(data.maturityAmount || '0.00');
                    $('#InstPaid').val(data.amount || '0.00');
                    $('#totalDeposits').val(data.depositAmount || '0.00');
                    $('#SysPayable').val(data.sysPayable || '0.00');
                    $('#deduction').val(data.deduction || '0.00');
                    $('#Adjustment').val(data.adjustment || '0.00');
                    $('#netPayable').val(data.netPayable || data.sysPayable || '0.00');
                    $('#applicationBranch').val((data.branchName || data.approveBranch || '').toUpperCase());
                    $('#ApproveDate').val(data.closingDate || data.paymentDate || new Date().toISOString().split("T")[0]);
                    $('#Branch').val((data.approveBranch || data.branchName || '').toUpperCase());
                    $('#ApproveComments').val((data.payComment || data.comment || 'APPROVED').toUpperCase());
                    $('#ApproveStatus').val(data.approveStatus ? 'APPROVED' : 'PENDING');
                } else {
                    alert('NO DATA FOUND FOR SELECTED POLICY CODE.');
                }
            },
            error: function() {
                alert('SERVER ERROR: COULD NOT FETCH DATA.');
            }
        });
    });

    function submitMaturityDecision(approveStatus) {
        const id = $('#policyId').val();
        if (!id) {
            alert("PLEASE SELECT AND FIND A POLICY CODE FIRST.");
            return;
        }

        $.ajax({
            url: 'api/requestapproval/approveMaturityRequest',
            method: 'POST',
            data: {
                id: id,
                approveStatus: approveStatus,
                maturityType: $('#maturityType').val() || 'PARTIAL MATURITY',
                deduction: $('#deduction').val() || '0.00',
                netPayable: $('#netPayable').val() || '0.00',
                approveBranch: ($('#Branch').val() || '').trim(),
                approveDate: ($('#ApproveDate').val() || '').trim(),
                approveComments: ($('#ApproveComments').val() || '').trim()
            },
            success: function(response) {
                if (response && response.status === "OK") {
                    alert(approveStatus ? "MATURITY APPLICATION APPROVED SUCCESSFULLY!" : "MATURITY APPLICATION REJECTED SUCCESSFULLY!");
                    location.reload();
                } else {
                    alert("OPERATION FAILED.");
                }
            },
            error: function(xhr) {
                alert("ERROR OCCURRED DURING MATURITY APPROVAL.");
                console.error(xhr);
            }
        });
    }

    $('#approvedBtn').click(function(e) {
        e.preventDefault();
        submitMaturityDecision(true);
    });

    $('#rejectBtn').click(function(e) {
        e.preventDefault();
        submitMaturityDecision(false);
    });
});
