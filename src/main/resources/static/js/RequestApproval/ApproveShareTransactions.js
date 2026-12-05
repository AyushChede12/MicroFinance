// ALL UNAPPROVED SHARE TRANSFER DATA
let allTransferShareData = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadTransferShareData();

    $('#findBtn, #saveBtn').on('click', function(e) {
        e.preventDefault();
        filterTransferShareData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allTransferShareData);
    });

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        const selectedIds = [];
        $('.approval-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).data('id');
            if (id) {
                selectedIds.push(id);
            }
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE ROW TO APPROVE.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approveShareTransaction",
                type: "POST",
                data: {
                    id: id,
                    isApproved: true
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert("SHARE TRANSACTIONS APPROVED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR APPROVING SHARE TRANSACTIONS:", xhr);
                alert("FAILED TO APPROVE SELECTED SHARE TRANSACTIONS.");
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
            console.error("FAILED TO LOAD BRANCHES:", xhr);
        }
    });
}

function loadTransferShareData() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedTransferShare",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allTransferShareData = response.data;
                renderTable(allTransferShareData);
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
                <td colspan="10" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach(function(item, index) {
        const isApproved = item.isApproved === true || item.approved === true;
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td>
                    <input type="checkbox" class="approval-checkbox" data-id="${item.id}" ${isApproved ? 'checked disabled' : ''} />
                </td>
                <td>${index + 1}</td>
                <td>${(item.customerName || '-').toUpperCase()}</td>
                <td>${(item.branch || item.branchName || '-').toUpperCase()}</td>
                <td>${(item.startDate || '-').toUpperCase()}</td>
                <td>${(item.findByCode || item.shareIssuedBy || item.memberCode || '-').toUpperCase()}</td>
                <td>${(item.noOfShare != null ? item.noOfShare : '-')}</td>
                <td>${(item.amountTransferred != null ? item.amountTransferred : '-')}</td>
                <td>${(item.dateOfTransfer || '-').toUpperCase()}</td>
                <td>${(item.modeOfPayment || '-').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function normalizeDateYmd(str) {
    if (!str) return null;
    const s = String(str).trim();
    if (/^\d{4}-\d{2}-\d{2}/.test(s)) return s.substring(0, 10);
    const m = s.match(/^(\d{2})[\/-](\d{2})[\/-](\d{4})/);
    if (m) return `${m[3]}-${m[2]}-${m[1]}`;
    return null;
}

function filterTransferShareData() {
    const selectedBranch = ($('#branchName').val() || '').trim().toUpperCase();
    const fromDateVal = $('#fromDate').val();
    const toDateVal = $('#toDate').val();

    const filtered = allTransferShareData.filter(function(item) {
        const itemBranch = (item.branch || item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDateYmd(item.dateOfTransfer || item.startDate);

        const matchesBranch = selectedBranch ? itemBranch === selectedBranch : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}
