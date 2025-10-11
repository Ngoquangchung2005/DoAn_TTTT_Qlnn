function updateDesignations() {
    const department = document.getElementById("department").value;
    const designation = document.getElementById("designation");
    designation.innerHTML = ''; // Clear previous options

    let options = [];

    // Define designation options based on department
    if (department === 'Development') {
        options = ['Software Engineer', 'Senior Developer', 'Team Lead'];
    } else if (department === 'QA & Automation Testing') {
        options = ['QA Engineer', 'Automation Engineer', 'Test Lead'];
    } else if (department === 'Networking') {
        options = ['Network Engineer', 'System Administrator'];
    } else if (department === 'HR Team') {
        options = ['HR Executive', 'HR Manager', 'Recruiter'];
    } else if (department === 'Security') {
        options = ['Security Officer', 'Security Analyst'];
    } else if (department === 'Sales & Marketing') {
        options = ['Sales Executive', 'Marketing Manager'];

    }

    // Add the new options to the designation dropdown
    options.forEach(function(designationValue) {
        const option = document.createElement("option");
        option.value = designationValue;
        option.text = designationValue; // nội dung hiển thị trên giao diện
        designation.appendChild(option); // gắn vào thẻ select
    });

    // Add default option at the top
    const defaultOption = document.createElement("option");
    defaultOption.selected = true;
    defaultOption.text = "Select Designation";
    designation.insertBefore(defaultOption, designation.firstChild);
}


function editRecord(id){

    window.location.href=`/edit-record?id=${id}`;
}
function userEdit(id){

    window.location.href=`/user-edit?id=${id}`;
}



function deleteRecordById(id) {



    Swal.fire({
        title: 'Bạn có chắc không?',
        text: "Bạn sẽ không thể hoàn tác được điều này!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Có, xóa nó đi!'
    }).then((result) => {
        if (result.isConfirmed) {
            // Redirect to the deletion URL if confirmed
            window.location.href = `/deleteRecord-byId?id=${id}`;
        }
    });
}
//Xoa luong
function deleteSalaryById(id) {



    Swal.fire({
        title: 'Bạn có chắc không?',
        text: "Bạn sẽ không thể hoàn tác được điều này!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Có, xóa nó đi!'
    }).then((result) => {
        if (result.isConfirmed) {
            // Redirect to the deletion URL if confirmed
            window.location.href = `/deleteSalary-byId?id=${id}`;
        }
    });
}
//Sua luong
function editSalary(id){

    window.location.href=`/salary-edit?id=${id}`;
}
//Sua hopdong
function editContract(id){

    window.location.href=`/contract-edit?id=${id}`;
}
//Xoa hopdong
function deleteContractById(id) {



    Swal.fire({
        title: 'Bạn có chắc không?',
        text: "Bạn sẽ không thể hoàn tác được điều này!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Có, xóa nó đi!'
    }).then((result) => {
        if (result.isConfirmed) {
            // Redirect to the deletion URL if confirmed
            window.location.href = `/deleteContract-byId?id=${id}`;
        }
    });
}
function approved(id,type) {



    Swal.fire({
        title: 'Bạn có chắc không?',
        text: "Bạn có muốn "+type,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Có '
    }).then((result) => {
        if (result.isConfirmed) {
            // Redirect to the deletion URL if confirmed
            window.location.href = `/approve-byId?id=${id}&type=${type}`;
        }
    });
}

    function togglePasswordField() {
    var role = document.getElementById("role").value;
    var passwordLabel = document.getElementById("passwordLabel");
    var passwordField = document.getElementById("passwordField");

    if (role === "ADMIN") {
    passwordLabel.style.display = "block";
    passwordField.style.display = "block";
    document.getElementById("password").setAttribute("required", "required");
} else {
    passwordLabel.style.display = "none";
    passwordField.style.display = "none";
    document.getElementById("password").removeAttribute("required");
}
}

<!-- JavaScript for toggling password visibility -->

    function togglePassword(id) {
    const passwordInput = document.getElementById(id);
    const icon = passwordInput.nextElementSibling;
    if (passwordInput.type === 'password') {
    passwordInput.type = 'text';
    icon.classList.remove('bi-eye-slash');
    icon.classList.add('bi-eye');
} else {
    passwordInput.type = 'password';
    icon.classList.remove('bi-eye');
    icon.classList.add('bi-eye-slash');
}
}


function loadMessages() {
    // Lấy ID của người dùng hiện tại từ session (được truyền từ base.html/user-base.html)
    const currentUserId = window.currentUserId;

    $.get("/api/group-chat/load-messages", function(data) {
        let container = $("#chat-container");
        container.empty(); // Xóa tin nhắn cũ trước khi tải lại

        data.forEach(msg => {
            // Xác định tin nhắn là gửi đi (sent) hay nhận được (received)
            const messageType = msg.senderId === currentUserId ? 'sent' : 'received';

            // Format lại timestamp cho dễ đọc
            const timestamp = new Date(msg.timestamp).toLocaleString('vi-VN', {
                hour: '2-digit',
                minute: '2-digit',
                day: '2-digit',
                month: '2-digit'
            });

            const messageHtml = `
                <div class="chat-message ${messageType}">
                    <div>
                        <div class="message-bubble">
                            ${messageType === 'received' ? `<strong>${msg.name}</strong><br>` : ''}
                            ${msg.message}
                        </div>
                        <div class="message-info">
                            <span>${timestamp}</span>
                        </div>
                    </div>
                </div>
            `;
            container.append(messageHtml);
        });

        // Tự động cuộn xuống tin nhắn mới nhất
        container.scrollTop(container[0].scrollHeight);
    });
}

    function sendMessage() {
    const msg = $("#chat-message").val();
    if (msg.trim() === "") return;

        $.post("/api/group-chat/send-message", { message: msg }, function(response) {

            if (response === "OK") {
    $("#chat-message").val('');
    loadMessages();
} else {
    alert("Gửi tin nhắn thất bại");
}
});
}

    // Load mỗi 3s
    setInterval(loadMessages, 3000);
    $(document).ready(loadMessages);











