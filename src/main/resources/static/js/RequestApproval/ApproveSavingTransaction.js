// ALL UNAPPROVED SAVING TRANSACTIONS
let allSavingTransactionData = [];

$(document).ready(function() {
    searchInTheSavingTransaction();
    branchNameDropdown();

    $('#findsavingTransactionBtn').on('click', function(e) {
        e.preventDefault();
        filterByBranchName();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allSavingTransactionData);
    });

    $(document).on('change', '#selectAll', function() {
        $('.member-checkbox:not(:disabled)').prop('checked', $(this).prop('checked'));
    });

    $('#approveSavingTransactionBtn').on('click', function(e) {
        e.preventDefault();
        const selectedIds = [];
        $('.member-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).val();
            if (id) selectedIds.push(id);
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE ROW TO APPROVE.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approvedSavingTransactionData",
                type: "POST",
                data: { id: id, isApproved: true }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert("SAVING TRANSACTIONS APPROVED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR APPROVING SAVING TRANSACTIONS:", xhr);
                alert("FAILED TO APPROVE SELECTED TRANSACTIONS.");
            });
    });
});

function extractSavingBranchName(item) {
    if (!item || !item.branchName) return '';
    if (typeof item.branchName === 'object') {
        return item.branchName.branchName || '';
    }
    return String(item.branchName);
}

function normalizeSavingDateYmd(str) {
    if (!str) return null;
    const s = String(str).trim();
    if (/^\d{4}-\d{2}-\d{2}/.test(s)) return s.substring(0, 10);
    const m = s.match(/^(\d{2})[\/-](\d{2})[\/-](\d{4})/);
    if (m) return `${m[3]}-${m[2]}-${m[1]}`;
    return null;
}

function branchNameDropdown() {
    $.ajax({
        url: "api/preference/getAllBranchModule",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                $("#branchName").empty().append("<option value=''>SELECT BRANCH</option>");
                response.data.forEach(function(item) {
                    if (item.branchName) {
                        $("#branchName").append(`<option value='${item.branchName}'>${item.branchName.toUpperCase()}</option>`);
                    }
                });
            }
        },
        error: function(xhr) {
            console.error("ERROR LOADING BRANCHES:", xhr);
        }
    });
}

function searchInTheSavingTransaction() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedSavingTransaction",
        type: "POST",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allSavingTransactionData = response.data;
                renderTable(allSavingTransactionData);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr, status, error) {
            console.error("ERROR FETCHING DATA:", error);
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
                <td colspan="10" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach((item, index) => {
        const isApproved = item.isApproved === true || item.approved === true;
        const branchLabel = extractSavingBranchName(item);
        const openingAmt = item.openingAmount != null ? item.openingAmount : (item.balance != null ? item.balance : '0.00');
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td><input type="checkbox" class="member-checkbox" value="${item.id}" ${isApproved ? 'checked disabled' : ''}></td>
                <td>${index + 1}</td>
                <td>${(item.accountNumber || '-').toUpperCase()}</td>
                <td>${(item.enterCustomerName || '-').toUpperCase()}</td>
                <td>${(item.openingDate || '-').toUpperCase()}</td>
                <td>${(item.contactNumber || '-').toUpperCase()}</td>
                <td>${(item.selectByCustomer || '-').toUpperCase()}</td>
                <td>${(branchLabel || '-').toUpperCase()}</td>
                <td>${openingAmt}</td>
                <td>${(item.modeOfPayment || '-').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function filterByBranchName() {
    const selectedBranchName = ($('#branchName').val() || '').trim().toUpperCase();
    const fromDateVal = $('#fromDate').val();
    const toDateVal = $('#toDate').val();

    const filtered = allSavingTransactionData.filter(item => {
        const branchName = extractSavingBranchName(item).trim().toUpperCase();
        const itemDate = normalizeSavingDateYmd(item.openingDate || item.joiningDate);

        const matchesBranch = selectedBranchName ? branchName === selectedBranchName : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}

function updateSavingTransactionApprovalStatus(id, isApproved) {
    $.ajax({
        url: "api/requestapproval/approvedSavingTransactionData",
        type: "POST",
        data: {
            id: id,
            isApproved: isApproved
        },
        success: function(response) {
            alert("APPROVAL STATUS UPDATED SUCCESSFULLY FOR ID: " + id);
            location.reload();
        },
        error: function(xhr) {
            console.error("ERROR APPROVING:", xhr);
            alert("COULD NOT UPDATE APPROVAL STATUS FOR ID: " + id);
        }
    });
}
