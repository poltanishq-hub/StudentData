document.addEventListener("DOMContentLoaded", function () {

    console.log("Dashboard JS initialized");

    const editButton = document.getElementById("profile_update");
    const cancelButton = document.getElementById("cancel-profile-edit-button");

    const profileDisplay = document.getElementById("profileDisplay");
    const profileEditForm = document.getElementById("profileEditForm");
    const profileEditActions = document.getElementById("profileEditActions");

    // Verify that all required elements exist
    if (!editButton || !cancelButton || !profileDisplay ||
        !profileEditForm || !profileEditActions) {

        console.error("Profile editing elements are missing.");
        return;
    }

    console.log("All profile elements found");

    // Open edit mode
    editButton.onclick = function () {

        console.log("Update Profile clicked");

        profileDisplay.style.display = "none";
        profileEditActions.style.display = "none";
        profileEditForm.style.display = "block";

    };

    // Cancel edit mode
    cancelButton.onclick = function () {

        console.log("Cancel clicked");

        profileEditForm.reset();

        profileEditForm.style.display = "none";
        profileDisplay.style.display = "flex";
        profileEditActions.style.display = "flex";

    };

});