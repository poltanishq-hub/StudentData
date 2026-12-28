
document.addEventListener("DOMContentLoaded", function () {

    const termSelect = document.getElementById("remove-term");
    const courseSelect = document.getElementById("remove-course");
    const removeForm = document.getElementById("removeCourseForm");
    const removeButton = document.getElementById("removeCourseButton");
    const message = document.getElementById("removeCourseMessage");

    const scrollStorageKey = "studentDataDashboardScrollY";

    if (!termSelect || !courseSelect || !removeForm ||
        !removeButton || !message) {
        return;
    }


    // Restore scroll position after a removal-related page reload.
    const savedPosition = sessionStorage.getItem(scrollStorageKey);

    if (savedPosition !== null) {
        sessionStorage.removeItem(scrollStorageKey);

        const position = Number(savedPosition);

        if (Number.isFinite(position)) {
            requestAnimationFrame(() => {
                requestAnimationFrame(() => {
                    window.scrollTo(0, position);
                });
            });
        }
    }


    function resetCourseDropdown(placeholder) {
        courseSelect.replaceChildren();

        const option = document.createElement("option");
        option.value = "";
        option.textContent = placeholder;
        option.disabled = true;
        option.selected = true;

        courseSelect.appendChild(option);
        courseSelect.disabled = true;
        removeButton.disabled = true;
    }


    async function loadEnrolledCourses() {

        const selectedTerm = termSelect.value;

        resetCourseDropdown("Loading courses...");
        message.textContent = "";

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

                message.textContent =
                    "There are no available saved courses for this term.";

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

            message.textContent =
                `${courses.length} saved course(s) available.`;

        } catch (error) {

            console.error("Course loading error:", error);

            resetCourseDropdown("Unable to load courses.");

            message.textContent =
                "Could not load your courses. Please try again.";
        }
    }


    // Load courses whenever the selected academic term changes.
    termSelect.addEventListener("change", loadEnrolledCourses);


    // Enable the button only after a course has been selected.
    courseSelect.addEventListener("change", function () {
        removeButton.disabled = !courseSelect.value;
    });


    // Validate the selection before queueing a removal.
    removeForm.addEventListener("submit", function (event) {

        if (!termSelect.value || !courseSelect.value) {
            event.preventDefault();

            message.textContent =
                "Select an academic term and a course first.";

            return;
        }

        sessionStorage.setItem(
            scrollStorageKey,
            String(window.scrollY)
        );
    });


    // Preserve the scroll position for Undo and Confirm Removals.
    const removalPaths = [
        "/queue-course-removal",
        "/cancel-course-removal",
        "/save-course-removals"
    ];

    document.querySelectorAll("form").forEach(form => {

        const actionPath =
            new URL(form.action, window.location.href).pathname;

        if (!removalPaths.includes(actionPath)) {
            return;
        }

        form.addEventListener("submit", function () {

            sessionStorage.setItem(
                scrollStorageKey,
                String(window.scrollY)
            );

        });
    });

});
