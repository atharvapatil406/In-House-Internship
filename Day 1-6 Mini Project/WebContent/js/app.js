$(document).ready(function () {
    $(".alert").hide().fadeIn(350);

    $("#registerForm").on("submit", function (e) {
        let valid = true;
        $(".error-msg").text("");

        const name = $("#name").val().trim();
        const email = $("#email").val().trim();
        const password = $("#password").val();
        const mobile = $("#mobile").val().trim();

        if (name.length < 2) {
            $("#nameError").text("Please enter your full name (min 2 characters).");
            valid = false;
        }
        const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
        if (!emailRegex.test(email)) {
            $("#emailError").text("Please enter a valid college email address.");
            valid = false;
        }
        if (password.length < 6) {
            $("#passwordError").text("Password must be at least 6 characters long.");
            valid = false;
        }
        if (!/^[0-9]{10}$/.test(mobile)) {
            $("#mobileError").text("Mobile number must be exactly 10 digits.");
            valid = false;
        }

        if (!valid) e.preventDefault();
    });

    $("#loginForm").on("submit", function (e) {
        let valid = true;
        $(".error-msg").text("");

        if ($("#email").val().trim() === "") {
            $("#emailError").text("Email is required.");
            valid = false;
        }
        if ($("#password").val() === "") {
            $("#passwordError").text("Password is required.");
            valid = false;
        }
        if (!valid) e.preventDefault();
    });

    $("#addCourseForm").on("submit", function (e) {
        const seats = parseInt($("#totalSeats").val(), 10);
        if (isNaN(seats) || seats <= 0) {
            alert("Total seats must be greater than 0.");
            e.preventDefault();
        }
    });

    $(".check-seats-btn").on("click", function () {
        const btn = $(this);
        const courseId = btn.data("course-id");
        const targetSpan = $("#seat-status-" + courseId);

        targetSpan.text("Checking...");
        $.ajax({
            url: contextPath + "/courses",
            method: "GET",
            data: { action: "checkSeats", courseId: courseId },
            dataType: "json",
            success: function (data) {
                if (data.availableSeats !== undefined) {
                    targetSpan.text(data.availableSeats + " / " + data.totalSeats + " seats left")
                              .fadeOut(150).fadeIn(250);
                } else {
                    targetSpan.text("Unavailable");
                }
            },
            error: function () {
                targetSpan.text("Error checking seats");
            }
        });
    });

    $(".register-course-form").on("submit", function (e) {
        if (!confirm("Confirm course registration?")) {
            e.preventDefault();
        }
    });
});
