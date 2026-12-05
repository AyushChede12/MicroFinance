// APPROVE MANUAL PAYMENT ENTRIES

let allManualPaymentData = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadManualPaymentEntries();

    $('#findBtn, #saveBtn').on('click', function(e) {
        e.preventDefault();
        filterManualPaymentData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allManualPaymentData);
    });

    function submitManualEntryDecision(isApproved) {
        const selectedItems = [];
        $('.approval-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).data('id');
            const entryType = $(this).data('entry-type') || 'INCOMING RECEIPT';
            if (id) {
                selectedItems.push({ id: id, entryType: entryType });
            }
        });

        if (selectedItems.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE MANUAL PAYMENT ENTRY.");
            return;
        }

        const requests = selectedItems.map(function(entry) {
            return $.ajax({
                url: "api/requestapproval/approveManualPaymentEntry",
                type: "POST",
                data: {
                    id: entry.id,
                    isApproved: isApproved,
                    entryType: entry.entryType
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert(isApproved ? "MANUAL PAYMENT ENTRIES APPROVED SUCCESSFULLY!" : "MANUAL PAYMENT ENTRIES REJECTED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR UPDATING MANUAL ENTRIES:", xhr);
                alert("FAILED TO UPDATE SELECTED PAYMENT ENTRIES.");
            });
    }

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        submitManualEntryDecision(true);
    });

    $('#rejectBtn').on('click', function(e) {
        e.preventDefault();
        submitManualEntryDecision(false);
    });

    $(document).on('change', '#selectAll', function() {
        $('.approval-checkbox:not(:disabled)').prop('checked', $(this).prop('checked'));
    });
});

function loadBranchDropdown() {
    $.ajax({
        url: "api/preference/getAllBranchModule",
        type: "GET",
        dataType: "json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                const dropdown = $('#branchName');
                dropdown.empty().append('<option value="">SELECT BRANCH</option>');
                response.data.forEach(function(item) {
                    if (item.branchName) {
                        dropdown.append(`<option value="${item.branchName}">${item.branchName.toUpperCase()}</option>`);
                    }
                });
            }
        },
        error: function(xhr) {
            console.error("FAILED TO LOAD BRANCHES:", xhr);
        }
    });
}

function loadManualPaymentEntries() {
    $.ajax({
        url: "api/requestapproval/getAllManualPaymentEntries",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allManualPaymentData = response.data;
                renderTable(allManualPaymentData);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr) {
            console.error("ERROR LOADING MANUAL ENTRIES:", xhr);
            renderTable([]);
        }
    });
}

function renderTable(data) {
    const tbody = $(".datatable tbody");
    tbody.empty();

    if (!data || data.length === 0) {
        tbody.append(`
            <tr>
                <td colspan="13" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach(function(item, index) {
        const statusUpper = (item.status || (item.remarks && item.remarks.toUpperCase().includes("APPROVED") ? "APPROVED" : (item.remarks && item.remarks.toUpperCase().includes("REJECTED") ? "REJECTED" : "PENDING"))).toUpperCase();
        const isFinalized = statusUpper === "APPROVED" || statusUpper === "REJECTED";
        const entryType = (item.entryType || 'INCOMING RECEIPT').toUpperCase();
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td>
                    <input type="checkbox" class="approval-checkbox" data-id="${item.id}" data-entry-type="${entryType}" ${isFinalized ? 'checked disabled' : ''} />
                </td>
                <td>${index + 1}</td>
                <td>${entryType}</td>
                <td>${(item.voucherID || '-').toUpperCase()}</td>
                <td>${(item.dateOfEntry || '-').toUpperCase()}</td>
                <td>${(item.branchName || '-').toUpperCase()}</td>
                <td>${(item.creditLedger || '-').toUpperCase()}</td>
                <td>${(item.debitLedger || '-').toUpperCase()}</td>
                <td>${(item.transactionAmount || '0.00')}</td>
                <td>${(item.transferMode || '-').toUpperCase()}</td>
                <td>${(item.bankName || '-').toUpperCase()}</td>
                <td>${(item.chequeNo || item.transactionRef || '-').toUpperCase()}</td>
                <td>${(item.remarks || statusUpper).toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function filterManualPaymentData() {
    const selectedBranch = ($('#branchName').val() || '').trim().toUpperCase();
    const fromDateVal = $('#fromDate').val();
    const toDateVal = $('#toDate').val();

    const normalizeDate = function(str) {
        if (!str) return null;
        const s = String(str).trim();
        if (/^\d{4}-\d{2}-\d{2}/.test(s)) return s.substring(0, 10);
        const m = s.match(/^(\d{2})[\/-](\d{2})[\/-](\d{4})/);
        if (m) return `${m[3]}-${m[2]}-${m[1]}`;
        return null;
    };

    const filtered = allManualPaymentData.filter(function(item) {
        const branch = (item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDate(item.dateOfEntry);

        const matchesBranch = selectedBranch ? branch === selectedBranch : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}

