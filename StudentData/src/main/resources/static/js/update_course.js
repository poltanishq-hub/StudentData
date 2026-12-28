
document.addEventListener("DOMContentLoaded", function () {

    const termSelect = document.getElementById("update-select-term");
    const courseSelect = document.getElementById("update-select-course");

    const findForm = document.getElementById("findCourseForm");
    const findButton = document.getElementById("findCourseButton");

    const selectionMessage =
        document.getElementById("updateCourseSelectionMessage");

    const detailsSection =
        document.getElementById("updateCourseDetails");

    const updateForm =
        document.getElementById("updateCourseForm");

    const updateTermSelect =
        document.getElementById("update-term");

    const updateCampusSelect =
        document.getElementById("update-campus");

    const updateButton =
        document.getElementById("updateCourseButton");

    const updateMessage =
        document.getElementById("updateCourseMessage");

    if (!termSelect || !courseSelect || !findForm ||
        !findButton || !selectionMessage || !detailsSection ||
        !updateForm || !updateTermSelect || !updateCampusSelect ||
        !updateButton || !updateMessage) {
        return;
    }


    let availableOfferings = [];
    let currentEnrollmentId = null;


    // -----------------------------------------------------
    // RESET COURSE DROPDOWN
    // -----------------------------------------------------

    function resetCourseDropdown(placeholder) {

        courseSelect.replaceChildren();

        const option = document.createElement("option");

        option.value = "";
        option.textContent = placeholder;
        option.disabled = true;
        option.selected = true;

        courseSelect.appendChild(option);

        courseSelect.disabled = true;
        findButton.disabled = true;
    }


    // -----------------------------------------------------
    // RESET UPDATE DETAILS
    // -----------------------------------------------------

    function hideUpdateDetails() {

        detailsSection.style.display = "none";

        availableOfferings = [];
        currentEnrollmentId = null;

        updateTermSelect.replaceChildren();
        updateCampusSelect.replaceChildren();

        updateTermSelect.disabled = true;
        updateCampusSelect.disabled = true;
        updateButton.disabled = true;

        updateMessage.textContent = "";
    }


    // -----------------------------------------------------
    // LOAD ENROLLED COURSES FOR SELECTED TERM
    // -----------------------------------------------------

    async function loadEnrolledCourses() {

        const selectedTerm = termSelect.value;

        resetCourseDropdown("Loading courses...");
        selectionMessage.textContent = "";

        hideUpdateDetails();

        if (!selectedTerm) {
            resetCourseDropdown("Select an academic term first.");
            return;
        }

        try {

            const params = new URLSearchParams({
                courseTerm: selectedTerm
            });

            const response = await fetch(
                `/enrolled-course-options?${params.toString()}`,
                {
                    method: "GET",
                    headers: {
                        "Accept": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Unable to retrieve enrolled courses.");
            }

            const courses = await response.json();

            resetCourseDropdown("Select a course");

            if (!Array.isArray(courses) || courses.length === 0) {

                resetCourseDropdown("No available saved courses.");

                selectionMessage.textContent =
                    "You do not have any saved courses for this academic term.";

                return;
            }

            courses.forEach(course => {

                const option = document.createElement("option");

                option.value = course.enrollmentId;

                option.textContent =
                    `${course.courseCode} - ${course.courseName} (${course.courseCampus})`;

                courseSelect.appendChild(option);
            });

            courseSelect.disabled = false;

            selectionMessage.textContent =
                `${courses.length} enrolled course(s) available.`;

        } catch (error) {

            console.error("Course loading error:", error);

            resetCourseDropdown("Unable to load courses.");

            selectionMessage.textContent =
                "Could not load your courses. Please try again.";
        }
    }


    // -----------------------------------------------------
    // LOAD COURSES WHEN A TERM IS SELECTED
    // -----------------------------------------------------

    termSelect.addEventListener("change", loadEnrolledCourses);


    // -----------------------------------------------------
    // ENABLE FIND BUTTON AFTER COURSE SELECTION
    // -----------------------------------------------------

    courseSelect.addEventListener("change", function () {

        findButton.disabled = !courseSelect.value;

        hideUpdateDetails();
    });


    // -----------------------------------------------------
    // FIND SELECTED COURSE
    // -----------------------------------------------------

    findForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        if (!termSelect.value || !courseSelect.value) {

            selectionMessage.textContent =
                "Select an academic term and a course first.";

            return;
        }

        findButton.disabled = true;
        findButton.textContent = "Finding course...";

        selectionMessage.textContent = "";

        hideUpdateDetails();

        try {

            const params = new URLSearchParams({
                enrollmentId: courseSelect.value
            });

            const response = await fetch(
                `/find-course-for-update?${params.toString()}`,
                {
                    method: "GET",
                    headers: {
                        "Accept": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Unable to find the selected course.");
            }

            const result = await response.json();

            if (!result.success) {
                throw new Error(
                    result.message || "The selected course could not be found."
                );
            }

            currentEnrollmentId = result.enrollmentId;

            availableOfferings = result.availableOfferings || [];

            document.getElementById("update-enrollment-id").value =
                currentEnrollmentId;

            document.getElementById("update-course-code").value =
                result.courseCode;

            document.getElementById("update-course-name").value =
                result.courseName;

            document.getElementById("update-current-term").value =
                result.currentTermLabel;

            document.getElementById("update-current-campus").value =
                result.currentCampusLabel;


            populateTermOptions(result);

            detailsSection.style.display = "block";

            selectionMessage.textContent =
                "Course found successfully.";

        } catch (error) {

            console.error("Find course error:", error);

            selectionMessage.textContent =
                error.message || "Could not find the selected course.";

            hideUpdateDetails();

        } finally {

            findButton.disabled = !courseSelect.value;
            findButton.textContent = "Find course";
        }
    });


    // -----------------------------------------------------
    // POPULATE VALID TERM OPTIONS
    // -----------------------------------------------------

    function populateTermOptions(result) {

        updateTermSelect.replaceChildren();

        const validTerms = result.availableTerms || [];

        const termLabels = {
            FALL: "Fall",
            WINTER: "Winter",
            SUMMER: "Summer",
            YEAR_LONG: "Year-long"
        };

        const uniqueTerms = [...new Set(validTerms)];

        uniqueTerms.forEach(term => {

            const option = document.createElement("option");

            option.value = term;
            option.textContent = termLabels[term] || term;

            updateTermSelect.appendChild(option);
        });

        updateTermSelect.disabled = uniqueTerms.length <= 1;

        updateTermSelect.value = result.currentTerm;

        populateCampusOptions(result.currentTerm, result.currentCampus);
    }


    // -----------------------------------------------------
    // POPULATE CAMPUSES AVAILABLE FOR SELECTED TERM
    // -----------------------------------------------------

    function populateCampusOptions(selectedTerm, preferredCampus) {

        updateCampusSelect.replaceChildren();

        const matchingOfferings = availableOfferings.filter(
            offering => offering.courseTerm === selectedTerm
        );

        const uniqueCampuses = [
            ...new Set(
                matchingOfferings.map(offering => offering.courseCampus)
            )
        ];

        const campusLabels = {
            ST_GEORGE: "St. George",
            MISSISSAUGA: "Mississauga",
            SCARBOROUGH: "Scarborough"
        };

        uniqueCampuses.forEach(campus => {

            const option = document.createElement("option");

            option.value = campus;
            option.textContent = campusLabels[campus] || campus;

            updateCampusSelect.appendChild(option);
        });

        updateCampusSelect.disabled = uniqueCampuses.length <= 1;

        if (uniqueCampuses.includes(preferredCampus)) {
            updateCampusSelect.value = preferredCampus;
        } else if (uniqueCampuses.length > 0) {
            updateCampusSelect.value = uniqueCampuses[0];
        }

        validateUpdateSelection();
    }


    // -----------------------------------------------------
    // UPDATE CAMPUS OPTIONS WHEN TERM CHANGES
    // -----------------------------------------------------

    updateTermSelect.addEventListener("change", function () {

        populateCampusOptions(
            updateTermSelect.value,
            null
        );
    });


    // -----------------------------------------------------
    // VALIDATE SELECTED TERM AND CAMPUS
    // -----------------------------------------------------

    updateCampusSelect.addEventListener("change", validateUpdateSelection);


    function validateUpdateSelection() {

        const selectedTerm = updateTermSelect.value;
        const selectedCampus = updateCampusSelect.value;

        const validSelection = availableOfferings.some(
            offering =>
                offering.courseTerm === selectedTerm &&
                offering.courseCampus === selectedCampus
        );

        updateButton.disabled =
            !currentEnrollmentId || !validSelection;

        if (!validSelection) {

            updateMessage.textContent =
                "Select a valid term and campus combination.";

        } else {

            updateMessage.textContent = "";
        }
    }


    // -----------------------------------------------------
    // VALIDATE BEFORE SUBMITTING UPDATE
    // -----------------------------------------------------

    updateForm.addEventListener("submit", function (event) {

        if (!currentEnrollmentId ||
            !updateTermSelect.value ||
            !updateCampusSelect.value) {

            event.preventDefault();

            updateMessage.textContent =
                "Select a valid academic term and campus.";

            return;
        }

        const validSelection = availableOfferings.some(
            offering =>
                offering.courseTerm === updateTermSelect.value &&
                offering.courseCampus === updateCampusSelect.value
        );

        if (!validSelection) {

            event.preventDefault();

            updateMessage.textContent =
                "That course is not offered for the selected term and campus.";

            return;
        }

        if (!confirm("Are you sure you want to update this course enrollment?")) {
            event.preventDefault();
        }
    });

});
