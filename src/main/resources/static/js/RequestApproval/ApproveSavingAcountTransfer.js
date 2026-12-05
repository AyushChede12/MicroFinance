// ALL UNAPPROVED SAVING ACCOUNT TRANSFERS
let allSavingAccountFundTransfer = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadSavingAccountFundTransfer();

    $('#saveBtn, #findBtn').on('click', function(e) {
        e.preventDefault();
        filterSavingAccountFundTransfer();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allSavingAccountFundTransfer);
    });

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        const selectedIds = $('.approval-checkbox:checked:not(:disabled)').map(function() {
            return $(this).data('id');
        }).get();

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE ROW TO APPROVE.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approvesavingAccountFundTransfer",
                type: "POST",
                data: {
                    id: id,
                    isApproved: true
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert("SAVING ACCOUNT TRANSFERS APPROVED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR APPROVING TRANSFERS:", xhr);
                alert("FAILED TO APPROVE SELECTED TRANSFERS.");
            });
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
            console.error("ERROR LOADING BRANCHES:", xhr);
        }
    });
}

function loadSavingAccountFundTransfer() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedsavingAccountFundTransfer",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allSavingAccountFundTransfer = response.data;
                renderTable(allSavingAccountFundTransfer);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr) {
            console.error("ERROR FETCHING DATA:", xhr);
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
                <td colspan="12" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach((item, index) => {
        const isApproved = item.isApproved === true || item.approved === true;
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td><input type="checkbox" class="approval-checkbox" data-id="${item.id}" ${isApproved ? 'checked disabled' : ''} /></td>
                <td>${index + 1}</td>
                <td>${(item.transferDate || '-').toUpperCase()}</td>
                <td>${(item.debitAccountNumber || '-').toUpperCase()}</td>
                <td>${(item.debitCustomerCode || '-').toUpperCase()}</td>
                <td>${(item.debitAccountBranch || '-').toUpperCase()}</td>
                <td>${(item.debitContactNumber || '-').toUpperCase()}</td>
                <td>${(item.creditAccountNumber || '-').toUpperCase()}</td>
                <td>${(item.creditCustomerCode || '-').toUpperCase()}</td>
                <td>${(item.creditAccountBranch || '-').toUpperCase()}</td>
                <td>${(item.amount != null ? item.amount : '0.00')}</td>
                <td>${isApproved ? 'APPROVED' : 'PENDING'}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function normalizeTransferDateYmd(str) {
    if (!str) return null;
    const s = String(str).trim();
    if (/^\d{4}-\d{2}-\d{2}/.test(s)) return s.substring(0, 10);
    const m = s.match(/^(\d{2})[\/-](\d{2})[\/-](\d{4})/);
    if (m) return `${m[3]}-${m[2]}-${m[1]}`;
    return null;
}

function filterSavingAccountFundTransfer() {
    const selectedCode = ($('#branchName').val() || '').trim().toUpperCase();
    const fromDateVal = $('#fromDate').val();
    const toDateVal = $('#toDate').val();

    const filtered = allSavingAccountFundTransfer.filter(item => {
        const branchName = (item.debitAccountBranch || '').trim().toUpperCase();
        const itemDate = normalizeTransferDateYmd(item.transferDate || item.date);

        const matchesCode = selectedCode ? branchName === selectedCode : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesCode && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}
